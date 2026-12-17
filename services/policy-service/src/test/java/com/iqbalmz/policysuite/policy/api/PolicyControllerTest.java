package com.iqbalmz.policysuite.policy.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class PolicyControllerTest {
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @Autowired MockMvc mockMvc;

    @Test
    void createPolicy_returnsCreated() throws Exception {
        mockMvc.perform(post("/api/policies")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "holderName": "Iqbal",
                            "holderEmail": "iqbal@example.com",
                            "coverages": [
                                {"peril": "COLLISION", "limit": 10000.00, "deductible": 500.00}
                            ],
                            "premium": 120.00,
                            "currency": "USD",
                            "effectiveFrom": "2026-01-01",
                            "effectiveTo": "2026-12-31"
                        }
                        """))
            .andExpect(status().isCreated())
            .andExpect(header().exists("Location"))
            .andExpect(jsonPath("$.id").isNotEmpty())
            .andExpect(jsonPath("$.holderName").value("Iqbal"))
            .andExpect(jsonPath("$.holderEmail").value("iqbal@example.com"))
            .andExpect(jsonPath("$.status").value("DRAFT"))
            .andExpect(jsonPath("$.premium").value(120.00))
            .andExpect(jsonPath("$.currency").value("USD"))
            .andExpect(jsonPath("$.coverages[0].peril").value("COLLISION"));
    }

    @Test
    void getPolicy_afterCreate_returnsPolicy() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/policies")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "holderName": "John",
                          "holderEmail": "john@example.com",
                          "coverages": [
                            {"peril": "COLLISION", "limit": 10000.00, "deductible": 500.00}
                          ],
                          "premium": 120.00,
                          "currency": "USD",
                          "effectiveFrom": "2026-01-01",
                          "effectiveTo": "2026-12-31"
                        }
                        """))
            .andExpect(status().isCreated())
            .andReturn();
        
        String body = result.getResponse().getContentAsString();
        String id = body.split("\"id\":\"")[1].split("\"")[0];

        mockMvc.perform(get("/api/policies/{id}", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id))
            .andExpect(jsonPath("$.holderName").value("John"))
            .andExpect(jsonPath("$.status").value("DRAFT"));
    }

    @Test
    void createPolicy_invalidInput_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/policies")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "holderName": "",
                            "holderEmail": "",
                            "premium": -1,
                            "currency": ""
                        }
                        """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.title").value("Validation failed"))
            .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void getPolicy_unknown_returnsNotFound() throws Exception {
        mockMvc.perform(get("/api/policies/{id}", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.title").value("Policy not found"))
            .andExpect(jsonPath("$.status").value(404));
    }
}
