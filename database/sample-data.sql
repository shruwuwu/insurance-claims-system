-- ============================================================================
-- Insurance Policy and Claims Management System - Sample Data
-- Target database: insurance_db
-- Demo Credentials:
--   Admin:    admin / Admin@123
--   Customer: arjun / Customer@123 (also priya, rohan, meera, karthik)
-- ============================================================================

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE audit_logs;
TRUNCATE TABLE login_attempts;
TRUNCATE TABLE security_events;
TRUNCATE TABLE claim_documents;
TRUNCATE TABLE claims;
TRUNCATE TABLE payments;
TRUNCATE TABLE policies;
TRUNCATE TABLE insurance_products;
TRUNCATE TABLE customers;
TRUNCATE TABLE users;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. Users (1 Admin + 5 Customers with real BCrypt hashes)
INSERT INTO users (user_id, username, email, password_hash, role, account_locked, failed_attempts, enabled) VALUES
(1, 'admin',   'admin@bmsceinsurance.in',   '$2a$10$MajpWhJFrQZGWVYG5IZDRuCRaL8GMHDGQqza4dON0DppftMkGJYjq', 'ADMIN',    FALSE, 0, TRUE),
(2, 'arjun',   'arjun.rao@example.com',     '$2a$10$K4HlO0MWs1Bk/ie2SrG6EeVEaT6yr3um1JQXli26xLiLJ5pb842gm', 'CUSTOMER', FALSE, 0, TRUE),
(3, 'priya',   'priya.sharma@example.com',  '$2a$10$K4HlO0MWs1Bk/ie2SrG6EeVEaT6yr3um1JQXli26xLiLJ5pb842gm', 'CUSTOMER', FALSE, 0, TRUE),
(4, 'rohan',   'rohan.verma@example.com',   '$2a$10$K4HlO0MWs1Bk/ie2SrG6EeVEaT6yr3um1JQXli26xLiLJ5pb842gm', 'CUSTOMER', FALSE, 0, TRUE),
(5, 'meera',   'meera.iyer@example.com',    '$2a$10$K4HlO0MWs1Bk/ie2SrG6EeVEaT6yr3um1JQXli26xLiLJ5pb842gm', 'CUSTOMER', FALSE, 0, TRUE),
(6, 'karthik', 'karthik.nair@example.com',  '$2a$10$K4HlO0MWs1Bk/ie2SrG6EeVEaT6yr3um1JQXli26xLiLJ5pb842gm', 'CUSTOMER', FALSE, 0, TRUE);

-- 2. Customers (5 profiles linked to customer users)
INSERT INTO customers (customer_id, user_id, full_name, phone, address, date_of_birth, id_proof_number) VALUES
(1, 2, 'Arjun Rao',    '9845011122', 'Basavanagudi, Bengaluru 560004', '1999-05-14', 'AADHAR-4512-9001'),
(2, 3, 'Priya Sharma', '9845022233', 'Jayanagar 4th Block, Bengaluru 560011', '1998-09-22', 'AADHAR-7721-3302'),
(3, 4, 'Rohan Verma',  '9845033344', 'Indiranagar, Bengaluru 560038', '1997-02-10', 'PAN-ABCDE1234F'),
(4, 5, 'Meera Iyer',   '9845044455', 'Malleshwaram, Bengaluru 560003', '2000-11-05', 'AADHAR-9910-4455'),
(5, 6, 'Karthik Nair', '9845055566', 'Koramangala, Bengaluru 560034', '1996-07-18', 'PAN-KLMNO5678P');

-- 3. Insurance Products (4 Categories: Health, Life, Motor, Travel)
INSERT INTO insurance_products (product_id, product_name, category, description, coverage_amount, base_premium, duration_months, status) VALUES
(1, 'Arogya Raksha Health Plan', 'HEALTH', 'Comprehensive hospitalization, daycare procedures, and emergency ambulance coverage.', 500000.00, 13000.00, 12, 'ACTIVE'),
(2, 'Jeevan Suraksha Term Life', 'LIFE',   'Pure term life protection plan ensuring financial security for your family.',           2000000.00, 30000.00, 12, 'ACTIVE'),
(3, 'Vahan Shield Motor Cover',  'MOTOR',  'Zero-depreciation own-damage and third-party liability protection for two/four wheelers.', 300000.00, 9950.00,  12, 'ACTIVE'),
(4, 'Yatra Safe Travel Plan',    'TRAVEL', 'Domestic and international trip cancellation, baggage loss, and medical evacuation cover.', 200000.00, 2200.00, 3, 'ACTIVE');

-- 4. Policies (Multiple statuses across customers)
INSERT INTO policies (policy_id, policy_number, customer_id, product_id, coverage_amount, premium_amount, start_date, end_date, policy_status) VALUES
(1, 'POL-2026-0001', 1, 1, 500000.00,  13000.00, DATE_SUB(CURDATE(), INTERVAL 90 DAY),  DATE_ADD(CURDATE(), INTERVAL 275 DAY), 'ACTIVE'),
(2, 'POL-2026-0002', 1, 3, 300000.00,  9950.00,  DATE_SUB(CURDATE(), INTERVAL 45 DAY),  DATE_ADD(CURDATE(), INTERVAL 320 DAY), 'ACTIVE'),
(3, 'POL-2026-0003', 2, 2, 2000000.00, 30000.00, DATE_SUB(CURDATE(), INTERVAL 120 DAY), DATE_ADD(CURDATE(), INTERVAL 245 DAY), 'ACTIVE'),
(4, 'POL-2026-0004', 3, 4, 200000.00,  2200.00,  CURDATE(),                              DATE_ADD(CURDATE(), INTERVAL 90 DAY),  'PENDING'),
(5, 'POL-2026-0005', 4, 1, 500000.00,  13000.00, DATE_SUB(CURDATE(), INTERVAL 400 DAY), DATE_SUB(CURDATE(), INTERVAL 35 DAY),  'EXPIRED'),
(6, 'POL-2026-0006', 5, 3, 300000.00,  9950.00,  DATE_SUB(CURDATE(), INTERVAL 30 DAY),  DATE_ADD(CURDATE(), INTERVAL 335 DAY), 'ACTIVE');

