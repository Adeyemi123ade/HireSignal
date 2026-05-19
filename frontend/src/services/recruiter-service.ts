import { supabase } from "@/lib/supabase";

export const recruiterService = {
  getMyJobs: async () => {
    const { data: { user } } = await supabase.auth.getUser();
    const { data, error } = await supabase
      .from('job_postings')
      .select('*, job_applications(count)')
      .eq('recruiter_id', user?.id)
      .order('posted_at', { ascending: false });
    
    if (error) throw error;
    return { 
      data: data.map((job: any) => ({
        ...job,
        applicants: job.job_applications[0]?.count || 0
      }))
    };
  },

  getApplications: async (jobId: string) => {
    const { data, error } = await supabase
      .from('job_applications')
      .select('*, profiles(*)')
      .eq('job_id', jobId);
    
    if (error) throw error;
    return { data };
  },

  searchTalent: async (filters: any) => {
    let query = supabase
      .from('profiles')
      .select('*')
      .eq('role', 'CANDIDATE');
    
    if (filters.minTrustScore) {
      query = query.gte('trust_score', filters.minTrustScore);
    }

    const { data, error } = await query.order('trust_score', { ascending: false });
    
    if (error) throw error;
    return { data };
  },

  updateApplicationStatus: async (applicationId: string, status: string) => {
    const { data, error } = await supabase
      .from('job_applications')
      .update({ status })
      .eq('id', applicationId)
      .select()
      .single();
    
    if (error) throw error;
    return { data };
  },

  scheduleInterview: async (applicationId: string, data: any) => {
    // For now, we'll log this as a placeholder or use a separate interviews table
    console.log("Scheduling interview for", applicationId, data);
    return { success: true };
  },

  createOffer: async (applicationId: string, data: any) => {
    console.log("Creating offer for", applicationId, data);
    return { success: true };
  },
};
