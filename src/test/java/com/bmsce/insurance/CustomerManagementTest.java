package com.bmsce.insurance;

import com.bmsce.insurance.entity.User;
import com.bmsce.insurance.repository.CustomerRepository;
import com.bmsce.insurance.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CustomerManagementTest {
    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper mapper;
    @Autowired private UserRepository users;
    @Autowired private CustomerRepository customers;

    @Test
    void adminCanCreateEditAndDeactivateCustomer() throws Exception {
        MockHttpSession admin = (MockHttpSession) mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"Admin@123\"}"))
                .andExpect(status().isOk()).andReturn().getRequest().getSession(false);
        String username = "customer_manage_" + System.currentTimeMillis();
        Long userId = null;
        try {
            MvcResult created = mvc.perform(post("/api/customers").session(admin)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"username":"%s","password":"TempPass123","fullName":"Customer Test","email":"%s@example.com","phone":"9876500000","address":"Bengaluru"}
                                    """.formatted(username, username)))
                    .andExpect(status().isCreated()).andExpect(jsonPath("$.active").value(true)).andReturn();
            JsonNode response = mapper.readTree(created.getResponse().getContentAsString());
            long customerId = response.get("customerId").asLong();
            userId = response.get("userId").asLong();

            mvc.perform(put("/api/customers/" + customerId).session(admin)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"fullName\":\"Updated Name\",\"email\":\"" + username + "@example.com\",\"phone\":\"9876500001\",\"address\":\"Updated address\"}"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.fullName").value("Updated Name"));

            mvc.perform(delete("/api/customers/" + customerId).session(admin))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.active").value(false));
            assertFalse(users.findById(userId).orElseThrow().isEnabled());

            mvc.perform(put("/api/customers/" + customerId + "/activate").session(admin))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.active").value(true));
            assertTrue(users.findById(userId).orElseThrow().isEnabled());
        } finally {
            if (userId != null) {
                customers.findByUserUsername(username).ifPresent(customers::delete);
                users.findById(userId).ifPresent(users::delete);
            }
        }
    }
}
