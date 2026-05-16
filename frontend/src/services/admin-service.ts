import apiClient from "@/lib/api-client";

export const adminService = {
  getStats: async () => {
    const response = await apiClient.get("/api/v1/admin/stats");
    return response.data;
  },

  moderateUser: async (data: any) => {
    const response = await apiClient.post("/api/v1/admin/users/moderate", data);
    return response.data;
  },

  updateCaseStatus: async (caseId: string, status: string, notes?: string) => {
    const response = await apiClient.patch(`/api/v1/admin/cases/${caseId}/status`, null, {
      params: { status, notes }
    });
    return response.data;
  },
};
