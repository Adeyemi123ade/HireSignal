"use client";

import * as React from "react";
import Link from "next/link";
import { Button } from "@/components/ui/button";
import { 
  Card, 
  CardContent, 
  CardHeader, 
  CardTitle,
  CardDescription 
} from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { 
  TrendingUp, 
  Users, 
  Zap, 
  Search, 
  Bell, 
  ChevronRight,
  Filter,
  Activity,
  BarChart3,
  Calendar,
  Briefcase,
  UserCheck,
  MoreVertical,
  ShieldCheck,
  ArrowUpRight,
  Sparkles,
  Brain
} from "lucide-react";
import { motion } from "framer-motion";
import { cn } from "@/lib/utils";

import { useQuery } from "@tanstack/react-query";
import { recruiterService } from "@/services/recruiter-service";
import { useAuth } from "@/hooks/use-auth";

const recruiterNavItems = [
  { icon: BarChart3, label: "Intelligence", href: "/recruiter/dashboard" },
  { icon: Users, label: "Talent Explorer", href: "/recruiter/explorer" },
  { icon: Briefcase, label: "Pipelines", href: "/recruiter/pipelines" },
  { icon: Calendar, label: "Interviews", href: "/recruiter/interviews" },
  { icon: ShieldCheck, label: "Verifications", href: "/recruiter/verifications" },
];

