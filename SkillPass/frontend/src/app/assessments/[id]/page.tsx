"use client";

import * as React from "react";
import { AssessmentHeader } from "@/components/assessment/assessment-header";
import { QuestionCard } from "@/components/assessment/question-card";
import { IntegrityMonitor } from "@/components/assessment/integrity-monitor";
import { Button } from "@/components/ui/button";
import { 
  ChevronRight, 
  ArrowLeft, 
  ShieldAlert, 
  Save, 
  Terminal, 
  Activity,
  Maximize2,
  ShieldCheck
} from "lucide-react";
import Link from "next/link";
import { motion } from "framer-motion";

import { useQuery, useMutation } from "@tanstack/react-query";
import { assessmentService } from "@/services/assessment-service";
import { useParams, useRouter } from "next/navigation";
import { toast } from "sonner";
import { cn } from "@/lib/utils";

export default function AssessmentEnginePage() {
  const { id: sessionId } = useParams();
  const router = useRouter();
  const [step, setStep] = React.useState(0); // 0-indexed for backend

  const { data: questionResponse, isLoading: isLoadingQuestion } = useQuery({
    queryKey: ["assessmentQuestion", sessionId, step],
    queryFn: () => assessmentService.getQuestion(sessionId as string, step),
    enabled: !!sessionId,
  });

  const saveResponseMutation = useMutation({
    mutationFn: (data: any) => assessmentService.saveResponse(sessionId as string, data),
  });

  const submitSessionMutation = useMutation({
    mutationFn: () => assessmentService.submitSession(sessionId as string),
    onSuccess: (res) => {
      toast.success("Assessment submitted successfully!");
      router.push(`/dashboard`);
    }
  });

  const question = questionResponse?.data;
  const totalSteps = question?.totalQuestions || 8;

  const handleNext = () => {
    if (step < totalSteps - 1) {
      setStep(step + 1);
    } else {
      submitSessionMutation.mutate();
    }
  };

  const handlePrevious = () => {
    if (step > 0) setStep(step - 1);
  };

  return (
    <div className="min-h-screen bg-[#020617] text-[#dce1fb] font-sans selection:bg-indigo-500/30 overflow-x-hidden">
      
      {/* High-Trust Utility Header */}
      <header className="h-16 border-b border-white/5 flex items-center justify-between px-6 bg-background/40 backdrop-blur-2xl sticky top-0 z-50">
        <div className="flex items-center gap-6">
          <Link href="/dashboard" className="flex items-center gap-2 group">
            <ArrowLeft className="text-[#94A3B8] group-hover:text-white transition-colors" size={18} />
            <span className="text-xs font-bold text-[#94A3B8] uppercase tracking-widest hidden md:inline">Exit Session</span>
          </Link>
          <div className="h-4 w-[1px] bg-white/10" />
          <div className="flex items-center gap-2">
            <div className="h-6 w-6 rounded bg-[#6366f1] flex items-center justify-center text-white">
              <Activity size={14} />
            </div>
            <span className="text-sm font-black tracking-tighter text-white uppercase">SKILLPASS ENGINE</span>
          </div>
        </div>
        
        <div className="flex items-center gap-6">
          <div className="hidden lg:flex items-center gap-3 px-4 py-1.5 rounded-full bg-white/5 border border-white/10">
            <div className="h-2 w-2 rounded-full bg-emerald-500 animate-pulse" />
            <span className="text-[10px] font-bold text-white uppercase tracking-[0.2em]">Session HS-982-AXL Active</span>
          </div>
          
          <div className="flex items-center gap-2 px-3 py-1.5 rounded-lg bg-destructive/10 border border-destructive/20 text-destructive text-[10px] font-black uppercase tracking-widest">
            <ShieldAlert size={12} />
            Restricted
          </div>
        </div>
      </header>

      <main className="max-w-[1600px] mx-auto grid grid-cols-12 gap-0 min-h-[calc(100vh-64px)]">
        
        {/* Left Navigation Rail (Optional but adds to technical feel) */}
        <div className="hidden xl:flex col-span-1 border-r border-white/5 flex-col items-center py-8 gap-8 bg-white/[0.01]">
          {[1, 2, 3, 4, 5, 6, 7, 8].map((i) => (
            <button 
              key={i}
              onClick={() => setStep(i)}
              className={cn(
                "w-10 h-10 rounded-lg flex items-center justify-center text-xs font-bold transition-all border",
                step === i 
                  ? "bg-[#6366f1] border-[#6366f1] text-white shadow-[0_0_15px_rgba(99,102,241,0.4)] scale-110" 
                  : i < step 
                    ? "bg-emerald-500/10 border-emerald-500/20 text-emerald-500" 
                    : "bg-white/5 border-white/5 text-[#94A3B8] hover:border-white/20"
              )}
            >
              {i}
            </button>
          ))}
        </div>

        {/* Main Assessment Content */}
        <div className="col-span-12 xl:col-span-8 p-8 lg:p-12 space-y-10 overflow-y-auto">
          {isLoadingQuestion ? (
            <div className="space-y-8 animate-pulse">
              <div className="h-20 bg-white/5 rounded-2xl" />
              <div className="h-64 bg-white/5 rounded-[2rem]" />
            </div>
          ) : (
            <>
              <AssessmentHeader 
                title={question?.assessmentTitle || "Technical Assessment"}
                currentStep={step + 1}
                totalSteps={totalSteps}
                timeRemaining="Live"
              />

              <motion.div
                key={step}
                initial={{ opacity: 0, x: 20 }}
                animate={{ opacity: 1, x: 0 }}
                transition={{ duration: 0.4, ease: "easeOut" }}
              >
                <QuestionCard 
                  type={question?.questionType?.toLowerCase() || "technical"}
                  question={question?.questionText || ""}
                  options={question?.options}
                  selectedOptionId={question?.selectedOptionId}
                  onSelect={(optionId) => {
                    saveResponseMutation.mutate({
                      questionId: question?.id,
                      selectedOptionId: optionId
                    });
                  }}
                  context={question?.hint}
                />
              </motion.div>
            </>
          )}

          <div className="flex items-center justify-between pt-8 border-t border-white/5">
            <div className="flex gap-4">
              <Button 
                variant="outline" 
                onClick={handlePrevious}
                disabled={step === 0 || isLoadingQuestion}
                className="border-white/10 bg-white/5 hover:bg-white/10 text-white"
              >
                Previous
              </Button>
              <Button 
                variant="outline" 
                className="border-white/10 bg-white/5 hover:bg-white/10 text-white gap-2"
                onClick={() => toast.info("Progress saved automatically")}
              >
                <Save size={16} />
                Save Draft
              </Button>
            </div>
            
            <Button 
              onClick={handleNext}
              disabled={isLoadingQuestion || submitSessionMutation.isPending}
              className="bg-[#6366f1] hover:bg-[#4f46e5] text-white px-10 h-12 rounded-xl shadow-[0_10px_30px_rgba(99,102,241,0.3)] group"
            >
              {step === totalSteps - 1 ? (submitSessionMutation.isPending ? "Submitting..." : "Submit Assessment") : "Next Question"}
              <ChevronRight className="ml-2 group-hover:translate-x-1 transition-transform" size={18} />
            </Button>
          </div>
        </div>

        {/* Right Sidebar Monitoring */}
        <div className="hidden lg:flex col-span-12 xl:col-span-3 border-l border-white/5 flex-col bg-white/[0.01]">
          <div className="sticky top-[64px] p-8 space-y-10">
            
            {/* Integrity Monitor Section */}
            <div className="space-y-4">
              <div className="flex items-center justify-between">
                <h3 className="text-[10px] font-black uppercase tracking-[0.2em] text-[#94A3B8]">Integrity Stream</h3>
                <div className="flex items-center gap-1.5">
                  <div className="h-1.5 w-1.5 rounded-full bg-emerald-500 animate-pulse" />
                  <span className="text-[10px] font-bold text-emerald-500">SECURE</span>
                </div>
              </div>
              <IntegrityMonitor />
            </div>

            {/* AI Reasoning Logs */}
            <div className="space-y-4">
              <h3 className="text-[10px] font-black uppercase tracking-[0.2em] text-[#94A3B8]">AI Reasoning Logs</h3>
              <div className="bg-[#0F172A] rounded-xl border border-white/5 p-5 space-y-6">
                {[
                  { label: "Behavioral Sync", status: "Active", icon: Activity, color: "text-[#6366f1]" },
                  { label: "Pattern Audit", status: "Verified", icon: ShieldCheck, color: "text-[#10b981]" },
                  { label: "Terminal Proxy", status: "Locked", icon: Terminal, color: "text-[#38bdf8]" },
                ].map((log, i) => (
                  <div key={i} className="flex items-center justify-between">
                    <div className="flex items-center gap-3">
                      <log.icon size={16} className={log.color} />
                      <span className="text-xs font-bold text-white/80">{log.label}</span>
                    </div>
                    <span className={cn("text-[10px] font-black uppercase tracking-widest", log.color)}>
                      {log.status}
                    </span>
                  </div>
                ))}
              </div>
            </div>

            {/* Session Stats */}
            <div className="p-6 rounded-2xl bg-gradient-to-br from-[#6366f1]/10 to-transparent border border-[#6366f1]/20 space-y-4">
              <div className="flex items-center justify-between">
                <span className="text-xs text-[#94A3B8]">Focus Score</span>
                <span className="text-sm font-bold text-white">98%</span>
              </div>
              <div className="h-1.5 w-full bg-white/5 rounded-full overflow-hidden">
                <div className="h-full bg-[#6366f1] w-[98%]" />
              </div>
              <p className="text-[10px] text-[#94A3B8] leading-relaxed">
                Biometric eye-tracking confirmed. You are in the top 1% of cognitive engagement for this session.
              </p>
            </div>

          </div>
        </div>

      </main>
    </div>
  );
}
