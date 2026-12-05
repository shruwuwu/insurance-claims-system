package com.bmsce.insurance;

import com.bmsce.insurance.repository.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EndToEndFlowTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private InsuranceProductRepository productRepository;
    @Autowired private InsurancePolicyRepository policyRepository;
    @Autowired private PaymentRepository paymentRepository;
    @Autowired private ClaimRepository claimRepository;
    @Autowired private ClaimDocumentRepository claimDocumentRepository;
    @Autowired private CustomerRepository customerRepository;
    @Autowired private UserRepository userRepository;

    @Test
    void fullInsuranceWorkflowWorksEndToEnd() throws Exception {
        String uname = "e2e_" + System.currentTimeMillis();
        Long createdProductId = null;
        Long unusedProductId = null;
        Long createdPolicyId = null;
        Long rejectedPolicyId = null;
        Long createdClaimId = null;
        Long rejectedClaimId = null;
        Long createdCustomerId = null;
        Long createdUserId = null;

        try {
            // 1. Admin logs in and creates a product
            mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"username\":\"\",\"password\":\"\"}"))
                    .andExpect(status().isBadRequest());
            MvcResult adminLogin = mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"username\":\"admin\",\"password\":\"Admin@123\"}"))
                    .andExpect(status().isOk())
                    .andReturn();
            MockHttpSession adminSession = (MockHttpSession) adminLogin.getRequest().getSession(false);

            mockMvc.perform(post("/api/products").session(adminSession)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"productName\":\"Invalid Plan\",\"category\":\"HEALTH\",\"description\":\"bad coverage\",\"coverageAmount\":0,\"durationMonths\":0}"))
                    .andExpect(status().isBadRequest());

            String productJson = """
                    {
                      "productName": "E2E Test Health Plan %s",
                      "category": "HEALTH",
                      "description": "Integration test health plan",
                      "coverageAmount": 250000.00,
                      "durationMonths": 12
                    }
                    """.formatted(uname);
            MvcResult prodRes = mockMvc.perform(post("/api/products")
                            .session(adminSession)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(productJson))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.productName").exists())
                    .andReturn();
            createdProductId = objectMapper.readTree(prodRes.getResponse().getContentAsString()).get("productId").asLong();
            mockMvc.perform(get("/api/products/" + createdProductId)).andExpect(status().isOk())
                    .andExpect(jsonPath("$.productId").value(createdProductId));
            mockMvc.perform(put("/api/products/" + createdProductId).session(adminSession)
                            .contentType(MediaType.APPLICATION_JSON).content(productJson))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.productName").exists());
            MvcResult unusedProduct = mockMvc.perform(post("/api/products").session(adminSession)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(productJson.replace("E2E Test Health Plan", "Unused E2E Plan")))
                    .andExpect(status().isCreated()).andReturn();
            unusedProductId = objectMapper.readTree(unusedProduct.getResponse().getContentAsString()).get("productId").asLong();
            mockMvc.perform(delete("/api/products/" + unusedProductId).session(adminSession))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.message").value("Product deleted successfully."));
            assertFalse(productRepository.existsById(unusedProductId));

            // 2. Customer registers and logs in
            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"username\":\"weak_" + uname + "\",\"email\":\"bad-email\",\"password\":\"123456\",\"fullName\":\"Invalid User\",\"phone\":\"abc\",\"address\":\"Test\"}"))
                    .andExpect(status().isBadRequest());

            String regJson = """
                    {
                      "username": "%s",
                      "email": "%s@example.com",
                      "password": "TestUser@123",
                      "fullName": "E2E Student",
                      "phone": "9876500000",
                      "address": "BMSCE Campus, Bengaluru"
                    }
                    """.formatted(uname, uname);
            MvcResult regRes = mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(regJson))
                    .andExpect(status().isCreated())
                    .andReturn();
            JsonNode regNode = objectMapper.readTree(regRes.getResponse().getContentAsString());
            createdUserId = regNode.get("userId").asLong();
            createdCustomerId = regNode.get("customerId").asLong();

            MvcResult custLogin = mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"username\":\"" + uname + "\",\"password\":\"TestUser@123\"}"))
                    .andExpect(status().isOk())
                    .andReturn();
            MockHttpSession custSession = (MockHttpSession) custLogin.getRequest().getSession(false);
            mockMvc.perform(get("/api/auth/me").session(custSession)).andExpect(status().isOk())
                    .andExpect(jsonPath("$.username").value(uname));
            mockMvc.perform(get("/api/customers/me").session(custSession)).andExpect(status().isOk())
                    .andExpect(jsonPath("$.customerId").value(createdCustomerId));
            mockMvc.perform(get("/api/customers").session(adminSession)).andExpect(status().isOk());

            mockMvc.perform(put("/api/customers/me").session(custSession)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"fullName\":\"Bad Update\",\"email\":\"not-email\",\"phone\":\"abc\",\"address\":\"Somewhere\"}"))
                    .andExpect(status().isBadRequest());
            mockMvc.perform(put("/api/customers/me").session(custSession)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"fullName\":\"E2E Updated\",\"email\":\"" + uname + "@example.com\",\"phone\":\"9876500001\",\"address\":\"Updated address\"}"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.fullName").value("E2E Updated"));

            // Protected routes reject anonymous users and customer access to admin data.
            mockMvc.perform(get("/api/policies")).andExpect(status().isUnauthorized());
            mockMvc.perform(get("/api/reports/summary").session(custSession)).andExpect(status().isForbidden());
            mockMvc.perform(put("/api/customers/" + createdCustomerId + "/activate").session(custSession))
                    .andExpect(status().isForbidden());

            // 3. Customer requests quotation and purchases policy
            mockMvc.perform(post("/api/policies/quote").session(custSession)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"productId\":" + createdProductId + ",\"coverageAmount\":0,\"durationMonths\":0}"))
                    .andExpect(status().isBadRequest());
            mockMvc.perform(post("/api/policies").session(custSession)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"productId\":" + createdProductId + ",\"coverageAmount\":0,\"durationMonths\":0}"))
                    .andExpect(status().isBadRequest());
            mockMvc.perform(post("/api/policies/quote")
                            .session(custSession)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"productId\":" + createdProductId + ",\"coverageAmount\":250000,\"durationMonths\":12}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.calculatedPremium").value(6750.0));

            MvcResult polRes = mockMvc.perform(post("/api/policies")
                            .session(custSession)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"productId\":" + createdProductId + ",\"durationMonths\":12}"))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.policyStatus").value("PENDING"))
                    .andReturn();
            createdPolicyId = objectMapper.readTree(polRes.getResponse().getContentAsString()).get("policyId").asLong();

            MvcResult rejectedPolicy = mockMvc.perform(post("/api/policies")
                            .session(custSession).contentType(MediaType.APPLICATION_JSON)
                            .content("{\"productId\":" + createdProductId + ",\"durationMonths\":12}"))
                    .andExpect(status().isCreated()).andReturn();
            rejectedPolicyId = objectMapper.readTree(rejectedPolicy.getResponse().getContentAsString()).get("policyId").asLong();
            mockMvc.perform(put("/api/policies/" + createdPolicyId + "/approve").session(adminSession))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.policyStatus").value("ACTIVE"));
            mockMvc.perform(put("/api/policies/" + rejectedPolicyId + "/reject").session(adminSession))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.policyStatus").value("REJECTED"));
            mockMvc.perform(get("/api/policies").session(adminSession)).andExpect(status().isOk());
            mockMvc.perform(get("/api/policies/" + createdPolicyId).session(custSession)).andExpect(status().isOk())
                    .andExpect(jsonPath("$.policyId").value(createdPolicyId));
            mockMvc.perform(delete("/api/policies/" + rejectedPolicyId).session(adminSession))
                    .andExpect(status().isMethodNotAllowed());

            // 4. Customer simulates failed payment, then succeeds -> policy becomes ACTIVE
            mockMvc.perform(post("/api/payments").session(custSession)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"policyId\":" + createdPolicyId + ",\"paymentMethod\":\"CASH\"}"))
                    .andExpect(status().isBadRequest());
            mockMvc.perform(post("/api/payments")
                            .session(custSession)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"policyId\":" + createdPolicyId + ",\"paymentMethod\":\"CARD\",\"simulateFailure\":true}"))
                    .andExpect(status().isBadRequest());

            MvcResult payRes = mockMvc.perform(post("/api/payments")
                            .session(custSession)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"policyId\":" + createdPolicyId + ",\"paymentMethod\":\"UPI\",\"simulateFailure\":false}"))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.paymentStatus").value("SUCCESS"))
                    .andReturn();
            long paymentId = objectMapper.readTree(payRes.getResponse().getContentAsString()).get("paymentId").asLong();

            mockMvc.perform(get("/api/payments/" + paymentId + "/receipt").session(custSession))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.receiptNumber").exists());
            mockMvc.perform(get("/api/payments").session(adminSession)).andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].paymentId").exists());
            mockMvc.perform(put("/api/payments/" + paymentId).session(adminSession)).andExpect(status().isNotFound());
            mockMvc.perform(delete("/api/payments/" + paymentId).session(adminSession)).andExpect(status().isNotFound());

            // 5. Customer submits invalid claim (excess amount), then valid claim
            String today = LocalDate.now().toString();
            String beforeCoverage = LocalDate.now().minusDays(1).toString();
            String tomorrow = LocalDate.now().plusDays(1).toString();
            mockMvc.perform(post("/api/claims").session(custSession).contentType(MediaType.APPLICATION_JSON)
                            .content("{\"policyId\":" + createdPolicyId + ",\"incidentDate\":\"" + beforeCoverage + "\",\"incidentDescription\":\"Before coverage\",\"requestedAmount\":1000}"))
                    .andExpect(status().isBadRequest());
            mockMvc.perform(post("/api/claims")
                            .session(custSession)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"policyId\":" + createdPolicyId + ",\"incidentDate\":\"" + tomorrow + "\",\"incidentDescription\":\"Future incident\",\"requestedAmount\":1000}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Incident date cannot be in the future"));

            mockMvc.perform(post("/api/claims")
                            .session(custSession)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"policyId\":" + createdPolicyId + ",\"incidentDate\":\"" + today + "\",\"incidentDescription\":\"Over limit\",\"requestedAmount\":999999}"))
                    .andExpect(status().isBadRequest());

            MvcResult claimRes = mockMvc.perform(post("/api/claims")
                            .session(custSession)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"policyId\":" + createdPolicyId + ",\"incidentDate\":\"" + today + "\",\"incidentDescription\":\"Hospital bill\",\"requestedAmount\":25000}"))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.claimStatus").value("SUBMITTED"))
                    .andReturn();
            createdClaimId = objectMapper.readTree(claimRes.getResponse().getContentAsString()).get("claimId").asLong();
            mockMvc.perform(get("/api/claims").session(adminSession)).andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].claimId").exists());
            mockMvc.perform(get("/api/claims/" + createdClaimId).session(custSession)).andExpect(status().isOk())
                    .andExpect(jsonPath("$.claimNumber").exists());

            // Customer claim tracking is read-only; every admin review action is forbidden.
            mockMvc.perform(put("/api/claims/" + createdClaimId + "/review").session(custSession))
                    .andExpect(status().isForbidden());
            mockMvc.perform(put("/api/claims/" + createdClaimId + "/approve").session(custSession)
                            .contentType(MediaType.APPLICATION_JSON).content("{\"settlementAmount\":1000}"))
                    .andExpect(status().isForbidden());
            mockMvc.perform(put("/api/claims/" + createdClaimId + "/reject").session(custSession)
                            .contentType(MediaType.APPLICATION_JSON).content("{\"rejectionReason\":\"Not allowed\"}"))
                    .andExpect(status().isForbidden());
            mockMvc.perform(put("/api/claims/" + createdClaimId + "/settle").session(custSession))
                    .andExpect(status().isForbidden());

            // 6. File upload validation: reject .exe, accept .pdf
            MockMultipartFile badFile = new MockMultipartFile("file", "malware.exe", "application/octet-stream", "MZ".getBytes());
            mockMvc.perform(multipart("/api/claims/" + createdClaimId + "/documents").file(badFile).session(custSession))
                    .andExpect(status().isBadRequest());

            MockMultipartFile goodPdf = new MockMultipartFile("file", "hospital_bill.pdf", "application/pdf", "%PDF-1.4 test".getBytes());
            mockMvc.perform(multipart("/api/claims/" + createdClaimId + "/documents")
                            .file(new MockMultipartFile("file", "too-large.pdf", "application/pdf", new byte[5 * 1024 * 1024 + 1])).session(custSession))
                    .andExpect(status().isBadRequest());
            MvcResult docResult = mockMvc.perform(multipart("/api/claims/" + createdClaimId + "/documents").file(goodPdf).session(custSession))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.originalFilename").value("hospital_bill.pdf")).andReturn();
            long documentId = objectMapper.readTree(docResult.getResponse().getContentAsString()).get("documentId").asLong();
            mockMvc.perform(get("/api/claims/" + createdClaimId + "/documents/" + documentId).session(custSession))
                    .andExpect(status().isOk());
            MockMultipartFile replacementPdf = new MockMultipartFile("file", "updated_bill.pdf", "application/pdf", "%PDF-1.4 updated".getBytes());
            mockMvc.perform(multipart("/api/claims/" + createdClaimId + "/documents/" + documentId).file(replacementPdf).with(request -> {
                        request.setMethod("PUT");
                        return request;
                    }).session(custSession))
                    .andExpect(status().isForbidden());
            MvcResult replacedDocument = mockMvc.perform(multipart("/api/claims/" + createdClaimId + "/documents/" + documentId).file(replacementPdf).with(request -> {
                        request.setMethod("PUT");
                        return request;
                    }).session(adminSession))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.documentId").value(documentId))
                    .andExpect(jsonPath("$.originalFilename").value("updated_bill.pdf")).andExpect(jsonPath("$.active").value(true)).andReturn();
            assertNotNull(replacedDocument);
            mockMvc.perform(delete("/api/claims/" + createdClaimId + "/documents/" + documentId).session(custSession))
                    .andExpect(status().isForbidden());
            mockMvc.perform(delete("/api/claims/" + createdClaimId + "/documents/" + documentId).session(adminSession))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.active").value(false));
            mockMvc.perform(get("/api/claims/" + createdClaimId + "/documents/" + documentId).session(adminSession))
                    .andExpect(status().isBadRequest());
            mockMvc.perform(get("/api/claims/" + createdClaimId).session(adminSession))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.documents").isEmpty());
            mockMvc.perform(put("/api/claims/" + createdClaimId).session(adminSession)).andExpect(status().isMethodNotAllowed());
            mockMvc.perform(delete("/api/claims/" + createdClaimId).session(adminSession)).andExpect(status().isMethodNotAllowed());

            // 7. Admin approves claim
            mockMvc.perform(put("/api/claims/" + createdClaimId + "/approve").session(adminSession)
                            .contentType(MediaType.APPLICATION_JSON).content("{\"settlementAmount\":0}"))
                    .andExpect(status().isBadRequest());
            mockMvc.perform(put("/api/claims/" + createdClaimId + "/approve").session(adminSession)
                            .contentType(MediaType.APPLICATION_JSON).content("{\"settlementAmount\":26000}"))
                    .andExpect(status().isBadRequest());
            mockMvc.perform(put("/api/claims/" + createdClaimId + "/approve")
                            .session(adminSession)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"settlementAmount\":22000}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.claimStatus").value("APPROVED"));
            mockMvc.perform(put("/api/claims/" + createdClaimId + "/settle").session(adminSession))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.claimStatus").value("SETTLED"));

            // A second claim exercises the rejection path and persists the reason.
            MvcResult rejectedRes = mockMvc.perform(post("/api/claims")
                            .session(custSession)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"policyId\":" + createdPolicyId + ",\"incidentDate\":\"" + today + "\",\"incidentDescription\":\"Test rejection path\",\"requestedAmount\":12000}"))
                    .andExpect(status().isCreated())
                    .andReturn();
            rejectedClaimId = objectMapper.readTree(rejectedRes.getResponse().getContentAsString()).get("claimId").asLong();
            mockMvc.perform(put("/api/claims/" + rejectedClaimId + "/reject")
                            .session(adminSession).contentType(MediaType.APPLICATION_JSON)
                            .content("{\"rejectionReason\":\" \"}"))
                    .andExpect(status().isBadRequest());
            mockMvc.perform(put("/api/claims/" + rejectedClaimId + "/reject")
                            .session(adminSession)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"rejectionReason\":\"Supporting evidence is incomplete\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.claimStatus").value("REJECTED"))
                    .andExpect(jsonPath("$.rejectionReason").value("Supporting evidence is incomplete"));
            mockMvc.perform(put("/api/policies/" + createdPolicyId + "/cancel").session(custSession))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.policyStatus").value("CANCELLED"));

            // A product with policy history is deactivated rather than hard-deleted.
            mockMvc.perform(delete("/api/products/" + createdProductId).session(adminSession))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("deactivated")));

            // 8. Admin reports endpoint
            mockMvc.perform(get("/api/reports/summary").session(adminSession))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalCustomers").isNumber());
            MvcResult security = mockMvc.perform(get("/api/security/dashboard").session(adminSession))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.recentLoginAttempts").isArray())
                    .andExpect(jsonPath("$.recentAuditLogs").isArray()).andReturn();
            JsonNode securityData = objectMapper.readTree(security.getResponse().getContentAsString());
            assertFalse(securityData.get("recentLoginAttempts").isEmpty());
            assertFalse(securityData.get("recentAuditLogs").isEmpty());
            boolean sawTestLogin = false;
            for (JsonNode attempt : securityData.get("recentLoginAttempts")) {
                if (uname.equals(attempt.get("username").asText())) sawTestLogin = true;
            }
            assertTrue(sawTestLogin);
            JsonNode event = securityData.get("recentEvents").get(0);
            MvcResult investigated = mockMvc.perform(put("/api/security/events/" + event.get("eventId").asLong() + "/investigate").session(adminSession))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.investigated").value(true)).andReturn();
            assertNotNull(investigated);
            mockMvc.perform(put("/api/security/events/" + event.get("eventId").asLong()).session(adminSession)).andExpect(status().isNotFound());
            mockMvc.perform(delete("/api/security/events/" + event.get("eventId").asLong() + "/investigate").session(adminSession)).andExpect(status().isMethodNotAllowed());
            JsonNode loginAttempt = securityData.get("recentLoginAttempts").get(0);
            mockMvc.perform(put("/api/security/login-attempts/" + loginAttempt.get("attemptId").asLong()).session(adminSession))
                    .andExpect(status().isNotFound());
            mockMvc.perform(delete("/api/security/login-attempts/" + loginAttempt.get("attemptId").asLong()).session(adminSession))
                    .andExpect(status().isNotFound());
            JsonNode auditLog = securityData.get("recentAuditLogs").get(0);
            mockMvc.perform(put("/api/security/audit-logs/" + auditLog.get("auditId").asLong()).session(adminSession))
                    .andExpect(status().isNotFound());
            mockMvc.perform(delete("/api/security/audit-logs/" + auditLog.get("auditId").asLong()).session(adminSession))
                    .andExpect(status().isNotFound());

        } finally {
            // Clean up test rows in reverse FK order
            if (createdClaimId != null) {
                claimDocumentRepository.findByClaimClaimIdOrderByUploadedAtDesc(createdClaimId)
                        .forEach(claimDocumentRepository::delete);
                claimRepository.deleteById(createdClaimId);
            }
            if (rejectedClaimId != null) {
                claimDocumentRepository.findByClaimClaimIdOrderByUploadedAtDesc(rejectedClaimId)
                        .forEach(claimDocumentRepository::delete);
                claimRepository.deleteById(rejectedClaimId);
            }
            if (createdCustomerId != null) {
                paymentRepository.findByCustomerIdWithDetails(createdCustomerId)
                        .forEach(paymentRepository::delete);
            }
            if (createdPolicyId != null) {
                policyRepository.deleteById(createdPolicyId);
            }
            if (rejectedPolicyId != null) {
                policyRepository.deleteById(rejectedPolicyId);
            }
            if (createdProductId != null) {
                productRepository.deleteById(createdProductId);
            }
            if (unusedProductId != null && productRepository.existsById(unusedProductId)) {
                productRepository.deleteById(unusedProductId);
            }
            if (createdCustomerId != null) {
                customerRepository.deleteById(createdCustomerId);
            }
            if (createdUserId != null) {
                userRepository.deleteById(createdUserId);
            }
        }
    }
}
