import { supabase } from "@/lib/supabase";

export const candidateService = {
  getDashboard: async () => {
    // In Supabase, we fetch from the profiles table
    const { data: { user } } = await supabase.auth.getUser();
    if (!user) return null;

    const { data: profile, error } = await supabase
      .from('profiles')
      .select('*')
      .eq('id', user.id)
      .single();
    
    if (error) throw error;
    
    // We can aggregate stats here or from other tables
    return {
      data: {
        ...profile,
        profileViews: 128, // Mocked for now, could be in a separate table
        activeInterests: 12,
        certificates: 8,
        competencyPercentile: 95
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