-- 5. Payments (Successful and failed samples)
INSERT INTO payments (payment_id, policy_id, customer_id, transaction_ref, amount, payment_method, payment_status, failure_reason, transaction_date) VALUES
(1, 1, 1, 'TXN-2026-1001', 13000.00, 'UPI',  'SUCCESS', NULL, DATE_SUB(NOW(), INTERVAL 89 DAY)),
(2, 2, 1, 'TXN-2026-1002', 9950.00,  'CARD', 'SUCCESS', NULL, DATE_SUB(NOW(), INTERVAL 44 DAY)),
(3, 3, 2, 'TXN-2026-1003', 30000.00, 'NETBANKING', 'SUCCESS', NULL, DATE_SUB(NOW(), INTERVAL 119 DAY)),
(4, 4, 3, 'TXN-2026-1004', 2200.00,  'CARD', 'FAILED', 'Simulated insufficient funds during card authorization', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(5, 6, 5, 'TXN-2026-1005', 9950.00,  'UPI',  'SUCCESS', NULL, DATE_SUB(NOW(), INTERVAL 29 DAY));

-- 6. Claims (Multiple workflow states)
INSERT INTO claims (claim_id, claim_number, policy_id, customer_id, incident_date, incident_description, requested_amount, settlement_amount, claim_status, rejection_reason, reviewed_by, reviewed_at) VALUES
(1, 'CLM-2026-0001', 1, 1, DATE_SUB(CURDATE(), INTERVAL 20 DAY), 'Hospitalization for acute appendicitis surgery at Apollo Hospital.', 65000.00, 62000.00, 'APPROVED', NULL, 1, DATE_SUB(NOW(), INTERVAL 15 DAY)),
(2, 'CLM-2026-0002', 2, 1, DATE_SUB(CURDATE(), INTERVAL 10 DAY), 'Front bumper and headlight damage in minor traffic collision.', 24500.00, NULL, 'SUBMITTED', NULL, NULL, NULL),
(3, 'CLM-2026-0003', 3, 2, DATE_SUB(CURDATE(), INTERVAL 5 DAY),  'Hospitalization follow-up reimbursement request.', 15000.00, NULL, 'REJECTED', 'Term life policy covers death benefit only, not outpatient medical bills.', 1, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(4, 'CLM-2026-0004', 6, 5, DATE_SUB(CURDATE(), INTERVAL 12 DAY), 'Windshield crack replacement due to highway stone impact.', 18000.00, NULL, 'UNDER_REVIEW', NULL, 1, DATE_SUB(NOW(), INTERVAL 2 DAY));

-- 7. Login Attempts (Sample history for Security Dashboard)
INSERT INTO login_attempts (attempt_id, username, ip_address, success, failure_reason, attempted_at) VALUES
(1, 'admin', '127.0.0.1', TRUE, NULL, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(2, 'arjun', '127.0.0.1', TRUE, NULL, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(3, 'rohan', '192.168.1.18', FALSE, 'Invalid password', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(4, 'rohan', '192.168.1.18', FALSE, 'Invalid password', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(5, 'priya', '127.0.0.1', TRUE, NULL, DATE_SUB(NOW(), INTERVAL 12 HOUR));

-- 8. Security Events (Sample real events for Security Dashboard)
INSERT INTO security_events (event_id, event_type, severity, username, ip_address, endpoint, details, investigated) VALUES
(1, 'LOGIN_SUCCESS', 'LOW', 'admin', '127.0.0.1', '/api/auth/login', 'Administrator signed in successfully.', TRUE),
(2, 'FAILED_LOGIN_ATTEMPT', 'MEDIUM', 'rohan', '192.168.1.18', '/api/auth/login', '2 consecutive failed login attempts detected for username rohan.', FALSE),
(3, 'UNAUTHORIZED_ACCESS', 'HIGH', 'arjun', '127.0.0.1', '/api/security/dashboard', 'Customer role attempted to access admin security dashboard endpoint.', FALSE);

-- 9. Audit Logs (Sample policy & claim audit trail)
INSERT INTO audit_logs (audit_id, entity_type, entity_id, action, actor_username, old_value, new_value, details) VALUES
(1, 'CLAIM', 1, 'APPROVED', 'admin', 'SUBMITTED', 'APPROVED', 'Approved claim CLM-2026-0001 with settlement amount 62000.00'),
(2, 'CLAIM', 3, 'REJECTED', 'admin', 'SUBMITTED', 'REJECTED', 'Rejected claim CLM-2026-0003: outpatient bills not covered under Term Life'),
(3, 'POLICY', 1, 'ACTIVATED', 'arjun', 'PENDING', 'ACTIVE', 'Policy POL-2026-0001 activated after premium payment TXN-2026-1001');
