"use client";

import * as React from "react";
import Link from "next/link";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { 
  Zap, 
  Users, 
  TrendingUp, 
  ShieldCheck, 
  Brain, 
  Scale, 
  ArrowLeft, 
  Download, 
  ChevronRight,
  Globe,
  Terminal,
  Activity,
  Award,
  Sparkles,
  CheckCircle2,
  AlertCircle
} from "lucide-react";
import { motion } from "framer-motion";
import { cn } from "@/lib/utils";

const candidates = [
  {
    id: "OA-9921-X",
    name: "Okichukwu Amadi",
    role: "Senior Systems Architect",
    location: "Lagos, Nigeria",
    match: 98,
    avatar: "OA",
    color: "bg-indigo-500",
    experience: [
      { title: "Lead Architect @ FinTech Global", detail: "Scaled payment infrastructure to 10M+ DAU" },
      { title: "Senior Backend @ CloudScale", detail: "Launched Enterprise Tier (0 to $50M ARR)" }
    ],
    scores: {
      architecture: 99,
      security: 96,
      leadership: 88,
      velocity: 92
    }
  },
  {
    id: "FH-4482-Y",
    name: "Fatima Hassan",
    role: "Lead ML Engineer",
    location: "Dubai, UAE",
    match: 96,
    avatar: "FH",
    color: "bg-amber-500",
    experience: [
      { title: "Head of AI @ GrowthFlow", detail: "Spearheaded international expansion to APAC markets" },
      { title: "Dir. Product Design @ CreativeOS", detail: "Redesigned core UX, increasing retention by 40%" }
    ],
    scores: {
      architecture: 87,
      security: 92,
      leadership: 98,
      velocity: 95
    }
  }
];

