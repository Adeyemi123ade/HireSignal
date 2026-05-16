import apiClient from "@/lib/api-client";

export const recruiterService = {
  getMyJobs: async () => {
    const response = await apiClient.get("/api/v1/jobs/my");
    return response.data;
  },

  getApplications: async (jobId: string) => {
    const response = await apiClient.get(`/api/v1/jobs/${jobId}/applications`);
    return response.data;
  },

  searchTalent: async (filters: any) => {
    const response = await apiClient.post("/api/v1/recruiters/talent/search", filters);
    return response.data;
  },

  updateApplicationStatus: async (applicationId: string, status: string) => {
    const response = await apiClient.patch(`/api/v1/recruiters/pipeline/applications/${applicationId}/status`, null, {
      params: { status }
    });
    return response.data;
  },

  scheduleInterview: async (applicationId: string, data: any) => {
    const response = await apiClient.post(`/api/v1/recruiters/pipeline/applications/${applicationId}/interviews`, data);
    return response.data;
  },

  createOffer: async (applicationId: string, data: any) => {
    const response = await apiClient.post(`/api/v1/recruiters/pipeline/applications/${applicationId}/offers`, data);
    return response.data;
  },
};
