"use client";

import * as React from "react";
import Link from "next/link";
import DashboardLayout from "@/components/layout/dashboard-layout";
import { 
  Card, 
  CardContent, 
  CardHeader, 
  CardTitle,
  CardDescription 
} from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { 
  TrendingUp, 
  ShieldCheck, 
  Zap, 
  Clock, 
  ChevronRight,
  Target,
  Network,
  Search,
  Bell,
  Activity,
  Award,
  ExternalLink,
  ArrowRight
} from "lucide-react";
import { motion } from "framer-motion";
import { cn } from "@/lib/utils";

import { useQuery } from "@tanstack/react-query";
import { candidateService } from "@/services/candidate-service";
import { useAuth } from "@/hooks/use-auth";

export default function DashboardPage() {
  const { user } = useAuth();
  const { data: dashboard, isLoading } = useQuery({
    queryKey: ["candidateDashboard"],
    queryFn: candidateService.getDashboard,
  });

  const stats = dashboard?.data || {
    profileViews: 128,
    verified: true,
    activeInterests: 12,
    certificates: 8,
    competencyPercentile: 95
  };

  if (isLoading) {
    return (
      <DashboardLayout>
        <div className="h-screen flex items-center justify-center">
          <Zap className="h-12 w-12 text-[#6366f1] animate-pulse" />
        </div>
      </DashboardLayout>
    );
  }

  return (
    <DashboardLayout>
      <div className="flex flex-col space-y-10">
        
        {/* Top Search & Notifs Bar */}
        <div className="flex items-center justify-between pb-4 border-b border-white/5">
          <div className="relative w-full max-w-md">
            <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-white/20" size={18} />
            <input 
              type="text" 
              placeholder="Search assessments, companies, or certificates..." 
              className="w-full bg-white/5 border border-white/5 rounded-xl py-2 pl-10 pr-4 text-sm text-white focus:outline-none focus:border-[#6366f1] transition-colors"
            />
          </div>
          <div className="flex items-center gap-4">
            <Button variant="ghost" size="icon" className="relative text-[#94A3B8] hover:text-white">
              <Bell size={20} />
              <div className="absolute top-2 right-2 h-2 w-2 bg-[#6366f1] rounded-full border-2 border-[#020617]" />
            </Button>
            <div className="h-8 w-8 rounded-full bg-white/10" />
          </div>
        </div>

        {/* Welcome Header */}
        <div className="flex flex-col md:flex-row items-start md:items-center justify-between gap-6">
          <div className="space-y-1">
            <h1 className="text-2xl md:text-3xl font-black tracking-tight text-white capitalize">
              Welcome back, {stats.full_name?.split(' ')[0] || user?.user_metadata?.full_name?.split(' ')[0] || "User"}
            </h1>
            <p className="text-[#94A3B8] text-sm font-medium">
              Your Trust Score is <span className="text-[#6366f1] font-black">{stats.trust_score?.toFixed(1) || "0.0"}</span> — You are in the <span className="text-[#6366f1] font-black">top {100 - (stats.competencyPercentile || 85)}%</span> of candidates.
            </p>
          </div>
          <Link href="/assessments" className="w-full md:w-auto">
            <Button className="bg-[#6366f1] hover:bg-[#4f46e5] text-white px-8 h-12 rounded-2xl shadow-lg shadow-indigo-500/20 font-bold group w-full">
              New Assessment
              <ArrowRight size={18} className="ml-2 group-hover:translate-x-1 transition-transform" />
            </Button>
          </Link>
        </div>

        {/* Primary Stats Grid */}
        <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-4">
          <Card className="bg-[#0F172A] border-white/5 relative overflow-hidden group">
            <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
              <CardTitle className="text-xs font-bold uppercase tracking-widest text-[#94A3B8]">Profile Visibility</CardTitle>
              <TrendingUp className="h-4 w-4 text-[#6366f1]" />
            </CardHeader>
            <CardContent>
              <div className="text-3xl font-black text-white">{stats.profileViews}</div>
              <p className="text-[10px] text-[#94A3B8] uppercase font-bold tracking-wider mt-1">Recruiter views (30 days)</p>
            </CardContent>
          </Card>
          
          <Card className="bg-[#0F172A] border-white/5 relative overflow-hidden group">
            <div className="absolute top-0 right-0 p-4 opacity-10 group-hover:opacity-20 transition-opacity">
              <ShieldCheck size={48} className="text-[#10b981]" />
            </div>
            <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
              <CardTitle className="text-xs font-bold uppercase tracking-widest text-[#94A3B8]">Identity Status</CardTitle>
              <div className={`h-2 w-2 rounded-full ${stats.identity_verified ? "bg-[#10b981] shadow-[0_0_8px_#10b981]" : "bg-amber-500"}`} />
            </CardHeader>
            <CardContent>
              <div className="text-3xl font-black text-white">{stats.identity_verified ? "Platinum" : "Basic"}</div>
              <p className="text-[10px] text-[#94A3B8] uppercase font-bold tracking-wider mt-1">{stats.identity_verified ? "Full Identity Verified" : "Verification Required"}</p>
            </CardContent>
          </Card>

          <Card className="bg-[#0F172A] border-white/5 relative overflow-hidden group">
            <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
              <CardTitle className="text-xs font-bold uppercase tracking-widest text-[#94A3B8]">Active Interests</CardTitle>
              <Target className="h-4 w-4 text-[#38bdf8]" />
            </CardHeader>
            <CardContent>
              <div className="text-3xl font-black text-white">{stats.activeInterests}</div>
              <p className="text-[10px] text-[#94A3B8] uppercase font-bold tracking-wider mt-1">Shortlisted Roles & Views</p>
            </CardContent>
          </Card>

          <Card className="bg-[#0F172A] border-white/5 relative overflow-hidden group">
            <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
              <CardTitle className="text-xs font-bold uppercase tracking-widest text-[#94A3B8]">Certificates</CardTitle>
              <Award className="h-4 w-4 text-amber-500" />
            </CardHeader>
            <CardContent>
              <div className="text-3xl font-black text-white">{stats.certificates.toString().padStart(2, '0')}</div>
              <p className="text-[10px] text-[#94A3B8] uppercase font-bold tracking-wider mt-1">Verified Technical Credentials</p>
            </CardContent>
          </Card>
        </div>

        <div className="grid gap-8 md:grid-cols-2 lg:grid-cols-12">
          {/* Main Visual: Skill Matrix */}
          <Card className="lg:col-span-8 bg-[#0F172A] border-white/5 rounded-[2rem] overflow-hidden">
            <CardHeader className="flex flex-row items-center justify-between border-b border-white/5 px-8 py-6">
              <div className="space-y-1">
                <CardTitle className="text-xl font-bold text-white">Skill Matrix</CardTitle>
                <CardDescription className="text-[#94A3B8] text-xs">Multidimentional competency mapping</CardDescription>
              </div>
              <Button variant="ghost" size="sm" className="text-[#6366f1] hover:text-[#6366f1] hover:bg-[#6366f1]/10">
                View Report
                <ChevronRight className="ml-1 h-4 w-4" />
              </Button>
            </CardHeader>
            <CardContent className="h-[400px] flex items-center justify-center bg-white/[0.01]">
              <div className="flex flex-col items-center gap-6 text-[#94A3B8]/30">
                <div className="relative">
                  <Network size={120} className="animate-pulse" />
                  <div className="absolute inset-0 bg-indigo-500/10 blur-3xl rounded-full" />
                </div>
                <p className="text-sm font-bold tracking-[0.2em] uppercase">Visualizing Competency Network...</p>
              </div>
            </CardContent>
          </Card>

          {/* AI Growth Path */}
          <div className="lg:col-span-4 space-y-8">
            <Card className="bg-[#0F172A] border-white/5 rounded-[2rem] h-full overflow-hidden">
              <CardHeader className="bg-[#6366f1]/5 border-b border-white/5 px-8 py-6">
                <div className="flex items-center gap-2 mb-1">
                  <Zap className="h-4 w-4 text-[#6366f1] fill-[#6366f1]" />
                  <CardTitle className="text-lg font-bold text-white">AI Growth Path</CardTitle>
                </div>
                <CardDescription className="text-[#94A3B8] text-xs">Recommended for Staff Match</CardDescription>
              </CardHeader>
              <CardContent className="p-8 space-y-10">
                <div className="space-y-4">
                  <div className="flex items-center justify-between">
                    <h4 className="text-sm font-bold text-white">Kubernetes Orchestration</h4>
                    <span className="text-xs font-black text-[#10b981]">+42% Match</span>
                  </div>
                  <p className="text-xs text-[#94A3B8] leading-relaxed">
                    Mastering K8s will increase your profile match for "Staff Engineer" roles by 42%.
                  </p>
                  <div className="h-2 w-full bg-white/5 rounded-full overflow-hidden">
                    <div className="h-full bg-gradient-to-r from-[#6366f1] to-[#38bdf8] w-[65%]" />
                  </div>
                </div>

                <div className="space-y-4">
                  <div className="flex items-center justify-between">
                    <h4 className="text-sm font-bold text-white">Cloud Infrastructure</h4>
                    <span className="text-xs font-black text-amber-500">L4 Level</span>
                  </div>
                  <p className="text-xs text-[#94A3B8] leading-relaxed">
                    You've reached L4. One more project verification to unlock Expert status.
                  </p>
                  <div className="h-2 w-full bg-white/5 rounded-full overflow-hidden">
                    <div className="h-full bg-gradient-to-r from-amber-500 to-orange-500 w-[85%]" />
                  </div>
                </div>

                <Button className="w-full mt-6 h-12 rounded-xl border border-white/10 bg-white/5 text-white font-bold hover:bg-white/10">
                  Gap Analysis Report
                </Button>
              </CardContent>
            </Card>
          </div>
        </div>

        {/* Active Interests & Activity */}
        <div className="grid gap-8 lg:grid-cols-3">
          <section className="lg:col-span-2 space-y-6">
            <div className="flex items-center justify-between">
              <h3 className="text-xl font-bold text-white">Active Interests</h3>
              <Button variant="ghost" size="sm" className="text-xs text-[#94A3B8]">View All</Button>
            </div>
            <div className="grid gap-4 sm:grid-cols-2">
              {[
                { company: "Stripe, Inc.", action: "Shortlisted for Senior Role", time: "2 hours ago", color: "bg-indigo-500" },
                { company: "Airbnb", action: "Viewed Project Portfolio", time: "Yesterday", color: "bg-red-500" },
                { company: "Scale AI", action: "Requested Assessment Results", time: "3 days ago", color: "bg-white" },
                { company: "Vercel", action: "Skill Passport Downloaded", time: "1 week ago", color: "bg-black border border-white/10" },
              ].map((item, i) => (
                <Card key={i} className="bg-[#0F172A] border-white/5 p-6 rounded-2xl group hover:border-white/10 transition-all">
                  <div className="flex items-start justify-between">
                    <div className="flex items-center gap-4">
                      <div className={cn("h-12 w-12 rounded-xl flex items-center justify-center text-white font-black", item.color)}>
                        {item.company[0]}
                      </div>
                      <div>
                        <h4 className="text-sm font-bold text-white">{item.company}</h4>
                        <p className="text-xs text-[#94A3B8] mt-0.5">{item.action}</p>
                      </div>
                    </div>
                    <span className="text-[10px] font-bold text-[#94A3B8] uppercase">{item.time}</span>
                  </div>
                </Card>
              ))}
            </div>
          </section>

          <section className="space-y-6">
            <h3 className="text-xl font-bold text-white">Verification Ledger</h3>
            <Card className="bg-[#0F172A] border-white/5 rounded-2xl p-6">
              <div className="space-y-6">
                {[
                  { label: "Identity matching", status: "Success", time: "June 24" },
                  { label: "Background audit", status: "Success", time: "June 26" },
                  { label: "Skill validation", status: "Processing", time: "Live" },
                ].map((item, i) => (
                  <div key={i} className="flex items-center justify-between">
                    <div className="flex items-center gap-3">
                      <div className={cn(
                        "h-2 w-2 rounded-full",
                        item.status === "Success" ? "bg-[#10b981]" : "bg-[#6366f1] animate-pulse"
                      )} />
                      <span className="text-sm font-medium text-white/80">{item.label}</span>
                    </div>
                    <span className="text-[10px] font-bold text-[#94A3B8] uppercase">{item.time}</span>
                  </div>
                ))}
              </div>
              <Button className="w-full mt-8 bg-white/5 border border-white/5 text-white text-xs font-bold py-3 hover:bg-white/10 rounded-xl">
                View Full Audit Log
              </Button>
            </Card>
          </section>
        </div>

      </div>
    </DashboardLayout>
  );
}
