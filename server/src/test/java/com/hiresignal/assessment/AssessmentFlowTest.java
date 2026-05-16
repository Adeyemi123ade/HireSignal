package com.hiresignal.assessment;

import com.hiresignal.BaseIntegrationTest;
import com.hiresignal.assessment.service.AssessmentService;
import com.hiresignal.assessment.service.AssessmentSessionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import com.hiresignal.infrastructure.ai.AiService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class AssessmentFlowTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AiService aiService;

    @Test
    @WithMockUser(roles = "RECRUITER")
    void recruiterShouldBeAbleToViewMyAssessments() throws Exception {
        mockMvc.perform(get("/api/v1/assessments/my"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "CANDIDATE")
    void candidateShouldNotBeAbleToAccessRecruiterEndpoints() throws Exception {
        mockMvc.perform(get("/api/v1/assessments/my"))
                .andExpect(status().isForbidden());
    }
}