export default function RecruiterDashboardPage() {
  const { user } = useAuth();
  
  const { data: jobsResponse, isLoading: isLoadingJobs } = useQuery({
    queryKey: ["recruiterJobs"],
    queryFn: recruiterService.getMyJobs,
  });

  const myJobs = jobsResponse?.data || [];
  const activePipelines = myJobs.filter((job: any) => job.status === "ACTIVE" || job.status === "OPEN").length;

  if (isLoadingJobs) {
    return (
      <div className="h-screen bg-[#020617] flex items-center justify-center">
        <Zap className="h-12 w-12 text-[#6366f1] animate-pulse" />
      </div>
    );
  }

  return (
    <div className="flex h-screen bg-[#020617] text-[#dce1fb] font-sans overflow-hidden">
      
      {/* Recruiter Sidebar */}
      <aside className="w-72 border-r border-white/5 flex flex-col bg-[#0c1324] z-40">
        <div className="h-20 flex items-center px-8 border-b border-white/5">
          <div className="flex items-center gap-3">
            <div className="h-8 w-8 rounded-lg bg-[#6366f1] flex items-center justify-center text-white">
              <Zap size={20} fill="currentColor" />
            </div>
            <span className="text-lg font-black tracking-tighter text-white">HIRESIGNAL</span>
          </div>
        </div>

        <nav className="flex-1 px-4 py-8 space-y-2">
          {recruiterNavItems.map((item) => (
            <Link 
              key={item.href} 
              href={item.href}
              className={cn(
                "flex items-center gap-3 px-4 py-3 rounded-xl transition-all group",
                item.href === "/recruiter/dashboard" 
                  ? "bg-[#6366f1] text-white shadow-lg shadow-indigo-500/20" 
                  : "text-[#94A3B8] hover:bg-white/5 hover:text-white"
              )}
            >
              <item.icon size={20} />
              <span className="text-sm font-bold">{item.label}</span>
            </Link>
          ))}
        </nav>

        <div className="p-6 border-t border-white/5">
          <div className="flex items-center gap-3 p-3 rounded-2xl bg-white/5 border border-white/5">
            <div className="h-10 w-10 rounded-full overflow-hidden border-2 border-[#6366f1]/30">
              <div className="h-full w-full bg-indigo-500 flex items-center justify-center text-white font-bold">
                {user?.name?.[0] || "A"}
              </div>
            </div>
            <div className="flex-1 min-w-0">
              <p className="text-sm font-bold text-white truncate">{user?.name || "Adewale Adeyemi"}</p>
              <p className="text-[10px] font-bold text-[#6366f1] uppercase tracking-widest">Lead Recruiter</p>
            </div>
          </div>
        </div>
      </aside>

      {/* Main Content Area */}
      <main className="flex-1 overflow-y-auto px-10 py-8">
        <div className="max-w-7xl mx-auto space-y-12">
          
          {/* Header & Controls */}
          <header className="flex items-center justify-between">
            <div className="space-y-1">
              <h1 className="text-4xl font-black text-white tracking-tight">Intelligence Feed</h1>
              <p className="text-sm text-[#94A3B8] flex items-center gap-2 font-medium">
                <div className="h-2 w-2 rounded-full bg-emerald-500 animate-pulse" />
                Operational Status: All signals normal across {activePipelines} pipelines.
              </p>
            </div>
            <div className="flex items-center gap-4">
              <div className="relative">
                <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-white/20" size={16} />
                <input 
                  type="text" 
                  placeholder="Universal search..." 
                  className="bg-white/5 border border-white/5 rounded-xl py-2 pl-9 pr-4 text-sm text-white w-64 focus:outline-none focus:border-[#6366f1] transition-all"
                />
              </div>
              <Button size="icon" variant="outline" className="border-white/5 bg-white/5 text-white h-10 w-10">
                <Bell size={18} />
              </Button>
            </div>
          </header>

          {/* Velocity & Quality Stats */}
          <div className="grid grid-cols-1 md:grid-cols-4 gap-6">
            {[
              { label: "Hiring Velocity", val: "98.4%", sub: "+1.2% Efficiency", icon: TrendingUp, color: "text-[#6366f1]" },
              { label: "Talent Density", val: "High", sub: "Top 5% Market", icon: BarChart3, color: "text-[#38bdf8]" },
              { label: "Verified Users", val: "1,204", sub: "Platinum Credentials", icon: UserCheck, color: "text-[#10b981]" },
              { label: "Active Pipelines", val: activePipelines.toString(), sub: "Managed Contexts", icon: Briefcase, color: "text-amber-500" },
            ].map((s, i) => (
              <Card key={i} className="bg-[#0F172A] border-white/5 p-6 rounded-[2rem] space-y-3 group hover:border-white/10 transition-all">
                <div className={cn("h-8 w-8 rounded-lg bg-white/5 flex items-center justify-center", s.color)}>
                  <s.icon size={18} />
                </div>
                <div>
                  <h4 className="text-[10px] font-black text-[#94A3B8] uppercase tracking-widest">{s.label}</h4>
                  <div className="text-3xl font-black text-white">{s.val}</div>
                </div>
                <p className="text-[10px] font-bold text-[#94A3B8] uppercase tracking-tighter">{s.sub}</p>
              </Card>
            ))}
          </div>

          {/* Main Grid: Insights & Pipelines */}
          <div className="grid grid-cols-1 lg:grid-cols-12 gap-10">
            
            {/* AI Intelligence Panel */}
            <div className="lg:col-span-4 space-y-10">
              <Card className="bg-gradient-to-br from-[#6366f1] to-[#4f46e5] border-none p-10 rounded-[3rem] text-white relative overflow-hidden h-full shadow-2xl shadow-indigo-500/20">
                <div className="absolute top-0 right-0 p-10 opacity-20">
                  <Sparkles size={80} />
                </div>
                <div className="relative space-y-8">
                  <div className="flex items-center gap-3">
                    <div className="h-10 w-10 rounded-xl bg-white/20 backdrop-blur-md flex items-center justify-center">
                      <Brain size={24} />
                    </div>
                    <h3 className="text-xl font-black uppercase tracking-tight">Signal AI</h3>
                  </div>
                  <div className="p-6 rounded-2xl bg-white/10 border border-white/20 backdrop-blur-xl">
                    <p className="text-sm text-indigo-50 leading-relaxed font-medium">
                      "I've identified **3 high-match candidates** for your Senior Full-Stack role who have completed verified assessments in the last 48 hours."
                    </p>
                  </div>
                  <div className="space-y-4">
                     <div className="flex items-center justify-between">
                       <span className="text-[10px] font-bold text-indigo-200 uppercase tracking-widest">Hiring Velocity</span>
                       <span className="text-xs font-black">+14% vs Market</span>
                     </div>
                     <div className="h-1.5 w-full bg-white/10 rounded-full overflow-hidden">
                       <motion.div initial={{ width: 0 }} animate={{ width: '78%' }} className="h-full bg-white" />
                     </div>
                  </div>
                  <Button className="w-full h-14 bg-white text-[#6366f1] hover:bg-white/90 rounded-[1.5rem] font-bold shadow-xl shadow-indigo-500/20 group">
                    Review Top Matches
                    <ChevronRight size={18} className="ml-2 group-hover:translate-x-1 transition-transform" />
                  </Button>
                </div>
              </Card>
            </div>

            {/* Pipelines Grid */}
            <div className="lg:col-span-8 space-y-8">
              <div className="flex items-center justify-between">
                <h3 className="text-2xl font-black text-white tracking-tight">Active Pipelines</h3>
                <div className="flex gap-2">
                   <Button variant="ghost" size="sm" className="text-[#94A3B8] hover:text-white font-bold uppercase tracking-widest text-[10px]">Refresh</Button>
                </div>
              </div>
              
              <div className="grid gap-6 sm:grid-cols-2">
                {myJobs.map((job: any) => (
                  <Link key={job.id} href={`/recruiter/pipelines/${job.id}`}>
                    <Card className="bg-[#0F172A] border-white/5 p-8 rounded-[2.5rem] group hover:border-[#6366f1]/30 transition-all cursor-pointer relative overflow-hidden">
                      <div className="absolute top-0 right-0 p-8 opacity-0 group-hover:opacity-100 transition-opacity">
                        <ChevronRight size={24} className="text-[#6366f1]" />
                      </div>
                      <div className="space-y-6">
                        <div className="space-y-1">
                          <h4 className="text-xl font-bold text-white group-hover:text-[#6366f1] transition-colors">{job.title}</h4>
                          <p className="text-xs text-[#94A3B8] font-medium flex items-center gap-2">
                            <div className="h-1.5 w-1.5 rounded-full bg-emerald-500" />
                            {job.location} • {job.postedAt || "Just posted"}
                          </p>
                        </div>
                        <div className="flex items-center gap-8">
                          <div className="space-y-0.5">
                            <div className="text-2xl font-black text-white">{job.applicants || 0}</div>
                            <div className="text-[10px] font-bold text-[#94A3B8] uppercase tracking-widest">Candidates</div>
                          </div>
                          <div className="h-8 w-[1px] bg-white/5" />
                          <div className="space-y-0.5">
                            <div className="text-2xl font-black text-[#6366f1]">92%</div>
                            <div className="text-[10px] font-bold text-[#94A3B8] uppercase tracking-widest">Avg. Match</div>
                          </div>
                        </div>
                        <div className="flex -space-x-3 pt-2">
                          {[1, 2, 3].map(i => (
                            <div key={i} className="h-8 w-8 rounded-full border-2 border-[#0F172A] bg-white/10" />
                          ))}
                        </div>
                      </div>
                    </Card>
                  </Link>
                ))}
              </div>
            </div>
          </div>
        </div>
      </main>

    </div>
  );
}
