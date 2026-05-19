import { supabaseAdmin } from "@/lib/supabase-server";

// ─── Types ────────────────────────────────────────────────────────────────────

export interface AdminStats {
  totalCandidates: number;
  totalRecruiters: number;
  totalAssessments: number;
  totalSessions: number;
  completedSessions: number;
  averageTrustScore: number;
  passRate: number;
  verifiedCandidates: number;
  activeJobPostings: number;
  totalApplications: number;
  recentSignups: number;       // last 7 days
  platformActivityToday: number;
}

// ─── Admin Stats ──────────────────────────────────────────────────────────────

export const adminService = {

  getStats: async (): Promise<AdminStats> => {
    const sevenDaysAgo = new Date(Date.now() - 7 * 24 * 60 * 60 * 1000).toISOString();
    const todayStart  = new Date().toISOString().split("T")[0];

    // Run all queries in parallel
    const [
      candidatesRes,
      recruitersRes,
      assessmentsRes,
      sessionsRes,
      completedRes,
      trustRes,
      verifiedRes,
      jobsRes,
      applicationsRes,
      recentSignupsRes,
      activityTodayRes,
    ] = await Promise.all([
      supabaseAdmin.from("profiles").select("id", { count: "exact", head: true }).eq("role", "CANDIDATE"),
      supabaseAdmin.from("profiles").select("id", { count: "exact", head: true }).eq("role", "RECRUITER"),
      supabaseAdmin.from("assessments").select("id", { count: "exact", head: true }),
      supabaseAdmin.from("assessment_sessions").select("id", { count: "exact", head: true }),
      supabaseAdmin.from("assessment_sessions").select("id, score", { count: "exact" }).eq("status", "SUBMITTED"),
      supabaseAdmin.from("profiles").select("trust_score").eq("role", "CANDIDATE"),
      supabaseAdmin.from("profiles").select("id", { count: "exact", head: true }).eq("role", "CANDIDATE").eq("identity_verified", true),
      supabaseAdmin.from("job_postings").select("id", { count: "exact", head: true }).eq("status", "OPEN"),
      supabaseAdmin.from("job_applications").select("id", { count: "exact", head: true }),
      supabaseAdmin.from("profiles").select("id", { count: "exact", head: true }).gte("created_at", sevenDaysAgo),
      supabaseAdmin.from("assessment_sessions").select("id", { count: "exact", head: true }).gte("started_at", todayStart),
    ]);

    // Calculate average trust score
    const trustScores = (trustRes.data ?? []).map((p) => p.trust_score ?? 0);
    const avgTrust = trustScores.length > 0
      ? Math.round(trustScores.reduce((a, b) => a + b, 0) / trustScores.length)
      : 0;

    // Calculate pass rate
    const completedSessions = completedRes.data ?? [];
    const passedCount = completedSessions.filter(
      (s) => (s.score ?? 0) >= 70
    ).length;
    const passRate = completedSessions.length > 0
      ? Math.round((passedCount / completedSessions.length) * 100)
      : 0;

    return {
      totalCandidates:       candidatesRes.count   ?? 0,
      totalRecruiters:       recruitersRes.count   ?? 0,
      totalAssessments:      assessmentsRes.count  ?? 0,
      totalSessions:         sessionsRes.count     ?? 0,
      completedSessions:     completedRes.count    ?? 0,
      averageTrustScore:     avgTrust,
      passRate,
      verifiedCandidates:    verifiedRes.count     ?? 0,
      activeJobPostings:     jobsRes.count         ?? 0,
      totalApplications:     applicationsRes.count ?? 0,
      recentSignups:         recentSignupsRes.count ?? 0,
      platformActivityToday: activityTodayRes.count ?? 0,
    };
  },

  // ─── User Management ────────────────────────────────────────────────────────

  getUsers: async (
    role?: "CANDIDATE" | "RECRUITER" | "ADMIN",
    page = 1,
    limit = 20
  ) => {
    let query = supabaseAdmin
      .from("profiles")
      .select("id, email, full_name, role, trust_score, identity_verified, created_at")
      .order("created_at", { ascending: false })
      .range((page - 1) * limit, page * limit - 1);

    if (role) query = query.eq("role", role);

    const { data, error } = await query;
    if (error) throw error;
    return data;
  },

  moderateUser: async (
    userId: string,
    action: "suspend" | "verify" | "promote_recruiter" | "promote_admin" | "reset_trust"
  ) => {
    const updates: Record<string, any> = {
      suspend:           { account_status: "SUSPENDED" },
      verify:            { identity_verified: true },
      promote_recruiter: { role: "RECRUITER" },
      promote_admin:     { role: "ADMIN" },
      reset_trust:       { trust_score: 0, trust_level: "UNVERIFIED" },
    };

    const update = updates[action];
    if (!update) throw new Error(`Unknown moderation action: ${action}`);

    const { data, error } = await supabaseAdmin
      .from("profiles")
      .update(update)
      .eq("id", userId)
      .select()
      .single();

    if (error) throw error;
    return data;
  },

  // ─── Assessment Management ───────────────────────────────────────────────────

  getAllAssessments: async () => {
    const { data, error } = await supabaseAdmin
      .from("assessments")
      .select("*, questions(id)")
      .order("created_at", { ascending: false });

    if (error) throw error;
    return data?.map((a) => ({ ...a, questionCount: a.questions?.length ?? 0 }));
  },

  getRecentSessions: async (limit = 50) => {
    const { data, error } = await supabaseAdmin
      .from("assessment_sessions")
      .select(`
        id, status, score, integrity_score, started_at, completed_at,
        profiles!candidate_id (full_name, email),
        assessments!assessment_id (title)
      `)
      .order("started_at", { ascending: false })
      .limit(limit);

    if (error) throw error;
    return data;
  },

  // ─── Integrity & Security ────────────────────────────────────────────────────

  getIntegrityLogs: async (sessionId?: string, limit = 100) => {
    let query = supabaseAdmin
      .from("integrity_logs")
      .select("*, assessment_sessions!session_id(candidate_id, assessment_id)")
      .order("logged_at", { ascending: false })
      .limit(limit);

    if (sessionId) query = query.eq("session_id", sessionId);

    const { data, error } = await query;
    if (error) throw error;
    return data;
  },

  updateCaseStatus: async (
    caseId: string,
    status: "open" | "under_review" | "resolved" | "dismissed"
  ) => {
    // Integrity cases are stored as specific event logs — update confidence as case status
    const statusToConfidence: Record<string, number> = {
      open:         1.0,
      under_review: 0.8,
      resolved:     0.0,
      dismissed:    0.0,
    };

    const { data, error } = await supabaseAdmin
      .from("integrity_logs")
      .update({ confidence: statusToConfidence[status] })
      .eq("id", caseId)
      .select()
      .single();

    if (error) throw error;
    return data;
  },

  // ─── Analytics ───────────────────────────────────────────────────────────────

  getTrustScoreDistribution: async () => {
    const { data, error } = await supabaseAdmin
      .from("profiles")
      .select("trust_score")
      .eq("role", "CANDIDATE");

    if (error) throw error;

    const buckets = { "0-25": 0, "26-50": 0, "51-75": 0, "76-100": 0 };
    for (const { trust_score } of data ?? []) {
      const score = trust_score ?? 0;
      if (score <= 25)       buckets["0-25"]++;
      else if (score <= 50)  buckets["26-50"]++;
      else if (score <= 75)  buckets["51-75"]++;
      else                   buckets["76-100"]++;
    }
    return buckets;
  },

  getSignupTrend: async (days = 30) => {
    const from = new Date(Date.now() - days * 24 * 60 * 60 * 1000).toISOString();

    const { data, error } = await supabaseAdmin
      .from("profiles")
      .select("created_at")
      .gte("created_at", from)
      .order("created_at", { ascending: true });

    if (error) throw error;

    // Group by date
    const trend: Record<string, number> = {};
    for (const { created_at } of data ?? []) {
      const date = created_at.split("T")[0];
      trend[date] = (trend[date] ?? 0) + 1;
    }
    return trend;
  },
};