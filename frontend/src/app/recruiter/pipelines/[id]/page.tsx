"use client";

import * as React from "react";
import Link from "next/link";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { 
  Zap, 
  Users, 
  MoreVertical, 
  ChevronRight, 
  MessageSquare, 
  Search, 
  Plus,
  ShieldCheck,
  Brain,
  Sparkles,
  ArrowRight,
  UserCheck,
  Briefcase,
  History,
  Filter
} from "lucide-react";
import { motion } from "framer-motion";
import { cn } from "@/lib/utils";

const stages = [
  { 
    id: "applied", 
    title: "Applied", 
    count: 12, 
    candidates: [
      { name: "Okichukwu Amadi", exp: "7 years", skills: "React/Go", summary: "Ex-Amazon engineer with strong architecture skills...", match: "98%" },
      { name: "Sarah Jenkins", exp: "4 years", skills: "Node/AWS", summary: "Strong focus on backend security protocols...", match: "94%" }
    ] 
  },
  { 
    id: "reviewed", 
    title: "Reviewed", 
    count: 8, 
    candidates: [
      { name: "Elena Rossi", exp: "10 years", skills: "Python/K8s", summary: "Deep expertise in cloud-native scaling.", match: "96%" }
    ] 
  },
  { 
    id: "shortlisted", 
    title: "Shortlisted", 
    count: 4, 
    candidates: [
      { name: "David Kim", exp: "6 years", skills: "Rust/Wasm", summary: "Pioneer in high-performance web systems.", match: "92%" }
    ] 
  },
  { 
    id: "interview", 
    title: "Interview", 
    count: 5, 
    candidates: [] 
  },
  { 
    id: "offer", 
    title: "Offer", 
    count: 2, 
    candidates: [
      { name: "James O'Connell", exp: "Offer Pending", skills: "Fullstack", summary: "Finalizing contract details.", match: "95%" }
    ] 
  },
  { 
    id: "hired", 
    title: "Hired", 
    count: 14, 
    candidates: [
      { name: "Linda V.", exp: "Onboarding", skills: "June 12", summary: "Assigned to the Core Systems team.", match: "100%" }
    ] 
  }
];

import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { recruiterService } from "@/services/recruiter-service";
import { useParams } from "next/navigation";

