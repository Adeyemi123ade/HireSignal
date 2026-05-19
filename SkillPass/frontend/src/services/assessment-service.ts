import { supabase } from "@/lib/supabase";

export const assessmentService = {
  // ─── Assessment Template Management ───────────────────────────────────────

  createAssessment: async (data: any) => {
    const {
      data: { user },
    } = await supabase.auth.getUser();
    const { data: assessment, error } = await supabase
      .from("assessments")
      .insert({
        ...data,
        created_by: user?.id,
        slug:
          data.title.toLowerCase().replace(/ /g, "-") +
          "-" +
          Math.random().toString(36).substring(2, 7),
      })
      .select()
      .single();

    if (error) throw error;
    return assessment;
  },

  getMyAssessments: async () => {
    const { data, error } = await supabase
      .from("assessments")
      .select("*")
      .order("created_at", { ascending: false });

    if (error) throw error;
    return data;
  },

  getAssessmentDetail: async (id: string) => {
    const { data, error } = await supabase
      .from("assessments")
      .select("*, questions(*)")
      .eq("id", id)
      .single();

    if (error) throw error;
    return data;
  },

  // ─── Assessment Session ────────────────────────────────────────────────────

  startSession: async (assessmentId: string) => {
    const {
      data: { user },
    } = await supabase.auth.getUser();

    // Prevent duplicate sessions — return existing IN_PROGRESS session if any
    const { data: existing } = await supabase
      .from("assessment_sessions")
      .select("*")
      .eq("assessment_id", assessmentId)
      .eq("candidate_id", user?.id)
      .eq("status", "IN_PROGRESS")
      .maybeSingle();

    if (existing) return existing;

    const { data: session, error } = await supabase
      .from("assessment_sessions")
      .insert({
        assessment_id: assessmentId,
        candidate_id: user?.id,
        status: "IN_PROGRESS",
        started_at: new Date().toISOString(),
      })
      .select()
      .single();

    if (error) throw error;
    return session;
  },

  // ─── Get a single question by step index ──────────────────────────────────
  // FIX: This method was missing entirely — caused a runtime crash on the
  // assessment engine page (assessments/[id]/page.tsx line 34).

  getQuestion: async (sessionId: string, step: number) => {
    // 1. Fetch the session to get the linked assessment
    const { data: session, error: sessionError } = await supabase
      .from("assessment_sessions")
      .select("assessment_id")
      .eq("id", sessionId)
      .single();

    if (sessionError || !session) throw new Error("Session not found");

    // 2. Fetch all questions for this assessment, ordered by display_order
    const { data: questions, error: questionsError } = await supabase
      .from("questions")
      .select("*")
      .eq("assessment_id", session.assessment_id)
      .order("display_order", { ascending: true });

    if (questionsError) throw questionsError;

    const totalQuestions = questions?.length ?? 0;
    const question = questions?.[step] ?? null;

    // 3. Fetch any previously saved response for this question in this session
    let savedResponse = null;
    if (question) {
      const { data: response } = await supabase
        .from("responses")
        .select("*")
        .eq("session_id", sessionId)
        .eq("question_id", question.id)
        .maybeSingle();

      savedResponse = response;
    }

    return {
      question,
      totalQuestions,
      currentStep: step,
      savedResponse,
    };
  },

  // ─── Save a candidate's response to a question ────────────────────────────
  // FIX: Signature was (sessionId, data) in the page but (sessionId, questionId, data)
  // in the service. Unified to (sessionId, data) where data includes questionId.

  saveResponse: async (
    sessionId: string,
    data: {
      questionId: string;
      selectedOptionId?: string | null;
      textResponse?: string | null;
    }
  ) => {
    const { questionId, selectedOptionId, textResponse } = data;

    // Upsert so re-answering a question overwrites the previous response
    const { error } = await supabase.from("responses").upsert(
      {
        session_id: sessionId,
        question_id: questionId,
        selected_option_id: selectedOptionId ?? null,
        text_response: textResponse ?? null,
        answered_at: new Date().toISOString(),
      },
      { onConflict: "session_id,question_id" }
    );

    if (error) throw error;
  },

  // ─── Submit session (calls secure Server Action for scoring) ──────────────

  submitSession: async (sessionId: string) => {
    const { submitAssessmentAction } = await import(
      "@/app/actions/assessment"
    );
    return await submitAssessmentAction(sessionId);
  },

  // ─── Integrity monitoring ─────────────────────────────────────────────────

  logIntegrityEvent: async (
    sessionId: string,
    eventType: string,
    confidence: number = 1.0
  ) => {
    const { error } = await supabase.from("integrity_logs").insert({
      session_id: sessionId,
      event_type: eventType,
      confidence,
    });

    if (error) console.error("Integrity log failed:", error);
  },
};