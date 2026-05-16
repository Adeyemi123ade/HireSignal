"use client";

import * as React from "react";
import Link from "next/link";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { 
  Search, 
  Filter, 
  Zap, 
  MapPin, 
  ShieldCheck, 
  Code2, 
  MoreVertical, 
  ChevronRight,
  TrendingUp,
  Brain,
  Sparkles,
  Users,
  Briefcase,
  Star,
  CheckCircle2
} from "lucide-react";
import { motion } from "framer-motion";
import { cn } from "@/lib/utils";

const candidates = [
  {
    name: "Okichukwu Amadi",
    role: "Senior Backend Engineer",
    location: "Lagos, Nigeria",
    competency: "Architecture",
    systems: ["Rust", "Go", "Kubernetes"],
    status: "Open to Offers",
    match: 98,
    avatar: "OA",
    color: "bg-indigo-500"
  },
  {
    name: "Fatima Hassan",
    role: "Lead ML Engineer",
    location: "Dubai, UAE",
    competency: "Neural Nets",
    systems: ["PyTorch", "C++", "Python"],
    status: "Interviewing",
    match: 96,
    avatar: "FH",
    color: "bg-amber-500"
  },
  {
    name: "Chidi Okechukwu",
    role: "Staff Cloud Architect",
    location: "Abuja, Nigeria",
    competency: "Distributed Systems",
    systems: ["AWS", "Terraform", "Serverless"],
    status: "Open to Offers",
    match: 94,
    avatar: "CO",
    color: "bg-[#38bdf8]"
  },
  {
    name: "Aminat Yusuf",
    role: "Senior Frontend Engineer",
    location: "Lagos, Nigeria",
    competency: "UX Optimization",
    systems: ["Next.js", "TypeScript", "Wasm"],
    status: "Shortlisted",
    match: 92,
    avatar: "AY",
    color: "bg-emerald-500"
  }
];

import { useQuery } from "@tanstack/react-query";
import { recruiterService } from "@/services/recruiter-service";

