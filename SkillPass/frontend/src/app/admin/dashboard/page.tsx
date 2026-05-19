"use client";

import * as React from "react";
import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import {
  Zap,
  ShieldCheck,
  Users,
  Activity,
  AlertTriangle,
  Brain,
  Lock,
  Globe,
  Search,
  Bell,
  ChevronRight,
  TrendingUp,
  BarChart3,
  Terminal,
  Settings,
  MoreVertical,
  CheckCircle2,
  Fingerprint,
  Cpu,
  ArrowUpRight,
  Sparkles,
  Monitor,       // ← fixed import
} from "lucide-react";
import { motion } from "framer-motion";
import { cn } from "@/lib/utils";
import { useQuery } from "@tanstack/react-query";
import { adminService } from "@/services/admin-service";
import { useAuth } from "@/hooks/use-auth";

const adminNavItems = [
  { icon: Monitor,       label: "Overview",        active: true },
  { icon: Users,         label: "User Management" },
  { icon: ShieldCheck,   label: "Verifications" },
  { icon: AlertTriangle, label: "Security Logs" },
  { icon: Cpu,           label: "AI Configuration" },
  { icon: Terminal,      label: "System Health" },
];

export default function AdminDashboardPage() {
  const { user } = useAuth();

  const { data: stats, isLoading, isError } = useQuery({
    queryKey: ["adminStats"],
    queryFn: adminService.getStats,
    refetchInterval: 60_000, // refresh every minute
  });

  const { data: recentSessions } = useQuery({
    queryKey: ["adminRecentSessions"],
    queryFn: () => adminService.getRecentSessions(5),
  });

  const { data: integrityLogs } = useQuery({
    queryKey: ["adminIntegrityLogs"],
    queryFn: () => adminService.getIntegrityLogs(undefined, 3),
  });

  // Derived user display name
  const adminName =
    user?.user_metadata?.full_name ||
    user?.user_metadata?.name ||
    user?.email?.split("@")[0] ||
    "System Admin";

  const adminInitial = adminName[0]?.toUpperCase() ?? "A";

  if (isLoading) {
    return (
      <div className="h-screen bg-[#020617] flex items-center justify-center">
        <ShieldCheck className="h-12 w-12 text-[#6366f1] animate-pulse" />
      </div>
    );
  }

  return (
    <div className="flex h-screen bg-[#020617] text-[#dce1fb] font-sans overflow-hidden">

      {/* Admin Sidebar */}
      <aside className="w-72 border-r border-white/5 flex flex-col bg-[#0c1324] z-40">
        <div className="h-20 flex items-center px-8 border-b border-white/5">
          <div className="flex items-center gap-3">
            <div className="h-8 w-8 rounded-lg bg-[#6366f1] flex items-center justify-center text-white">
              <ShieldCheck size={20} fill="currentColor" />
            </div>
            <span className="text-lg font-black tracking-tighter text-white">SkillPass ADMIN</span>
          </div>
        </div>

        <nav className="flex-1 px-4 py-8 space-y-2">
          {adminNavItems.map((item) => (
            <div
              key={item.label}
              className={cn(
                "flex items-center gap-3 px-4 py-3 rounded-xl transition-all group cursor-pointer",
                item.active
                  ? "bg-[#6366f1] text-white shadow-lg shadow-indigo-500/20"
                  : "text-[#94A3B8] hover:bg-white/5 hover:text-white"
              )}
            >
              <item.icon size={20} />
              <span className="text-sm font-bold">{item.label}</span>
            </div>
          ))}
        </nav>

        <div className="p-6 border-t border-white/5">
          <div className="flex items-center gap-3 p-3 rounded-2xl bg-white/5 border border-white/5">
            <div className="h-10 w-10 rounded-full bg-gradient-to-br from-indigo-500 to-sky-500 flex items-center justify-center text-white font-bold text-sm">
              {adminInitial}
            </div>
            <div className="flex-1 min-w-0">
              <p className="text-sm font-bold text-white truncate">{adminName}</p>
              <p className="text-[10px] font-bold text-[#6366f1] uppercase tracking-widest">Super Admin</p>
            </div>
          </div>
        </div>
      </aside>

      {/* Main Content */}
      <main className="flex-1 overflow-y-auto px-10 py-8 bg-[#020617]">
        <div className="max-w-7xl mx-auto space-y-10">

          {/* Header */}
          <header className="flex items-center justify-between">
            <div className="space-y-1">
              <h1 className="text-3xl font-bold text-white tracking-tight">
                Platform Command Center
              </h1>
              <p className="text-sm text-[#94A3B8] flex items-center gap-2">
                <span className="h-1.5 w-1.5 rounded-full bg-emerald-500 animate-pulse inline-block" />
                {isError
                  ? "Could not load live stats — check Supabase connection"
                  : `${stats?.totalCandidates ?? 0} candidates · ${stats?.totalRecruiters ?? 0} recruiters · updated just now`}
              </p>
            </div>
            <div className="flex items-center gap-4">
              <Button size="icon" variant="outline" className="border-white/5 bg-white/5 text-white">
                <Search size={18} />
              </Button>
              <Button size="icon" variant="outline" className="border-white/5 bg-white/5 text-white relative">
                <Bell size={18} />
                <div className="absolute top-2 right-2 h-2 w-2 rounded-full bg-rose-500" />
              </Button>
              <Button className="bg-white/5 hover:bg-white/10 text-white border border-white/10 rounded-xl px-6 h-10 font-bold gap-2">
                <Settings size={18} />
                System Config
              </Button>
            </div>
          </header>

          {/* Real Metrics Grid */}
          <div className="grid grid-cols-1 md:grid-cols-4 gap-6">
            {[
              {
                label: "Total Users",
                value: stats ? (stats.totalCandidates + stats.totalRecruiters).toLocaleString() : "—",
                sub: stats ? `${stats.totalCandidates.toLocaleString()} candidates · ${stats.totalRecruiters} recruiters` : "Loading...",
                icon: Users,
                color: "text-[#6366f1]",
              },
              {
                label: "Assessments Completed",
                value: stats?.completedSessions?.toLocaleString() ?? "—",
                sub: `Pass rate: ${stats?.passRate ?? 0}%`,
                icon: Activity,
                color: "text-[#38bdf8]",
              },
              {
                label: "Avg Trust Score",
                value: stats ? `${stats.averageTrustScore}` : "—",
                sub: `${stats?.verifiedCandidates ?? 0} verified candidates`,
                icon: ShieldCheck,
                color: "text-amber-500",
              },
              {
                label: "New Signups (7d)",
                value: stats?.recentSignups?.toLocaleString() ?? "—",
                sub: `${stats?.platformActivityToday ?? 0} sessions started today`,
                icon: TrendingUp,
                color: "text-[#10b981]",
              },
            ].map((stat, i) => (
              <Card
                key={i}
                className="bg-[#0F172A] border-white/5 p-6 rounded-[2rem] space-y-3 group hover:border-white/10 transition-all"
              >
                <div className="flex items-center justify-between">
                  <div className={cn("h-8 w-8 rounded-lg bg-white/5 flex items-center justify-center", stat.color)}>
                    <stat.icon size={18} />
                  </div>
                  <ArrowUpRight size={14} className="text-white/10 group-hover:text-white/40 transition-colors" />
                </div>
                <div className="space-y-0.5">
                  <h4 className="text-[10px] font-bold text-[#94A3B8] uppercase tracking-[0.2em]">{stat.label}</h4>
                  <div className="text-3xl font-black text-white">{stat.value}</div>
                </div>
                <p className="text-[10px] text-[#94A3B8] font-medium truncate">{stat.sub}</p>
              </Card>
            ))}
          </div>

          <div className="grid grid-cols-1 lg:grid-cols-12 gap-8">

            {/* Real Integrity Logs */}
            <section className="lg:col-span-7 space-y-6">
              <div className="flex items-center justify-between">
                <h3 className="text-lg font-bold text-white flex items-center gap-2">
                  <Lock size={18} className="text-rose-500" />
                  Recent Integrity Events
                </h3>
                <Badge variant="destructive" className="bg-rose-500/10 text-rose-500 border-none uppercase text-[10px] tracking-widest px-3">
                  Live
                </Badge>
              </div>

              <div className="space-y-4">
                {(integrityLogs ?? []).length === 0 ? (
                  <Card className="bg-[#0F172A] border-white/5 p-6 rounded-2xl">
                    <p className="text-sm text-[#94A3B8] text-center">No integrity events recorded yet.</p>
                  </Card>
                ) : (
                  (integrityLogs ?? []).map((log: any, i: number) => (
                    <Card key={i} className="bg-[#0F172A] border-white/5 p-6 rounded-2xl flex items-center gap-6 group hover:border-rose-500/20 transition-all">
                      <div className="h-12 w-12 rounded-xl bg-rose-500/10 flex items-center justify-center text-rose-500 shrink-0">
                        <AlertTriangle size={24} />
                      </div>
                      <div className="flex-1 space-y-1">
                        <h4 className="text-sm font-bold text-white capitalize">
                          {log.event_type?.replace(/_/g, " ") ?? "Integrity Event"}
                        </h4>
                        <p className="text-xs text-[#94A3B8]">
                          Confidence: {Math.round((log.confidence ?? 1) * 100)}% · Session: {log.session_id?.slice(0, 8)}...
                        </p>
                      </div>
                      <div className="text-right">
                        <div className="text-[10px] font-bold text-rose-500/60 uppercase tracking-widest mb-1">
                          {new Date(log.logged_at).toLocaleTimeString()}
                        </div>
                      </div>
                    </Card>
                  ))
                )}
              </div>
            </section>

            {/* AI Moderation Card */}
            <section className="lg:col-span-5 space-y-6">
              <Card className="bg-gradient-to-br from-[#6366f1] to-[#4f46e5] border-none p-10 rounded-[3rem] text-white relative overflow-hidden h-full">
                <div className="absolute top-0 right-0 p-10 opacity-10">
                  <Brain size={120} />
                </div>
                <div className="relative space-y-8">
                  <div className="flex items-center gap-3">
                    <Sparkles size={24} />
                    <h3 className="text-xl font-black uppercase tracking-tight">Platform Health</h3>
                  </div>
                  <div className="grid grid-cols-2 gap-4">
                    <div className="space-y-1">
                      <p className="text-[10px] font-bold text-indigo-200 uppercase tracking-widest">Pass Rate</p>
                      <p className="text-3xl font-black">{stats?.passRate ?? 0}%</p>
                    </div>
                    <div className="space-y-1 text-right">
                      <p className="text-[10px] font-bold text-indigo-200 uppercase tracking-widest">Verified</p>
                      <p className="text-3xl font-black">{stats?.verifiedCandidates ?? 0}</p>
                    </div>
                    <div className="space-y-1">
                      <p className="text-[10px] font-bold text-indigo-200 uppercase tracking-widest">Active Jobs</p>
                      <p className="text-3xl font-black">{stats?.activeJobPostings ?? 0}</p>
                    </div>
                    <div className="space-y-1 text-right">
                      <p className="text-[10px] font-bold text-indigo-200 uppercase tracking-widest">Applications</p>
                      <p className="text-3xl font-black">{stats?.totalApplications ?? 0}</p>
                    </div>
                  </div>
                  <Button className="w-full h-12 bg-white text-[#6366f1] hover:bg-white/90 rounded-xl font-bold shadow-xl shadow-indigo-500/20">
                    View Full Analytics
                  </Button>
                </div>
              </Card>
            </section>

            {/* Recent Assessment Sessions */}
            <section className="lg:col-span-12 space-y-6">
              <div className="flex items-center justify-between">
                <h3 className="text-lg font-bold text-white">Recent Assessment Sessions</h3>
                <Button variant="ghost" className="text-sm text-[#94A3B8] hover:text-white gap-2">
                  View All
                  <ChevronRight size={16} />
                </Button>
              </div>
              <div className="bg-[#0F172A] border border-white/5 rounded-[2.5rem] overflow-hidden">
                <table className="w-full text-left border-collapse">
                  <thead>
                    <tr className="border-b border-white/5 bg-white/[0.01]">
                      <th className="px-8 py-5 text-xs font-bold text-[#94A3B8] uppercase tracking-widest">Candidate</th>
                      <th className="px-8 py-5 text-xs font-bold text-[#94A3B8] uppercase tracking-widest">Assessment</th>
                      <th className="px-8 py-5 text-xs font-bold text-[#94A3B8] uppercase tracking-widest">Score</th>
                      <th className="px-8 py-5 text-xs font-bold text-[#94A3B8] uppercase tracking-widest">Status</th>
                      <th className="px-8 py-5 text-xs font-bold text-[#94A3B8] uppercase tracking-widest text-right">Action</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-white/5">
                    {(recentSessions ?? []).length === 0 ? (
                      <tr>
                        <td colSpan={5} className="px-8 py-8 text-center text-sm text-[#94A3B8]">
                          No sessions yet. Sessions will appear here once candidates start assessments.
                        </td>
                      </tr>
                    ) : (
                      (recentSessions ?? []).map((session: any, i: number) => (
                        <tr key={i} className="group hover:bg-white/[0.02] transition-colors">
                          <td className="px-8 py-6">
                            <div className="font-bold text-white group-hover:text-[#6366f1] transition-colors">
                              {session.profiles?.full_name ?? session.profiles?.email ?? "Unknown"}
                            </div>
                          </td>
                          <td className="px-8 py-6 text-sm text-[#94A3B8]">
                            {session.assessments?.title ?? "—"}
                          </td>
                          <td className="px-8 py-6 text-sm text-white font-bold">
                            {session.score != null ? `${session.score}%` : "—"}
                          </td>
                          <td className="px-8 py-6">
                            <Badge className={cn(
                              "text-[10px] font-bold border-none uppercase tracking-widest px-3 py-1",
                              session.status === "SUBMITTED"   ? "bg-emerald-500/10 text-emerald-400" :
                              session.status === "IN_PROGRESS" ? "bg-amber-500/10 text-amber-400" :
                              "bg-white/5 text-[#94A3B8]"
                            )}>
                              {session.status}
                            </Badge>
                          </td>
                          <td className="px-8 py-6 text-right">
                            <Button
                              variant="outline"
                              size="sm"
                              className="border-white/10 bg-white/5 text-white hover:bg-[#6366f1] hover:border-[#6366f1] rounded-xl font-bold px-4 h-9 transition-all"
                            >
                              Review
                            </Button>
                          </td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>
            </section>

          </div>
        </div>
      </main>
    </div>
  );
}