export default function HiringPipelinePage() {
  const { id: jobId } = useParams();
  const queryClient = useQueryClient();

  const { data: jobDetailResponse } = useQuery({
    queryKey: ["jobDetail", jobId],
    queryFn: () => recruiterService.getJobDetail(jobId as string),
    enabled: !!jobId,
  });

  const { data: appsResponse, isLoading } = useQuery({
    queryKey: ["jobApplications", jobId],
    queryFn: () => recruiterService.getApplications(jobId as string),
    enabled: !!jobId,
  });

  const updateStatusMutation = useMutation({
    mutationFn: ({ appId, status }: { appId: string, status: string }) => 
      recruiterService.updateApplicationStatus(appId, status),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["jobApplications", jobId] });
    }
  });

  const applications = appsResponse?.data || [];
  const job = jobDetailResponse?.data;

  const groupedCandidates = React.useMemo(() => {
    const groups: Record<string, any[]> = {
      PENDING: [],
      REVIEWED: [],
      SHORTLISTED: [],
      INTERVIEWING: [],
      OFFER_EXTENDED: [],
      HIRED: [],
      REJECTED: []
    };

    applications.forEach((app: any) => {
      if (groups[app.status]) {
        groups[app.status].push(app);
      }
    });

    return [
      { id: "PENDING", title: "Applied", candidates: groups.PENDING },
      { id: "REVIEWED", title: "Reviewed", candidates: groups.REVIEWED },
      { id: "SHORTLISTED", title: "Shortlisted", candidates: groups.SHORTLISTED },
      { id: "INTERVIEWING", title: "Interview", candidates: groups.INTERVIEWING },
      { id: "OFFER_EXTENDED", title: "Offer", candidates: groups.OFFER_EXTENDED },
      { id: "HIRED", title: "Hired", candidates: groups.HIRED },
    ];
  }, [applications]);

  if (isLoading) {
    return (
      <div className="h-screen bg-[#020617] flex items-center justify-center">
        <Zap className="h-12 w-12 text-[#6366f1] animate-pulse" />
      </div>
    );
  }

  return (
    <div className="flex flex-col h-screen bg-[#020617] text-[#dce1fb] font-sans overflow-hidden">
      
      {/* Top Header */}
      <header className="h-20 border-b border-white/5 flex items-center justify-between px-10 bg-[#0c1324] z-50">
        <div className="flex items-center gap-8">
          <Link href="/recruiter/dashboard" className="flex items-center gap-2">
            <div className="h-8 w-8 rounded-lg bg-[#6366f1] flex items-center justify-center text-white">
              <Zap size={20} fill="currentColor" />
            </div>
            <span className="text-lg font-black tracking-tighter text-white">HIRESIGNAL</span>
          </Link>
          <div className="h-8 w-[1px] bg-white/10" />
          <div className="space-y-0.5">
            <h1 className="text-sm font-bold text-white uppercase tracking-widest">{job?.title || "Loading..."}</h1>
            <p className="text-[10px] text-[#94A3B8] font-medium flex items-center gap-2">
              <div className="h-1.5 w-1.5 rounded-full bg-emerald-500" />
              Active Pipeline • {applications.length} Candidates Total
            </p>
          </div>
        </div>
        <div className="flex items-center gap-4">
          <div className="relative">
            <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-white/20" size={16} />
            <input 
              type="text" 
              placeholder="Search in pipeline..." 
              className="bg-white/5 border border-white/5 rounded-xl py-2 pl-9 pr-4 text-sm text-white w-48 focus:outline-none focus:border-[#6366f1] transition-colors"
            />
          </div>
          <Button variant="outline" size="icon" className="border-white/5 bg-white/5 text-white">
            <Filter size={18} />
          </Button>
          <Button className="bg-[#6366f1] hover:bg-[#4f46e5] text-white rounded-xl font-bold px-6 h-10 shadow-lg shadow-indigo-500/20 gap-2">
            <Plus size={18} />
            Add Candidate
          </Button>
        </div>
      </header>

      {/* Main Kanban Content */}
      <main className="flex-1 overflow-x-auto p-10 bg-[#020617] custom-scrollbar">
        <div className="flex gap-6 h-full min-w-max">
          {groupedCandidates.map((stage) => (
            <div key={stage.id} className="w-80 flex flex-col gap-6">
              <div className="flex items-center justify-between px-2">
                <div className="flex items-center gap-2">
                  <h3 className="text-sm font-black text-white uppercase tracking-widest">{stage.title}</h3>
                  <Badge className="bg-white/5 text-[#94A3B8] border-none text-[10px] font-bold px-2">{stage.candidates.length}</Badge>
                </div>
                <Button variant="ghost" size="icon" className="text-[#94A3B8] h-8 w-8">
                  <Plus size={16} />
                </Button>
              </div>

              <div className="flex-1 space-y-4 overflow-y-auto pr-2 custom-scrollbar">
                {stage.candidates.map((app, i) => (
                  <motion.div
                    key={app.id}
                    initial={{ opacity: 0, y: 10 }}
                    animate={{ opacity: 1, y: 0 }}
                    transition={{ delay: i * 0.1 }}
                  >
                    <Card className="bg-[#0F172A] border-white/5 p-5 rounded-2xl hover:border-[#6366f1]/30 transition-all cursor-grab active:cursor-grabbing group">
                      <div className="flex justify-between items-start mb-4">
                        <div className="space-y-1">
                          <h4 className="text-sm font-bold text-white group-hover:text-[#6366f1] transition-colors">{app.candidateName}</h4>
                          <p className="text-[10px] text-[#94A3B8] font-medium">{app.location || "Remote"}</p>
                        </div>
                        <div className="h-6 w-6 rounded-full bg-white/5 flex items-center justify-center text-[#94A3B8] hover:text-white transition-colors cursor-pointer">
                          <MoreVertical size={14} />
                        </div>
                      </div>
                      
                      <div className="flex items-center justify-between pt-4 border-t border-white/5">
                        <div className="flex items-center gap-1.5">
                          <ShieldCheck size={12} className="text-[#6366f1]" />
                          <span className="text-[10px] font-black text-[#6366f1]">{Math.round(app.trustScore * 100)}%</span>
                        </div>
                        <div className="flex -space-x-1.5">
                          <div className="h-5 w-5 rounded-full border-2 border-[#0F172A] bg-[#6366f1]/20 flex items-center justify-center text-[8px] font-bold">
                            {app.candidateName[0]}
                          </div>
                        </div>
                      </div>
                    </Card>
                  </motion.div>
                ))}
                
                {/* Empty State / Drop Zone */}
                <div className="border-2 border-dashed border-white/5 rounded-2xl h-24 flex items-center justify-center group hover:border-[#6366f1]/20 transition-all">
                  <ArrowRight size={20} className="text-white/5 group-hover:text-[#6366f1]/40" />
                </div>
              </div>
            </div>
          ))}
        </div>
      </main>

      {/* AI Assistant Floating Footer */}
      <footer className="h-20 bg-[#0c1324] border-t border-white/5 px-10 flex items-center justify-between relative">
        <div className="flex items-center gap-6">
          <div className="h-10 w-10 rounded-full bg-gradient-to-br from-[#6366f1] to-[#38bdf8] flex items-center justify-center text-white shrink-0 shadow-lg shadow-indigo-500/20">
            <Sparkles size={20} />
          </div>
          <div className="space-y-0.5">
            <p className="text-sm text-white/80 font-medium">
              "I've identified <span className="text-[#6366f1] font-bold">3 candidates</span> in your 'Applied' stage whose Skill Passports exceed 95% of your requirements."
            </p>
            <p className="text-[10px] text-[#94A3B8] uppercase tracking-widest font-bold">AI Recruiter Assistant</p>
          </div>
        </div>
        <div className="flex items-center gap-4">
          <Button variant="ghost" className="text-[#94A3B8] hover:text-white text-xs font-bold uppercase tracking-widest">Ignore</Button>
          <Button className="bg-white/5 hover:bg-white/10 text-white border border-white/10 rounded-xl px-6 font-bold h-10 gap-2">
            Move to Shortlisted
            <ArrowRight size={16} />
          </Button>
        </div>
        
        {/* Progress Indicator */}
        <div className="absolute top-0 left-0 h-[2px] bg-[#6366f1] transition-all" style={{ width: '35%' }} />
      </footer>

      <style jsx global>{`
        .custom-scrollbar::-webkit-scrollbar {
          height: 8px;
          width: 8px;
        }
        .custom-scrollbar::-webkit-scrollbar-track {
          background: rgba(255, 255, 255, 0.02);
        }
        .custom-scrollbar::-webkit-scrollbar-thumb {
          background: rgba(99, 102, 241, 0.2);
          border-radius: 10px;
        }
        .custom-scrollbar::-webkit-scrollbar-thumb:hover {
          background: rgba(99, 102, 241, 0.4);
        }
      `}</style>

    </div>
  );
}
