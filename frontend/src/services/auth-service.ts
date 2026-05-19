import { supabase } from "@/lib/supabase";

export const authService = {
  login: async (data: any) => {
    const { data: authData, error } = await supabase.auth.signInWithPassword({
      email: data.email,
      password: data.password,
    });
    if (error) throw error;
    
    // Fetch profile data from our custom table
    const { data: profile } = await supabase
      .from('profiles')
      .select('*')
      .eq('id', authData.user.id)
      .single();

    return {
      user: {
        ...authData.user,
        ...profile
      },
      session: authData.session
    };
  },

  signInWithOAuth: async (provider: 'google' | 'github') => {
    const { data, error } = await supabase.auth.signInWithOAuth({
      provider,
      options: {
        redirectTo: `${window.location.origin}/auth/callback`,
      }
    });
    if (error) throw error;
    return data;
  },

  register: async (data: any) => {
    const { data: authData, error } = await supabase.auth.signUp({
      email: data.email,
      password: data.password,
      options: {
        data: {
          full_name: data.name,
        }
      }
    });
    if (error) throw error;

    // Note: Profiles are usually created via a database trigger in Supabase
    // But we can also insert manually if trigger isn't set up
    await supabase.from('profiles').insert({
      id: authData.user!.id,
      email: data.email,
      full_name: data.name,
      role: data.role || 'CANDIDATE'
    });

    return authData;
  },

  getCurrentUser: async () => {
    const { data: { user } } = await supabase.auth.getUser();
    if (!user) return null;

    const { data: profile } = await supabase
      .from('profiles')
      .select('*')
      .eq('id', user.id)
      .single();

    return {
      ...user,
      ...profile
    };
  },

  logout: async () => {
    await supabase.auth.signOut();
  },
};
