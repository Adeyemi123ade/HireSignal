import apiClient from "@/lib/api-client";

export const assessmentService = {
  // Assessment Template Management
  createAssessment: async (data: any) => {
    const response = await apiClient.post("/api/v1/assessments", data);
    return response.data;
  },

  getMyAssessments: async () => {
    const response = await apiClient.get("/api/v1/assessments/my");
    return response.data;
  },

  getAssessmentDetail: async (id: string) => {
    const response = await apiClient.get(`/api/v1/assessments/${id}`);
    return response.data;
  },

  publishAssessment: async (id: string) => {
    const response = await apiClient.post(`/api/v1/assessments/${id}/publish`);
    return response.data;
  },

  generateAiAssessment: async (data: any) => {
    const response = await apiClient.post("/api/v1/assessments/generate-ai", data);
    return response.data;
  },

  // Assessment Session Interaction
  startSession: async (assessmentId: string, config: any = {}) => {
    const response = await apiClient.post(`/api/v1/assessment-sessions/start/${assessmentId}`, config);
    return response.data;
  },

  getQuestion: async (sessionId: string, index: number) => {
    const response = await apiClient.get(`/api/v1/assessment-sessions/${sessionId}/questions/${index}`);
    return response.data;
  },

  saveResponse: async (sessionId: string, data: any) => {
    const response = await apiClient.post(`/api/v1/assessment-sessions/${sessionId}/responses`, data);
    return response.data;
  },

  logIntegrityEvent: async (sessionId: string, data: any) => {
    const response = await apiClient.post(`/api/v1/assessment-sessions/${sessionId}/integrity-events`, data);
    return response.data;
  },

  submitSession: async (sessionId: string) => {
    const response = await apiClient.post(`/api/v1/assessment-sessions/${sessionId}/submit`);
    return response.data;
  },
};
