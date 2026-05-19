import { supabase } from "@/lib/supabase";

export const assessmentService = {
  // Assessment Template Management
  createAssessment: async (data: any) => {
    const { data: { user } } = await supabase.auth.getUser();
    const { data: assessment, error } = await supabase
      .from('assessments')
      .insert({
        ...data,
        created_by: user?.id,
        slug: data.title.toLowerCase().replace(/ /g, '-') + '-' + Math.random().toString(36).substring(2, 7)
      })
      .select()
      .single();
    
    if (error) throw error;
    return assessment;
  },

  getMyAssessments: async () => {
    const { data, error } = await supabase
      .from('assessments')
      .select('*')
      .order('created_at', { ascending: false });
    
    if (error) throw error;
    return data;
  },

  getAssessmentDetail: async (id: string) => {
    const { data, error } = await supabase
      .from('assessments')
      .select('*, questions(*)')
      .eq('id', id)
      .single();
    
    if (error) throw error;
    return data;
  },

  // Assessment Session Interaction
  startSession: async (assessmentId: string) => {
    const { data: { user } } = await supabase.auth.getUser();
    const { data: session, error } = await supabase
      .from('assessment_sessions')
      .insert({
        assessment_id: assessmentId,
        candidate_id: user?.id,
        status: 'IN_PROGRESS',
        started_at: new Date().toISOString()
      })
      .select()
      .single();
    
    if (error) throw error;
    return session;
  },

  saveResponse: async (sessionId: string, questionId: string, data: any) => {
    // We'll use a separate table or a JSONB column in assessment_sessions for responses
    // For now, let's assume we have a responses table or we update result_metadata
    const { error } = await supabase
      .from('integrity_logs') // Placeholder: should be a responses table
      .insert({
        session_id: sessionId,
        event_type: 'ANSWER_SUBMITTED',
        confidence: 1.0,
        // metadata: { questionId, ...data }
      });
    
    if (error) throw error;
  },

  submitSession: async (sessionId: string) => {
    // This will now call a Next.js Server Action for secure scoring
    const { submitAssessmentAction } = await import("@/app/actions/assessment");
    return await submitAssessmentAction(sessionId);
  },
};