export default function TalentExplorerPage() {
  const [searchQuery, setSearchQuery] = React.useState("");
  const [filters, setFilters] = React.useState({
    page: 0,
    size: 10,
    sortBy: "trustScore",
  });

  const { data: searchResponse, isLoading } = useQuery({
    queryKey: ["talentSearch", searchQuery, filters],
    queryFn: () => recruiterService.searchTalent({ ...filters, query: searchQuery }),
    enabled: true,
  });

  const candidates = searchResponse?.data?.content || [];
  const totalElements = searchResponse?.data?.totalElements || 0;

  return (
    <div className="flex h-screen bg-[#020617] text-[#dce1fb] font-sans overflow-hidden">
      
      {/* Recruiter Sidebar (Simplified for Explorer) */}
      <aside className="w-20 lg:w-72 border-r border-white/5 flex flex-col bg-[#0c1324] z-40 transition-all">
        <div className="h-20 flex items-center px-6 lg:px-8 border-b border-white/5">
          <div className="flex items-center gap-3">
            <div className="h-8 w-8 rounded-lg bg-[#6366f1] flex items-center justify-center text-white">
              <Zap size={20} fill="currentColor" />
            </div>
            <span className="text-lg font-black tracking-tighter text-white hidden lg:inline">HIRESIGNAL</span>
          </div>
        </div>

        <nav className="flex-1 px-3 lg:px-4 py-8 space-y-2">
          {[
            { icon: TrendingUp, label: "Intelligence", href: "/recruiter/dashboard" },
            { icon: Users, label: "Talent Explorer", href: "/recruiter/explorer", active: true },
            { icon: Briefcase, label: "Pipelines", href: "/recruiter/pipelines" },
            { icon: ShieldCheck, label: "Verifications", href: "/recruiter/verifications" },
          ].map((item) => (
            <Link 
              key={item.label} 
              href={item.href}
              className={cn(
                "flex items-center justify-center lg:justify-start gap-3 px-3 py-3 rounded-xl transition-all group",
                item.active 
                  ? "bg-[#6366f1] text-white shadow-lg shadow-indigo-500/20" 
                  : "text-[#94A3B8] hover:bg-white/5 hover:text-white"
              )}
            >
              <item.icon size={20} />
              <span className="text-sm font-bold hidden lg:inline">{item.label}</span>
            </Link>
          ))}
        </nav>
      </aside>

      {/* Main Explorer Content */}
      <main className="flex-1 overflow-y-auto">
        <div className="h-20 border-b border-white/5 flex items-center justify-between px-10 sticky top-0 bg-background/80 backdrop-blur-xl z-30">
          <div className="flex items-center gap-8 flex-1">
            <h1 className="text-xl font-bold text-white whitespace-nowrap">Talent Explorer</h1>
            <div className="relative w-full max-w-xl">
              <Search className="absolute left-4 top-1/2 -translate-y-1/2 text-white/20" size={18} />
              <input 
                type="text" 
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                placeholder="Search by skill, role, or verified competency..." 
                className="w-full bg-white/5 border border-white/5 rounded-2xl py-2.5 pl-12 pr-4 text-sm text-white focus:outline-none focus:border-[#6366f1] transition-all shadow-inner"
              />
            </div>
          </div>
          <div className="flex items-center gap-4 ml-8">
            <Button variant="outline" className="border-white/10 bg-white/5 text-white gap-2 rounded-xl">
              <Filter size={16} />
              Advanced Filters
            </Button>
            <div className="h-10 w-10 rounded-full bg-indigo-500 flex items-center justify-center text-white font-bold">
              ?
            </div>
          </div>
        </div>

        <div className="px-10 py-8 max-w-7xl mx-auto space-y-8">
          
          {/* Status Alert */}
          <motion.div 
            initial={{ opacity: 0, y: -10 }}
            animate={{ opacity: 1, y: 0 }}
            className="p-4 rounded-2xl bg-indigo-500/10 border border-indigo-500/20 flex items-center justify-between"
          >
            <div className="flex items-center gap-3">
              <div className="h-8 w-8 rounded-full bg-indigo-500/20 flex items-center justify-center text-indigo-400">
                <Sparkles size={16} />
              </div>
              <p className="text-sm text-indigo-100">
                Found <span className="font-bold">{totalElements} verified profiles</span> matching your search criteria.
              </p>
            </div>
            <Button variant="ghost" size="sm" className="text-indigo-400 hover:text-indigo-300 hover:bg-indigo-500/10">Save Search</Button>
          </motion.div>

          {/* Results Grid */}
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            {isLoading ? (
              [1, 2, 3, 4].map((i) => (
                <div key={i} className="h-64 bg-white/5 animate-pulse rounded-[2rem]" />
              ))
            ) : (
              candidates.map((candidate: any, i: number) => (
                <motion.div
                  key={candidate.candidateId}
                  initial={{ opacity: 0, scale: 0.95 }}
                  animate={{ opacity: 1, scale: 1 }}
                  transition={{ delay: i * 0.1 }}
                >
                  <Card className="bg-[#0F172A] border-white/5 p-8 rounded-[2rem] hover:border-[#6366f1]/30 transition-all cursor-pointer group relative overflow-hidden">
                    <div className="absolute top-0 right-0 p-8 opacity-0 group-hover:opacity-5 transition-opacity">
                      <ShieldCheck size={120} />
                    </div>
                    
                    <div className="flex justify-between items-start mb-8 relative z-10">
                      <div className="flex items-center gap-4">
                        <div className="h-16 w-16 rounded-2xl flex items-center justify-center text-white font-black text-xl shadow-lg bg-indigo-500">
                          {candidate.fullName?.[0] || "?"}
                        </div>
                        <div>
                          <h3 className="text-xl font-bold text-white group-hover:text-[#6366f1] transition-colors">{candidate.fullName}</h3>
                          <p className="text-sm text-[#94A3B8] flex items-center gap-1.5 mt-0.5">
                            <MapPin size={14} className="text-[#6366f1]" />
                            {candidate.country}
                          </p>
                        </div>
                      </div>
                      <div className="text-right">
                        <div className="text-2xl font-black text-[#6366f1]">{Math.round(candidate.trustScore * 100)}</div>
                        <div className="text-[10px] font-bold text-[#94A3B8] uppercase tracking-widest">TRUST SCORE</div>
                      </div>
                    </div>

                    <div className="grid grid-cols-3 gap-6 border-y border-white/5 py-6 mb-8">
                      <div className="space-y-1">
                        <div className="text-[10px] font-bold text-[#94A3B8] uppercase tracking-widest">Competency</div>
                        <div className="text-sm font-bold text-white flex items-center gap-2">
                          <Brain size={14} className="text-[#6366f1]" />
                          {candidate.topCompetencies?.[0] || "Generalist"}
                        </div>
                      </div>
                      <div className="space-y-1">
                        <div className="text-[10px] font-bold text-[#94A3B8] uppercase tracking-widest">Level</div>
                        <div className="text-sm font-bold text-white flex items-center gap-2">
                          <Zap size={14} className="text-[#38bdf8]" />
                          {candidate.trustLevel}
                        </div>
                      </div>
                      <div className="space-y-1">
                        <div className="text-[10px] font-bold text-[#94A3B8] uppercase tracking-widest">Identity</div>
                        <div className="text-sm font-bold text-white flex items-center gap-2">
                          <CheckCircle2 size={14} className={candidate.identityVerified ? "text-[#10b981]" : "text-white/20"} />
                          {candidate.identityVerified ? "Verified" : "Pending"}
                        </div>
                      </div>
                    </div>

                    <div className="flex items-center justify-between">
                      <div className="flex -space-x-2">
                        {candidate.topCompetencies?.slice(1, 3).map((comp: string, idx: number) => (
                          <div key={idx} className="h-8 w-8 rounded-full bg-white/10 border-2 border-[#0F172A] flex items-center justify-center text-[10px] font-bold text-white">
                            {comp.substring(0, 3).toUpperCase()}
                          </div>
                        ))}
                      </div>
                      <div className="flex gap-2">
                        <Button variant="ghost" size="icon" className={cn("text-[#94A3B8] hover:text-white", candidate.savedByRecruiter && "text-amber-500")}>
                          <Star size={18} fill={candidate.savedByRecruiter ? "currentColor" : "none"} />
                        </Button>
                        <Link href={`/recruiter/candidate/${candidate.candidateId}`}>
                          <Button className="bg-[#6366f1] hover:bg-[#4f46e5] text-white rounded-xl px-6 font-bold h-10 shadow-lg shadow-indigo-500/20">
                            View Passport
                          </Button>
                        </Link>
                      </div>
                    </div>
                  </Card>
                </motion.div>
              ))
            )}
          </div>

          <div className="flex items-center justify-center py-10">
            <p className="text-sm text-[#94A3B8]">Showing {candidates.length} of {totalElements} verified candidates found.</p>
          </div>
        </div>
      </main>
    </div>
  );
}
