"use client";

import * as React from "react";
import Link from "next/link";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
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
  Sparkles
} from "lucide-react";
import { motion } from "framer-motion";
import { cn } from "@/lib/utils";

const adminNavItems = [
  { icon: Monitor, label: "Overview", active: true },
  { icon: Users, label: "User Management" },
  { icon: ShieldCheck, label: "Verifications" },
  { icon: AlertTriangle, label: "Security Logs" },
  { icon: Cpu, label: "AI Configuration" },
  { icon: Terminal, label: "System Health" },
];

import { useQuery } from "@tanstack/react-query";
import { adminService } from "@/services/admin-service";
import { useAuth } from "@/hooks/use-auth";

export default function AdminDashboardPage() {
  const { user } = useAuth();
  
  const { data: statsResponse, isLoading } = useQuery({
    queryKey: ["adminStats"],
    queryFn: adminService.getStats,
  });

  const stats = statsResponse?.data || {
    totalUsers: "24,892",
    activeAssessments: "1,402",
    pendingReviews: 86,
    hiringVelocity: "14.8d"
  };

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
            <div className="h-10 w-10 rounded-full bg-gradient-to-br from-indigo-500 to-sky-500 flex items-center justify-center text-white font-bold">
              {user?.name?.[0] || "A"}
            </div>
            <div className="flex-1 min-w-0">
              <p className="text-sm font-bold text-white truncate">{user?.name || "System Admin"}</p>
              <p className="text-[10px] font-bold text-[#6366f1] uppercase tracking-widest">Super User</p>
            </div>
          </div>
        </div>
      </aside>

      {/* Main Content Area */}
      <main className="flex-1 overflow-y-auto px-10 py-8 bg-[#020617]">
        <div className="max-w-7xl mx-auto space-y-10">
          
          {/* Top Header */}
          <header className="flex items-center justify-between">
            <div className="space-y-1">
              <h1 className="text-3xl font-bold text-white tracking-tight">Platform Command Center</h1>
              <p className="text-sm text-[#94A3B8] flex items-center gap-2">
                <div className="h-1.5 w-1.5 rounded-full bg-emerald-500 animate-pulse" />
                System Uptime: 99.998% • All services operational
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

          {/* Critical Metrics Grid */}
          <div className="grid grid-cols-1 md:grid-cols-4 gap-6">
            {[
              { label: "Total Users", value: stats.totalUsers, sub: "18.4k Cands | 6.5k Recs", icon: Users, color: "text-[#6366f1]" },
              { label: "Active Assessments", value: stats.activeAssessments, sub: "Live technical tests", icon: Activity, color: "text-[#38bdf8]" },
              { label: "Pending Reviews", value: stats.pendingReviews, sub: "Avg. Wait: 4.2 Hours", icon: ShieldCheck, color: "text-amber-500" },
              { label: "Hiring Velocity", value: stats.hiringVelocity, sub: "2.1x Market Average", icon: TrendingUp, color: "text-[#10b981]" }
            ].map((stat, i) => (
              <Card key={i} className="bg-[#0F172A] border-white/5 p-6 rounded-[2rem] space-y-3 group hover:border-white/10 transition-all">
                <div className="flex items-center justify-between">
                  <div className={cn("h-8 w-8 rounded-lg bg-white/5 flex items-center justify-center", stat.color)}>
                    <stat.icon size={18} />
                  </div>
                  <TrendingUp size={14} className="text-white/10 group-hover:text-white/40 transition-colors" />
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
            
            {/* Security & Fraud Monitoring */}
            <section className="lg:col-span-7 space-y-6">
              <div className="flex items-center justify-between">
                <h3 className="text-lg font-bold text-white flex items-center gap-2">
                  <Lock size={18} className="text-rose-500" />
                  Security & Fraud Monitoring
                </h3>
                <Badge variant="destructive" className="bg-rose-500/10 text-rose-500 border-none uppercase text-[10px] tracking-widest px-3">High Priority</Badge>
              </div>
              <div className="space-y-4">
                {[
                  { title: "Multiple IP Login Detected", desc: "Geo-loc conflict: NY, USA vs Moscow, RU", icon: Globe, detail: "User: MZ-9921-X" },
                  { title: "Identity Mismatch (AI Vision)", desc: "Live cam vs ID card photo (Confidence: 12%)", icon: Fingerprint, detail: "Assessment: #A-1402" },
                  { title: "Anomalous API Traffic", desc: "High frequency scraping on Profile endpoints", icon: Terminal, detail: "Origin: 192.168.1.45" },
                ].map((log, i) => (
                  <Card key={i} className="bg-[#0F172A] border-white/5 p-6 rounded-2xl flex items-center gap-6 group hover:border-rose-500/20 transition-all">
                    <div className="h-12 w-12 rounded-xl bg-rose-500/10 flex items-center justify-center text-rose-500 shrink-0">
                      <log.icon size={24} />
                    </div>
                    <div className="flex-1 space-y-1">
                      <h4 className="text-sm font-bold text-white">{log.title}</h4>
                      <p className="text-xs text-[#94A3B8] leading-relaxed">{log.desc}</p>
                    </div>
                    <div className="text-right">
                      <div className="text-[10px] font-bold text-rose-500/60 uppercase tracking-widest mb-1">Details</div>
                      <div className="text-xs font-mono text-white/40">{log.detail}</div>
                    </div>
                  </Card>
                ))}
              </div>
            </section>

            {/* AI Moderation & Integrity */}
            <section className="lg:col-span-5 space-y-6">
              <Card className="bg-gradient-to-br from-[#6366f1] to-[#4f46e5] border-none p-10 rounded-[3rem] text-white relative overflow-hidden h-full">
                <div className="absolute top-0 right-0 p-10 opacity-10">
                  <Brain size={120} />
                </div>
                <div className="relative space-y-8">
                  <div className="flex items-center gap-3">
                    <Sparkles size={24} />
                    <h3 className="text-xl font-black uppercase tracking-tight">AI Moderation</h3>
                  </div>
                  <div className="p-6 rounded-2xl bg-white/10 border border-white/20 backdrop-blur-xl">
                    <p className="text-sm text-indigo-50 leading-relaxed font-medium">
                      "AI identified potential **plagiarism in 4 Senior Dev assessments**. Automated lock applied. Manual review requested for candidates in the 'Verification' queue."
                    </p>
                  </div>
                  <div className="grid grid-cols-2 gap-4">
                    <div className="space-y-1">
                      <p className="text-[10px] font-bold text-indigo-200 uppercase tracking-widest">Integrity Score</p>
                      <p className="text-3xl font-black">99.4%</p>
                    </div>
                    <div className="space-y-1 text-right">
                      <p className="text-[10px] font-bold text-indigo-200 uppercase tracking-widest">Avg. Completion</p>
                      <p className="text-3xl font-black">42m</p>
                    </div>
                  </div>
                  <Button className="w-full h-12 bg-white text-[#6366f1] hover:bg-white/90 rounded-xl font-bold shadow-xl shadow-indigo-500/20">
                    Review Flagged Content
                  </Button>
                </div>
              </Card>
            </section>

            {/* Pending Verification Reviews */}
            <section className="lg:col-span-12 space-y-6">
              <div className="flex items-center justify-between">
                <h3 className="text-lg font-bold text-white">Pending Verification Reviews</h3>
                <Button variant="ghost" className="text-sm text-[#94A3B8] hover:text-white gap-2">
                  View All Reviews
                  <ChevronRight size={16} />
                </Button>
              </div>
              <div className="bg-[#0F172A] border border-white/5 rounded-[2.5rem] overflow-hidden">
                <table className="w-full text-left border-collapse">
                  <thead>
                    <tr className="border-b border-white/5 bg-white/[0.01]">
                      <th className="px-8 py-5 text-xs font-bold text-[#94A3B8] uppercase tracking-widest">Entity Name</th>
                      <th className="px-8 py-5 text-xs font-bold text-[#94A3B8] uppercase tracking-widest">Type</th>
                      <th className="px-8 py-5 text-xs font-bold text-[#94A3B8] uppercase tracking-widest">Wait Time</th>
                      <th className="px-8 py-5 text-xs font-bold text-[#94A3B8] uppercase tracking-widest text-right">Action</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-white/5">
                    {[
                      { name: "Jordan Smith", type: "Candidate", wait: "2.1h", status: "Identity Review" },
                      { name: "NexGen Labs", type: "Recruiter / Business", wait: "4.8h", status: "Corporate Audit" },
                      { name: "Elena Markova", type: "Candidate", wait: "1.4h", status: "Assessment Audit" },
                      { name: "Sultan Ahmed", type: "Candidate", wait: "0.5h", status: "Tier Upgrade" },
                    ].map((row, i) => (
                      <tr key={i} className="group hover:bg-white/[0.02] transition-colors">
                        <td className="px-8 py-6">
                          <div className="font-bold text-white group-hover:text-[#6366f1] transition-colors">{row.name}</div>
                        </td>
                        <td className="px-8 py-6">
                          <Badge className="bg-white/5 text-[#94A3B8] border-none text-[10px] font-bold px-3 py-1">{row.type}</Badge>
                        </td>
                        <td className="px-8 py-6 text-sm text-[#94A3B8]">{row.wait}</td>
                        <td className="px-8 py-6 text-right">
                          <Button variant="outline" size="sm" className="border-white/10 bg-white/5 text-white hover:bg-[#6366f1] hover:border-[#6366f1] rounded-xl font-bold px-4 h-9 transition-all">
                            Review
                          </Button>
                        </td>
                      </tr>
                    ))}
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
