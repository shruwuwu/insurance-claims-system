package com.bmsce.insurance;

import com.bmsce.insurance.entity.User;
import com.bmsce.insurance.repository.SecurityEventRepository;
import com.bmsce.insurance.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityModuleTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private SecurityEventRepository securityEventRepository;

    @Test
    void angularOriginCanMakeCredentialedCorsPreflight() throws Exception {
        mockMvc.perform(options("/api/auth/login")
                        .header("Origin", "http://localhost:4200")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "content-type"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header()
                        .string("Access-Control-Allow-Origin", "http://localhost:4200"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header()
                        .string("Access-Control-Allow-Credentials", "true"));
    }

    @Test
    void demoAdminAndCustomerCanLogIn() throws Exception {
        MvcResult adminLogin = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"Admin@123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andReturn();

        MockHttpSession adminSession = (MockHttpSession) adminLogin.getRequest().getSession(false);
        assertNotNull(adminSession);

        mockMvc.perform(get("/api/auth/me").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin"))
                .andExpect(jsonPath("$.email").value("admin@bmsceinsurance.in"))
                .andExpect(jsonPath("$.role").value("ADMIN"));

        mockMvc.perform(get("/api/security/dashboard").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSuccessfulLogins").isNumber());

        MvcResult custLogin = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"arjun\",\"password\":\"Customer@123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("CUSTOMER"))
                .andReturn();

        MockHttpSession custSession = (MockHttpSession) custLogin.getRequest().getSession(false);
        assertNotNull(custSession);

        long beforeEvents = securityEventRepository.count();
        mockMvc.perform(get("/api/security/dashboard").session(custSession))
                .andExpect(status().isForbidden());
        assertTrue(securityEventRepository.count() > beforeEvents);
    }

    @Test
    void failedLoginLockoutWorksAndCanBeRestored() throws Exception {
        // Use rohan for lockout check, then reset rohan so sample data remains clean
        try {
            for (int i = 1; i <= 2; i++) {
                mockMvc.perform(post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"username\":\"rohan\",\"password\":\"WrongPass123\"}"))
                        .andExpect(status().isUnauthorized());
            }
            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"username\":\"rohan\",\"password\":\"WrongPass123\"}"))
                    .andExpect(status().isLocked());

            User rohan = userRepository.findByUsername("rohan").orElseThrow();
            assertTrue(rohan.isAccountLocked());
        } finally {
            User rohan = userRepository.findByUsername("rohan").orElse(null);
            if (rohan != null) {
                rohan.setAccountLocked(false);
                rohan.setFailedAttempts(0);
                rohan.setLockUntil(null);
                userRepository.save(rohan);
            }
        }
    }
}
