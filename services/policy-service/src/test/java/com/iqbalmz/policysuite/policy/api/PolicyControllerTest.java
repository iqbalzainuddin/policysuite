package com.iqbalmz.policysuite.policy.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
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

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class PolicyControllerTest {
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    private JsonNode createPolicyJson(String holderName, BigDecimal premium) throws Exception {
        String body = """
            {
                "holderName": "%s",
                "holderEmail": "client@example.com",
                "coverages": [
                    {
                        "peril": "COLLISION",
                        "limit": 10000.00,
                        "deductible": 500.00
                    }
                ],
                "premium": %s,
                "currency": "USD",
                "effectiveFrom": "2026-01-01",
                "effectiveTo": "2026-12-31"
            }
            """.formatted(holderName, premium);
        
        String response = mockMvc.perform(post("/api/policies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();

        return objectMapper.readTree(response);
    }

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

    @Test
    void updatePolicy_withCurrentVersion_returnsOkAndIncrementVersion() throws Exception {
        JsonNode created = createPolicyJson("Iqbal", new BigDecimal("120.00"));
        String id = created.get("id").asString();
        long version = created.get("version").asLong();

        String updateBody = """
            {
                "expectedVersion": %d,
                "holderName": "Iqbal Updated",
                "holderEmail": "iqbal.updated@example.com",
                "coverages": [
                    {
                        "peril": "COLLISION",
                        "limit": 15000.00,
                        "deductible": 500.00
                    }
                ],
                "premium": 135.50,
                "currency": "USD",
                "effectiveFrom": "2026-01-01",
                "effectiveTo": "2026-12-31"
            }
            """.formatted(version);

        mockMvc.perform(put("/api/policies/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id))
            .andExpect(jsonPath("$.holderName").value("Iqbal Updated"))
            .andExpect(jsonPath("$.premium").value(135.50))
            .andExpect(jsonPath("$.version").value(version + 1));
    }

    @Test
    void updatePolicy_withStaleVersion_returnsConflictAndDoesNotOverwrite() throws Exception {
        JsonNode created = createPolicyJson("Iqbal", new BigDecimal("120.00"));
        String id = created.get("id").asString();
        long version = created.get("version").asLong();

        String firstUpdate = """
            {
                "expectedVersion": %d,
                "holderName": "First Winner",
                "holderEmail": "first@example.com",
                "coverages": [
                    {
                        "peril": "COLLISION",
                        "limit": 10000.00,
                        "deductible": 500.00
                    }
                ],
                "premium": 130.00,
                "currency": "USD",
                "effectiveFrom": "2026-01-01",
                "effectiveTo": "2026-12-31"
            }
            """.formatted(version);

        mockMvc.perform(put("/api/policies/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(firstUpdate))
            .andExpect(status().isOk());

        String staleUpdate = firstUpdate
            .replace("First Winner", "Stale Loser")
            .replace("130.00", "140.00");

        mockMvc.perform(put("/api/policies/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(staleUpdate))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.title").value("Policy update conflict"))
            .andExpect(jsonPath("$.status").value(409));

        mockMvc.perform(get("/api/policies/{id}", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.holderName").value("First Winner"))
            .andExpect(jsonPath("$.premium").value(130.00))
            .andExpect(jsonPath("$.version").value(version + 1));
    }

    @Test
    void updatePolicy_unknownId_returnsNotFound() throws Exception {
        String body = """
            {
                "expectedVersion": 0,
                "holderName": "Nobody",
                "holderEmail": "nobody@example.com",
                "coverages": [
                    {
                        "peril": "COLLISION",
                        "limit": 10000.00,
                        "deductible": 500.00
                    }
                ],
                "premium": 120.00,
                "currency": "USD",
                "effectiveFrom": "2026-01-01",
                "effectiveTo": "2026-12-31"
            }
            """;

        mockMvc.perform(put("/api/policies/{id}", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.title").value("Policy not found"));
    }
}
