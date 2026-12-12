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
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class PolicyControllerTest {
    @Autowired MockMvc mockMvc;

    @Test
    void createPolicy_returnsCreated() throws Exception {
        mockMvc.perform(post("/api/policies")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "holderName": "Iqbal",
                            "premiumAmount": 120.00,
                            "currency": "USD"
                        }
                        """))
            .andExpect(status().isCreated())
            .andExpect(header().exists("Location"))
            .andExpect(jsonPath("$.id").isNotEmpty())
            .andExpect(jsonPath("$.holderName").value("Iqbal"))
            .andExpect(jsonPath("$.premiumAmount").value(120.00))
            .andExpect(jsonPath("$.currency").value("USD"));
    }

    @Test
    void createPolicy_invalidInput_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/policies")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "holderName": "",
                            "premiumAmount": -1,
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
    void getPolicy_afterCreate_returnsPolicy() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/policies")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "holderName": "John",
                            "premiumAmount": 150.00,
                            "currency": "EUR"
                        }
                        """))
            .andExpect(status().isCreated())
            .andReturn();
        
        String body = result.getResponse().getContentAsString();
        String id = body.substring(body.indexOf("\"id\":") + 6, body.indexOf("\"id\":") + 42);

        mockMvc.perform(get("/api/policies/{id}", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id))
            .andExpect(jsonPath("$.holderName").value("John"));
    }
}
