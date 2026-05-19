import { supabase } from "@/lib/supabase";

export const candidateService = {

  getDashboard: async () => {
    const { data: { user } } = await supabase.auth.getUser();
    if (!user) return null;

    // Run all queries in parallel
    const [profileRes, sessionsRes, applicationsRes, logsRes, viewsRes] = await Promise.all([
      supabase
        .from("profiles")
        .select("*")
        .eq("id", user.id)
        .single(),

      supabase
        .from("assessment_sessions")
        .select("id, score, integrity_score, completed_at, assessments(title, category)")
        .eq("candidate_id", user.id)
        .eq("status", "SUBMITTED")
        .order("completed_at", { ascending: false }),

      supabase
        .from("job_applications")
        .select("id, status, created_at, job_postings(title, location, profiles!recruiter_id(full_name, email))")
        .eq("candidate_id", user.id)
        .order("created_at", { ascending: false })
        .limit(4),

      supabase
        .from("integrity_logs")
        .select("event_type, confidence, logged_at, assessment_sessions!session_id(id)")
        .in(
          "session_id",
          // sub-select candidate's session IDs
          (await supabase
            .from("assessment_sessions")
            .select("id")
            .eq("candidate_id", user.id)
            .then((r) => (r.data ?? []).map((s) => s.id)))
        )
        .order("logged_at", { ascending: false })
        .limit(5),

      // Real profile views counter
      supabase
        .from("profiles")
        .select("profile_views")
        .eq("id", user.id)
        .single(),
    ]);

    const profile      = profileRes.data;
    const sessions     = sessionsRes.data ?? [];
    const applications = applicationsRes.data ?? [];
    const logs         = logsRes.data ?? [];
    const profileViews = viewsRes.data?.profile_views ?? 0;

    const certificates = sessions.filter((s: any) => (s.score ?? 0) >= 70).length;

    return {
      data: {
        ...profile,
        profileViews,
        activeInterests:      applications.length,
        certificates,
        competencyPercentile: profile?.trust_score
          ? Math.floor(profile.trust_score * 0.95)
          : 0,
        recentSessions:    sessions.slice(0, 3),
        recentApplications: applications,
        integrityLogs:     logs,
      },
    };
  },

  getProfile: async () => {
    const { data: { user } } = await supabase.auth.getUser();
    if (!user) return null;

    const { data, error } = await supabase
      .from("profiles")
      .select("*")
      .eq("id", user.id)
      .single();

    if (error) throw error;
    return { data };
  },

  updateProfile: async (updates: any) => {
    const { data: { user } } = await supabase.auth.getUser();
    if (!user) return null;

    const { data, error } = await supabase
      .from("profiles")
      .update(updates)
      .eq("id", user.id)
      .select()
      .single();

    if (error) throw error;
    return { data };
  },

  // Increment profile view counter when a recruiter visits
  incrementProfileViews: async (candidateId: string) => {
    await supabase.rpc("increment_profile_views", { candidate_id: candidateId });
  },
};