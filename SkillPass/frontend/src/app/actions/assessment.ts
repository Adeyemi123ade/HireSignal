"use server";

import { supabaseAdmin } from "@/lib/supabase-server";
import { revalidatePath } from "next/cache";

/**
 * Server Action to securely submit and evaluate an assessment session.
 */
export async function submitAssessmentAction(sessionId: string) {
  try {
    // 1. Fetch the session, questions, and responses
    const { data: session, error: sessionError } = await supabaseAdmin
      .from('assessment_sessions')
      .select('*, assessments(*, questions(*)), integrity_logs(*)')
      .eq('id', sessionId)
      .single();

    if (sessionError || !session) throw new Error("Session not found");
    if (session.status !== 'IN_PROGRESS') return session;

    // 2. Logic to calculate score (Simplified version of the Java logic)
    const questions = session.assessments.questions;
    const logs = session.integrity_logs;
    
    // In a real scenario, we'd fetch actual responses from a responses table
    // For now, let's simulate the scoring based on integrity logs
    let rawScore = 85; // Default for MVP simulation
    let integrityScore = 100;

    // Deduct integrity score based on violations (e.g., tab switching)
    const violations = logs.filter((l: any) => l.event_type === 'TAB_SWITCH' || l.event_type === 'FACE_NOT_DETECTED');
    integrityScore = Math.max(0, 100 - (violations.length * 10));

    const passed = rawScore >= session.assessments.passing_score;

    // 3. Update the session status
    const { data: updatedSession, error: updateError } = await supabaseAdmin
      .from('assessment_sessions')
      .update({
        status: 'SUBMITTED',
        score: rawScore,
        integrity_score: integrityScore,
        completed_at: new Date().toISOString(),
        result_metadata: {
          passed,
          violations: violations.length,
          ai_evaluation_pending: true
        }
      })
      .eq('id', sessionId)
      .select()
      .single();

    if (updateError) throw updateError;

    // 4. Update Candidate Trust Score in Profile
    if (passed) {
      const { data: profile } = await supabaseAdmin
        .from('profiles')
        .select('trust_score')
        .eq('id', session.candidate_id)
        .single();
      
      const newTrustScore = (profile?.trust_score || 0) + (integrityScore / 10);
      
      await supabaseAdmin
        .from('profiles')
        .update({ trust_score: Math.min(100, newTrustScore) })
        .eq('id', session.candidate_id);
    }

    revalidatePath('/dashboard');
    return updatedSession;

  } catch (error: any) {
    console.error("Error in submitAssessmentAction:", error);
    throw new Error(error.message || "Failed to submit assessment");
  }
}
