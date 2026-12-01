package com.bmsce.insurance.service;

import com.bmsce.insurance.dto.AuthDto.*;
import com.bmsce.insurance.entity.Customer;
import com.bmsce.insurance.entity.DomainEnums.Role;
import com.bmsce.insurance.entity.DomainEnums.Severity;
import com.bmsce.insurance.entity.User;
import com.bmsce.insurance.repository.CustomerRepository;
import com.bmsce.insurance.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthService {

    public static final int MAX_FAILED_ATTEMPTS = 3;
    public static final int LOCK_MINUTES = 15;

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final SecurityAuditService securityAuditService;

    public AuthService(UserRepository userRepository,
                       CustomerRepository customerRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       SecurityAuditService securityAuditService) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.securityAuditService = securityAuditService;
    }

    @Transactional
    public UserSessionResponse registerCustomer(RegisterRequest request, HttpServletRequest httpRequest) {
        String username = request.getUsername().trim();
        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username is already taken.");
        }
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email is already registered.");
        }

        User user = new User(username, email, passwordEncoder.encode(request.getPassword()), Role.CUSTOMER);
        user = userRepository.save(user);

        Customer customer = new Customer(
                user,
                request.getFullName().trim(),
                request.getPhone().trim(),
                request.getAddress().trim(),
                request.getDateOfBirth(),
                request.getIdProofNumber()
        );
        customer = customerRepository.save(customer);

        String ip = securityAuditService.extractClientIp(httpRequest);
        securityAuditService.recordSecurityEvent(
                "CUSTOMER_REGISTERED", Severity.LOW, username, ip, "/api/auth/register",
                "New customer registered: " + customer.getFullName()
        );
        securityAuditService.recordAudit(
                "CUSTOMER", customer.getCustomerId(), "REGISTER", username,
                null, username, "Customer self-registration completed"
        );

        return new UserSessionResponse(true, user.getUserId(), customer.getCustomerId(),
                user.getUsername(), user.getEmail(), customer.getFullName(), user.getRole());
    }

    @Transactional(noRollbackFor = {BadCredentialsException.class, LockedException.class})
    public UserSessionResponse login(LoginRequest request, HttpServletRequest httpRequest) {
        String username = request.getUsername().trim();
        String ip = securityAuditService.extractClientIp(httpRequest);

        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) {
            securityAuditService.recordLoginAttempt(username, ip, false, "Unknown username");
            securityAuditService.recordSecurityEvent(
                    "FAILED_LOGIN_ATTEMPT", Severity.MEDIUM, username, ip, "/api/auth/login",
                    "Failed login attempt for unknown username '" + username + "'"
            );
            throw new BadCredentialsException("Invalid username or password.");
        }

        // Check temporary lock state
        if (user.isAccountLocked()) {
            if (user.getLockUntil() != null && user.getLockUntil().isAfter(LocalDateTime.now())) {
                securityAuditService.recordLoginAttempt(username, ip, false, "Account locked");
                securityAuditService.recordSecurityEvent(
                        "LOCKED_ACCOUNT_ATTEMPT", Severity.HIGH, username, ip, "/api/auth/login",
                        "Login attempt blocked because account is locked until " + user.getLockUntil()
                );
                throw new LockedException("Account is temporarily locked due to repeated failed logins. Try again later or contact admin.");
            } else {
                // Lock period expired -> auto-unlock
                user.setAccountLocked(false);
                user.setFailedAttempts(0);
                user.setLockUntil(null);
                userRepository.save(user);
            }
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, request.getPassword())
            );

            // Reset failed attempts on success
            user.setFailedAttempts(0);
            user.setAccountLocked(false);
            user.setLockUntil(null);
            userRepository.save(user);

            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            HttpSession session = httpRequest.getSession(true);
            session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);

            securityAuditService.recordLoginAttempt(username, ip, true, null);
            securityAuditService.recordSecurityEvent(
                    "LOGIN_SUCCESS", Severity.LOW, username, ip, "/api/auth/login",
                    "User '" + username + "' signed in successfully (" + user.getRole() + ")."
            );

            return buildSessionResponse(user);
        } catch (BadCredentialsException ex) {
            int attempts = user.getFailedAttempts() + 1;
            user.setFailedAttempts(attempts);

            if (attempts >= MAX_FAILED_ATTEMPTS) {
                user.setAccountLocked(true);
                user.setLockUntil(LocalDateTime.now().plusMinutes(LOCK_MINUTES));
                userRepository.save(user);

                securityAuditService.recordLoginAttempt(username, ip, false, "Invalid password - account locked");
                securityAuditService.recordSecurityEvent(
                        "ACCOUNT_LOCKED", Severity.HIGH, username, ip, "/api/auth/login",
                        "Account '" + username + "' locked for " + LOCK_MINUTES + " minutes after " + attempts + " consecutive failed attempts."
                );
                throw new LockedException("Account locked after " + MAX_FAILED_ATTEMPTS + " failed login attempts. Try again in " + LOCK_MINUTES + " minutes.");
            } else {
                userRepository.save(user);
                securityAuditService.recordLoginAttempt(username, ip, false, "Invalid password (" + attempts + "/" + MAX_FAILED_ATTEMPTS + ")");
                securityAuditService.recordSecurityEvent(
                        "FAILED_LOGIN_ATTEMPT", Severity.MEDIUM, username, ip, "/api/auth/login",
                        "Failed login attempt " + attempts + " of " + MAX_FAILED_ATTEMPTS + " for username '" + username + "'."
                );
                throw new BadCredentialsException("Invalid username or password. Attempt " + attempts + " of " + MAX_FAILED_ATTEMPTS + ".");
            }
        }
    }

    @Transactional(readOnly = true)
    public UserSessionResponse getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return new UserSessionResponse(false, null, null, null, null, null, null);
        }
        User user = userRepository.findByUsername(authentication.getName()).orElse(null);
        if (user == null) {
            return new UserSessionResponse(false, null, null, null, null, null, null);
        }
        return buildSessionResponse(user);
    }

    private UserSessionResponse buildSessionResponse(User user) {
        Customer customer = customerRepository.findByUserUserId(user.getUserId()).orElse(null);
        Long customerId = customer != null ? customer.getCustomerId() : null;
        String fullName = customer != null ? customer.getFullName() : "Administrator (" + user.getUsername() + ")";
        return new UserSessionResponse(
                true,
                user.getUserId(),
                customerId,
                user.getUsername(),
                user.getEmail(),
                fullName,
                user.getRole()
        );
    }
}
