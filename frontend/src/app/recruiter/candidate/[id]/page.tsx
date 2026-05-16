"use client";

import * as React from "react";
import Link from "next/link";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { 
  Zap, 
  MapPin, 
  ShieldCheck, 
  TrendingUp, 
  Brain, 
  MessageSquare, 
  Calendar, 
  Star, 
  ChevronRight,
  ArrowLeft,
  Activity,
  Award,
  Globe,
  ExternalLink,
  Code2,
  Lock,
  UserCheck,
  FileText
} from "lucide-react";
import { motion } from "framer-motion";
import { cn } from "@/lib/utils";

export default function CandidateDetailPage() {
  return (
    <div className="min-h-screen bg-[#020617] text-[#dce1fb] font-sans selection:bg-indigo-500/30 overflow-x-hidden">
      
      {/* Utility Header */}
      <header className="h-16 border-b border-white/5 flex items-center justify-between px-6 lg:px-12 bg-background/40 backdrop-blur-2xl sticky top-0 z-50">
        <div className="flex items-center gap-6">
          <Link href="/recruiter/explorer" className="flex items-center gap-2 group text-[#94A3B8] hover:text-white transition-colors">
            <ArrowLeft size={18} className="group-hover:-translate-x-1 transition-transform" />
            <span className="text-xs font-bold uppercase tracking-widest">Back to Explorer</span>
          </Link>
          <div className="h-4 w-[1px] bg-white/10" />
          <div className="flex items-center gap-2">
            <div className="h-6 w-6 rounded bg-[#6366f1] flex items-center justify-center text-white">
              <ShieldCheck size={14} />
            </div>
            <span className="text-xs font-black tracking-tighter text-white uppercase">VERIFIED TALENT DETAIL</span>
          </div>
        </div>
        <div className="flex items-center gap-4">
          <Button variant="ghost" size="icon" className="text-[#94A3B8] hover:text-white">
            <Star size={20} />
          </Button>
          <Button className="bg-[#6366f1] hover:bg-[#4f46e5] text-white px-6 h-10 rounded-xl font-bold shadow-lg shadow-indigo-500/20">
            Schedule Interview
          </Button>
        </div>
      </header>

      <main className="max-w-7xl mx-auto px-6 py-12 space-y-12">
        
        {/* Profile Hero Section */}
        <section className="grid grid-cols-12 gap-10 items-start">
          <div className="col-span-12 lg:col-span-8 flex flex-col md:flex-row gap-10 p-10 rounded-[3rem] bg-gradient-to-br from-indigo-500/10 via-transparent to-sky-500/10 border border-white/5">
            <div className="h-40 w-40 rounded-3xl overflow-hidden border-2 border-[#6366f1]/30 shrink-0">
              <img src="/okichukwu_amadi_profile_1778881723037.png" alt="Okichukwu Amadi" className="h-full w-full object-cover" />
            </div>
            <div className="space-y-6">
              <div className="space-y-2">
                <div className="flex items-center gap-3">
                  <h1 className="text-5xl font-bold text-white tracking-tighter">Okichukwu Amadi</h1>
                  <Badge variant="success" className="bg-[#10b981]/10 text-[#10b981] border-[#10b981]/20 px-3 py-1 uppercase text-[10px] tracking-widest">Platinum</Badge>
                </div>
                <p className="text-xl text-[#6366f1] font-medium flex items-center gap-2">
                  <MapPin size={18} />
                  Lagos, Nigeria • Senior Systems Architect
                </p>
              </div>
              <p className="text-[#94A3B8] leading-relaxed text-lg max-w-2xl">
                8+ years of expertise in distributed systems and cloud-native infrastructure. Proven track record at scale, handling multi-cloud network management and secure consensus protocols.
              </p>
              <div className="flex flex-wrap gap-3">
                {["Rust", "Distributed Systems", "Cloud-Native", "Financial Settlement"].map(tag => (
                  <Badge key={tag} className="bg-white/5 text-white border-white/5 px-4 py-1.5">{tag}</Badge>
                ))}
              </div>
            </div>
          </div>

          <div className="col-span-12 lg:col-span-4 grid gap-6">
            <Card className="bg-[#0F172A] border-white/5 p-8 rounded-[2rem] text-center space-y-2">
              <div className="text-[10px] font-bold text-[#94A3B8] uppercase tracking-widest">Passport Rank</div>
              <div className="text-5xl font-black text-white">Top 1%</div>
              <p className="text-xs text-[#10b981] font-bold">Global Elite Elite</p>
            </Card>
            <Card className="bg-[#0F172A] border-white/5 p-8 rounded-[2rem] text-center space-y-2">
              <div className="text-[10px] font-bold text-[#94A3B8] uppercase tracking-widest">Reliability Score</div>
              <div className="text-5xl font-black text-white">98.4%</div>
              <p className="text-xs text-[#6366f1] font-bold">AI Consistency Rating</p>
            </Card>
          </div>
        </section>

        {/* Detailed Insights Tabs */}
        <div className="grid grid-cols-12 gap-10">
          
          {/* Left Side: Deep Analysis */}
          <div className="col-span-12 lg:col-span-8 space-y-10">
            <Tabs defaultValue="fit-analysis" className="w-full">
              <TabsList className="bg-white/5 border border-white/5 h-12 p-1 rounded-xl w-full justify-start gap-2">
                <TabsTrigger value="fit-analysis" className="rounded-lg h-full px-8 data-[state=active]:bg-[#6366f1] data-[state=active]:text-white">AI Fit Analysis</TabsTrigger>
                <TabsTrigger value="competencies" className="rounded-lg h-full px-8 data-[state=active]:bg-[#6366f1] data-[state=active]:text-white">Competency Map</TabsTrigger>
                <TabsTrigger value="history" className="rounded-lg h-full px-8 data-[state=active]:bg-[#6366f1] data-[state=active]:text-white">Assessment History</TabsTrigger>
              </TabsList>

              <TabsContent value="fit-analysis" className="mt-8">
                <Card className="bg-[#0F172A] border-white/5 p-10 rounded-[2.5rem] space-y-10">
                  <div className="grid md:grid-cols-2 gap-10">
                    <div className="space-y-6">
                      <div className="flex items-center gap-3 text-[#6366f1]">
                        <Brain size={20} />
                        <h3 className="text-lg font-bold uppercase tracking-tight">Behavioral Synthesis</h3>
                      </div>
                      <ul className="space-y-4">
                        {[
                          "Exceptional architectural consistency in coding assessments.",
                          "Communication style matches high-stakes stakeholder environments.",
                          "Note: Prefers decentralized team structures over rigid hierarchy.",
                        ].map((point, i) => (
                          <li key={i} className="flex gap-3 text-[#94A3B8] leading-relaxed">
                            <div className="h-1.5 w-1.5 rounded-full bg-[#6366f1] mt-2 shrink-0" />
                            {point}
                          </li>
                        ))}
                      </ul>
                    </div>
                    <div className="p-8 rounded-3xl bg-white/[0.02] border border-white/5 space-y-6">
                      <div className="flex items-center justify-between">
                        <span className="text-xs font-bold text-[#94A3B8] uppercase">Technical Precision</span>
                        <span className="text-sm font-black text-[#10b981]">99/100</span>
                      </div>
                      <div className="h-2 w-full bg-white/5 rounded-full overflow-hidden">
                        <div className="h-full bg-[#10b981] w-[99%]" />
                      </div>
                      <p className="text-[10px] text-[#94A3B8] leading-relaxed italic">
                        "Okichukwu shows 0.02% deviation from optimal architectural patterns in high-load simulations."
                      </p>
                    </div>
                  </div>
                </Card>
              </TabsContent>

              <TabsContent value="competencies" className="mt-8">
                <Card className="bg-[#0F172A] border-white/5 p-10 rounded-[2.5rem] h-[400px] flex items-center justify-center">
                  <div className="text-center space-y-4">
                    <Activity size={48} className="text-[#6366f1]/20 mx-auto" />
                    <p className="text-[#94A3B8]">Multidimensional Competency Matrix Loading...</p>
                  </div>
                </Card>
              </TabsContent>
            </Tabs>

            {/* Portfolio & Major Works */}
            <section className="space-y-8">
              <h3 className="text-2xl font-bold text-white flex items-center gap-3">
                <Award size={24} className="text-[#6366f1]" />
                Portfolio & Major Works
              </h3>
              <div className="grid md:grid-cols-2 gap-6">
                {[
                  { 
                    title: "OmniCloud Mesh Orchestrator", 
                    desc: "Lead architect for a multi-cloud network management tool handling 1M+ req/sec.",
                    tag: "Scale Architecture"
                  },
                  { 
                    title: "HyperLedger Integration", 
                    desc: "Developed custom consensus algorithms for secure financial settlement layers.",
                    tag: "FinTech Security"
                  }
                ].map((work, i) => (
                  <Card key={i} className="bg-[#0F172A] border-white/5 p-8 rounded-[2rem] group hover:border-[#6366f1]/20 transition-all">
                    <div className="flex justify-between items-start mb-6">
                      <Badge className="bg-[#6366f1]/10 text-[#6366f1] border-none px-3 py-1 text-[10px] font-black uppercase tracking-widest">{work.tag}</Badge>
                      <ExternalLink size={16} className="text-white/20 group-hover:text-white transition-all" />
                    </div>
                    <h4 className="text-xl font-bold text-white mb-3">{work.title}</h4>
                    <p className="text-sm text-[#94A3B8] leading-relaxed">{work.desc}</p>
                  </Card>
                ))}
              </div>
            </section>
          </div>

          {/* Right Side: Recruiter Tools */}
          <div className="col-span-12 lg:col-span-4 space-y-10">
            
            {/* Quick Actions Card */}
            <Card className="bg-[#6366f1] text-white p-10 rounded-[2.5rem] shadow-2xl relative overflow-hidden group">
              <div className="absolute top-0 right-0 p-8 opacity-10">
                <Sparkles size={80} />
              </div>
              <div className="relative space-y-8">
                <div className="space-y-2">
                  <h3 className="text-2xl font-black">Recruiter Actions</h3>
                  <p className="text-indigo-100 text-sm opacity-80">Finalize your decision for Okichukwu.</p>
                </div>
                <div className="space-y-4">
                  <Button className="w-full h-14 bg-white text-[#6366f1] hover:bg-white/90 rounded-2xl font-bold">
                    Schedule Technical Interview
                  </Button>
                  <Button variant="ghost" className="w-full h-14 text-white hover:bg-white/10 rounded-2xl font-bold border border-white/20">
                    Request Deep-Dive Call
                  </Button>
                </div>
              </div>
            </Card>

            {/* Verification Status */}
            <section className="space-y-6">
              <h3 className="text-xs font-black uppercase tracking-[0.2em] text-[#94A3B8]">Verification Ledger</h3>
              <Card className="bg-[#0F172A] border-white/5 p-8 rounded-[2.5rem] space-y-6">
                {[
                  { label: "Identity matching", status: "Verified", color: "text-[#10b981]" },
                  { label: "Skills audit", status: "Gold Tier", color: "text-[#6366f1]" },
                  { label: "Background check", status: "Cleared", color: "text-[#10b981]" },
                ].map((item, i) => (
                  <div key={i} className="flex items-center justify-between">
                    <span className="text-sm font-medium text-white/60">{item.label}</span>
                    <span className={cn("text-[10px] font-bold uppercase tracking-widest", item.color)}>{item.status}</span>
                  </div>
                ))}
                <div className="pt-4 border-t border-white/5">
                  <p className="text-[10px] text-[#94A3B8] leading-relaxed italic">
                    Blockchain verification hash: 0x82f9b8c...d92
                  </p>
                </div>
              </Card>
            </section>

            {/* Internal Notes */}
            <section className="space-y-4">
              <div className="flex items-center justify-between">
                <h3 className="text-xs font-black uppercase tracking-[0.2em] text-[#94A3B8]">Internal Recruiter Notes</h3>
                <Button variant="ghost" size="sm" className="h-6 text-[10px] text-[#6366f1] hover:bg-transparent">EDIT</Button>
              </div>
              <div className="p-6 rounded-2xl bg-white/[0.02] border border-dashed border-white/10 min-h-[120px] text-sm text-[#94A3B8] italic">
                "High potential for the OmniCloud project. Strong match with current architecture stack. Need to clarify availability for November start date."
              </div>
            </section>
          </div>

        </div>
      </main>

    </div>
  );
}