export default function ComparisonEnginePage() {
  return (
    <div className="min-h-screen bg-[#020617] text-[#dce1fb] font-sans selection:bg-indigo-500/30 overflow-x-hidden">
      
      {/* Global Header */}
      <header className="h-16 border-b border-white/5 flex items-center justify-between px-6 lg:px-12 bg-background/40 backdrop-blur-2xl sticky top-0 z-50">
        <div className="flex items-center gap-6">
          <Link href="/recruiter/explorer" className="flex items-center gap-2 group text-[#94A3B8] hover:text-white transition-colors">
            <ArrowLeft size={18} className="group-hover:-translate-x-1 transition-transform" />
            <span className="text-xs font-bold uppercase tracking-widest">Back to Explorer</span>
          </Link>
          <div className="h-4 w-[1px] bg-white/10" />
          <div className="flex items-center gap-2">
            <Scale size={18} className="text-[#6366f1]" />
            <span className="text-xs font-black tracking-tighter text-white uppercase">TALENT COMPARISON ENGINE</span>
          </div>
        </div>
        <div className="flex items-center gap-4">
          <Button variant="outline" className="border-white/10 bg-white/5 text-white gap-2">
            <Download size={16} />
            Export Comparison
          </Button>
          <Button className="bg-[#6366f1] hover:bg-[#4f46e5] text-white px-6 h-10 rounded-xl font-bold shadow-lg shadow-indigo-500/20">
            Finalize Selection
          </Button>
        </div>
      </header>

      <main className="max-w-7xl mx-auto px-6 py-12 space-y-12">
        
        <div className="space-y-2">
          <h1 className="text-4xl font-bold text-white tracking-tighter">Analytical side-by-side breakdown</h1>
          <p className="text-[#94A3B8] text-lg">Comparing top candidates for the <span className="text-white font-bold">Senior Product Lead</span> position.</p>
        </div>

        {/* Comparison Grid */}
        <div className="grid grid-cols-12 gap-8">
          
          {/* Candidate Headers */}
          {candidates.map((candidate, i) => (
            <div key={candidate.id} className="col-span-12 lg:col-span-6 space-y-8">
              <Card className="bg-[#0F172A] border-white/5 p-8 rounded-[2.5rem] relative overflow-hidden group">
                <div className="absolute top-0 right-0 p-8 opacity-5">
                  <ShieldCheck size={80} />
                </div>
                <div className="flex items-center gap-6 relative z-10">
                  <div className={cn("h-20 w-20 rounded-2xl flex items-center justify-center text-white font-black text-2xl shadow-xl", candidate.color)}>
                    {candidate.avatar}
                  </div>
                  <div>
                    <h2 className="text-2xl font-bold text-white">{candidate.name}</h2>
                    <p className="text-[#6366f1] font-medium">{candidate.role}</p>
                    <p className="text-xs text-[#94A3B8] uppercase tracking-widest mt-1">ID: {candidate.id}</p>
                  </div>
                  <div className="ml-auto text-right">
                    <div className="text-3xl font-black text-[#6366f1]">{candidate.match}%</div>
                    <div className="text-[10px] font-bold text-[#94A3B8] uppercase">MATCH</div>
                  </div>
                </div>
              </Card>

              {/* Experience Timeline */}
              <section className="space-y-6">
                <h3 className="text-xs font-black uppercase tracking-[0.2em] text-[#94A3B8] px-2">Experience Timeline</h3>
                <div className="space-y-4">
                  {candidate.experience.map((exp, j) => (
                    <Card key={j} className="bg-[#0F172A]/40 border-white/5 p-6 rounded-2xl">
                      <h4 className="text-sm font-bold text-white mb-1">{exp.title}</h4>
                      <p className="text-xs text-[#94A3B8] leading-relaxed">{exp.detail}</p>
                    </Card>
                  ))}
                </div>
              </section>

              {/* Metric Radar Placeholder / Comparison Bars */}
              <section className="space-y-6">
                <h3 className="text-xs font-black uppercase tracking-[0.2em] text-[#94A3B8] px-2">Technical Benchmarks</h3>
                <Card className="bg-[#0F172A] border-white/5 p-8 rounded-[2.5rem] space-y-6">
                  {Object.entries(candidate.scores).map(([label, score]) => (
                    <div key={label} className="space-y-2">
                      <div className="flex justify-between items-center">
                        <span className="text-xs font-bold uppercase text-white/60">{label}</span>
                        <span className="text-sm font-black text-white">{score}</span>
                      </div>
                      <div className="h-1.5 w-full bg-white/5 rounded-full overflow-hidden">
                        <div 
                          className={cn(
                            "h-full transition-all duration-1000",
                            candidate.color.replace('bg-', 'bg-')
                          )} 
                          style={{ width: `${score}%` }} 
                        />
                      </div>
                    </div>
                  ))}
                </Card>
              </section>
            </div>
          ))}

          {/* AI Recommendation Insight */}
          <div className="col-span-12">
            <Card className="bg-gradient-to-br from-indigo-500/10 via-[#0F172A] to-sky-500/10 border border-[#6366f1]/20 p-10 rounded-[3rem] relative overflow-hidden">
              <div className="absolute top-0 right-0 p-10 opacity-10">
                <Brain size={120} className="text-[#6366f1]" />
              </div>
              <div className="relative space-y-8">
                <div className="flex items-center gap-3 text-[#6366f1]">
                  <Sparkles size={24} />
                  <h3 className="text-2xl font-black uppercase tracking-tight">AI Recommendation Insight</h3>
                </div>
                <div className="grid md:grid-cols-2 gap-12">
                  <p className="text-lg text-[#94A3B8] leading-relaxed italic">
                    "While both candidates are exceptionally strong, <span className="text-white font-bold">Okichukwu Amadi</span> shows a 12% higher technical architecture score, making him better suited for the platform scaling requirements. However, <span className="text-white font-bold">Fatima Hassan</span> excels in international growth strategy, which is critical for your Q4 expansion goals."
                  </p>
                  <div className="space-y-6">
                    <div className="flex items-center gap-3 p-4 rounded-2xl bg-[#10b981]/10 border border-[#10b981]/20">
                      <CheckCircle2 className="text-[#10b981]" size={20} />
                      <p className="text-xs text-[#10b981] font-bold">High statistical significance found in verification logs.</p>
                    </div>
                    <div className="flex items-center gap-4 p-5 rounded-2xl bg-white/5 border border-white/10 group cursor-pointer hover:bg-white/10 transition-all">
                      <div className="h-10 w-10 rounded-full bg-[#6366f1] flex items-center justify-center text-white">
                        <Zap size={20} />
                      </div>
                      <p className="text-sm text-white/80">Need a summary of Okichukwu vs. Fatima's security certifications?</p>
                      <ChevronRight size={18} className="ml-auto text-white/20 group-hover:text-white" />
                    </div>
                  </div>
                </div>
              </div>
            </Card>
          </div>

        </div>
      </main>

      {/* Floating Action Bar */}
      <div className="fixed bottom-10 left-1/2 -translate-x-1/2 z-50 bg-[#0F172A]/80 backdrop-blur-2xl border border-white/10 px-8 py-4 rounded-full shadow-2xl flex items-center gap-8">
        <div className="flex items-center gap-2">
          <div className="h-2 w-2 rounded-full bg-emerald-500 animate-pulse" />
          <span className="text-[10px] font-bold text-white uppercase tracking-widest">Comparison Active</span>
        </div>
        <div className="h-4 w-[1px] bg-white/10" />
        <div className="flex gap-4">
          <Button variant="ghost" className="text-[#94A3B8] hover:text-white text-xs font-bold">Clear All</Button>
          <Button className="bg-[#6366f1] hover:bg-[#4f46e5] text-white px-6 h-10 rounded-xl font-bold shadow-lg shadow-indigo-500/20">
            Schedule Comparison Interview
          </Button>
        </div>
      </div>

    </div>
  );
}
