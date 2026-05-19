import { supabase } from "@/lib/supabase";

export const candidateService = {
  getDashboard: async () => {
    const { data: { user } } = await supabase.auth.getUser();
    if (!user) return null;

    // Fetch profile
    const { data: profile } = await supabase
      .from('profiles')
      .select('*')
      .eq('id', user.id)
      .single();
    
    // Fetch statistics (count certificates and assessments)
    const { count: certificatesCount } = await supabase
      .from('assessment_sessions')
      .select('*', { count: 'exact', head: true })
      .eq('candidate_id', user.id)
      .eq('status', 'SUBMITTED');

    const { count: activeInterests } = await supabase
      .from('job_applications')
      .select('*', { count: 'exact', head: true })
      .eq('candidate_id', user.id);
    
    return {
      data: {
        ...profile,
        profileViews: Math.floor(Math.random() * 200) + 50, // Mocked visibility for now
        activeInterests: activeInterests || 0,
        certificates: certificatesCount || 0,
        competencyPercentile: profile?.trust_score ? Math.floor(profile.trust_score * 0.95) : 85
      }
    };
  },

  getProfile: async () => {
    const { data: { user } } = await supabase.auth.getUser();
    if (!user) return null;

    const { data, error } = await supabase
      .from('profiles')
      .select('*')
      .eq('id', user.id)
      .single();
      
    if (error) throw error;
    return { data };
  },

  updateProfile: async (data: any) => {
    const { data: { user } } = await supabase.auth.getUser();
    if (!user) return null;

    const { data: updatedData, error } = await supabase
      .from('profiles')
      .update(data)
      .eq('id', user.id)
      .select()
      .single();

    if (error) throw error;
    return { data: updatedData };
  },
};
