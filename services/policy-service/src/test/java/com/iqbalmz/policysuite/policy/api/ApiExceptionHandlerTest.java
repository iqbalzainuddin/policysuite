package com.iqbalmz.policysuite.policy.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.iqbalmz.policysuite.common.error.ConflictException;


public class ApiExceptionHandlerTest {
    private MockMvc mockMvc;

    @BeforeEach
    void setUp(){
        mockMvc = MockMvcBuilders
            .standaloneSetup(new TriggerController())
            .setControllerAdvice(new ApiExceptionHandler())
            .build();
    }

    @Test
    void conflict_returnsProblemDetail409() throws Exception {
        mockMvc.perform(get("/trigger/conflict"))
            .andExpect(status().isConflict())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.title").value("Policy update conflict"))
            .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void optimisticLockFailure_returnsProblemDetail409() throws Exception {
        mockMvc.perform(get("/trigger/optimistic"))
            .andExpect(status().isConflict())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.title").value("Policy update conflict"))
            .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void dataIntegrityViolation_returnsProblemDetail409() throws Exception {
        mockMvc.perform(get("/trigger/integrity"))
            .andExpect(status().isConflict())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.title").value("Data integrity violation"))
            .andExpect(jsonPath("$.status").value(409))
            .andExpect(jsonPath("$.detail").value("Request violates a data integrity rule"));
    }

    @RequestMapping("/trigger")
    @RestController
    static class TriggerController {
        @GetMapping("/conflict")
        void conflict() {
            throw new ConflictException("Stale policy version");
        }
        
        @GetMapping("/optimistic")
        void optimistic() {
            throw new ObjectOptimisticLockingFailureException("PolicyJpaEntity", "id");
        }

        @GetMapping("/integrity")
        void integrity() {
            throw new DataIntegrityViolationException("check constraint violated");
        }
    }
}
