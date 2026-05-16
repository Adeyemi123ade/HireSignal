"use client";

import * as React from "react";
import Link from "next/link";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle, CardDescription } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { 
  Zap, 
  ShieldCheck, 
  BarChart3, 
  Target, 
  Brain, 
  Share2, 
  Download,
  ChevronRight,
  User,
  Activity,
  CheckCircle2,
  AlertCircle
} from "lucide-react";
import { motion } from "framer-motion";
import { cn } from "@/lib/utils";

export default function CompetencyReportPage() {
  return (
    <div className="min-h-screen bg-[#020617] text-[#dce1fb] font-sans overflow-x-hidden">
      
      {/* Report Header */}
      <header className="h-20 border-b border-white/5 flex items-center justify-between px-6 md:px-12 bg-background/40 backdrop-blur-2xl sticky top-0 z-50">
        <div className="flex items-center gap-6">
          <Link href="/dashboard" className="flex items-center gap-2 group">
            <div className="h-10 w-10 rounded-lg bg-[#6366f1] flex items-center justify-center text-white">
              <Zap size={24} fill="currentColor" />
            </div>
            <span className="text-xl font-bold tracking-tighter text-white">HIRESIGNAL</span>
          </Link>
          <div className="h-4 w-[1px] bg-white/10" />
          <nav className="hidden md:flex gap-6">
            <Link href="/dashboard" className="text-sm font-medium text-[#94A3B8] hover:text-white transition-colors">Dashboard</Link>
            <Link href="/assessments" className="text-sm font-medium text-[#94A3B8] hover:text-white transition-colors">Assessments</Link>
            <Link href="/verification" className="text-sm font-medium text-white transition-colors">Verification</Link>
          </nav>
        </div>
        
        <div className="flex items-center gap-4">
          <Button variant="outline" className="border-white/10 bg-white/5 text-white gap-2">
            <Download size={16} />
            Export PDF
          </Button>
          <Button className="bg-[#6366f1] hover:bg-[#4f46e5] text-white gap-2">
            <Share2 size={16} />
            Publish Passport
          </Button>
        </div>
      </header>

      <main className="max-w-7xl mx-auto px-6 py-12 space-y-12">
        
        {/* Candidate Profile Summary */}
        <section className="flex flex-col md:flex-row items-center justify-between gap-8 p-10 rounded-[2.5rem] bg-gradient-to-br from-indigo-500/10 via-transparent to-sky-500/10 border border-white/5">
          <div className="flex items-center gap-6">
            <div className="h-24 w-24 rounded-full border-2 border-[#6366f1] p-1">
              <div className="h-full w-full rounded-full bg-indigo-500/20 flex items-center justify-center text-[#6366f1]">
                <User size={48} />
              </div>
            </div>
            <div>
              <div className="flex items-center gap-3 mb-1">
                <h1 className="text-4xl font-bold text-white tracking-tight">Sultan Ahmed</h1>
                <Badge variant="success" className="bg-[#10b981]/20 text-[#10b981] border-[#10b981]/20 px-3 py-1">
                  <ShieldCheck size={14} className="mr-1.5" />
                  Gold Verified
                </Badge>
              </div>
              <p className="text-[#94A3B8] text-lg">Product Manager • Dubai, United Arab Emirates</p>
            </div>
          </div>
          
          <div className="flex gap-12">
            <div className="text-center">
              <div className="text-xs font-bold text-[#94A3B8] uppercase tracking-widest mb-1">Aggregate Score</div>
              <div className="text-5xl font-black text-white">92<span className="text-xl text-[#6366f1]">/100</span></div>
            </div>
            <div className="text-center">
              <div className="text-xs font-bold text-[#94A3B8] uppercase tracking-widest mb-1">Global Percentile</div>
              <div className="text-5xl font-black text-white">Top 12%</div>
            </div>
          </div>
        </section>

        {/* Main Content Grid */}
        <div className="grid grid-cols-12 gap-8">
          
          {/* Left Column: AI Analysis */}
          <div className="col-span-12 lg:col-span-8 space-y-8">
            <section className="space-y-6">
              <div className="flex items-center justify-between">
                <h2 className="text-2xl font-bold text-white">AI Competency Analysis</h2>
                <span className="text-xs font-mono text-[#94A3B8]">ENGINE VERSION V4.2</span>
              </div>
              
              <Tabs defaultValue="insights" className="w-full">
                <TabsList className="bg-white/5 border border-white/5 p-1 h-12 w-full justify-start rounded-xl">
                  <TabsTrigger value="insights" className="rounded-lg data-[state=active]:bg-[#6366f1] data-[state=active]:text-white h-full px-8">AI Insights</TabsTrigger>
                  <TabsTrigger value="skill-matrix" className="rounded-lg data-[state=active]:bg-[#6366f1] data-[state=active]:text-white h-full px-8">Skill Matrix</TabsTrigger>
                  <TabsTrigger value="behavioral" className="rounded-lg data-[state=active]:bg-[#6366f1] data-[state=active]:text-white h-full px-8">Behavioral Audit</TabsTrigger>
                </TabsList>
                
                <TabsContent value="insights" className="mt-8 space-y-6">
                  <Card className="bg-[#0F172A] border-white/5 p-8 rounded-[2rem]">
                    <div className="space-y-8">
                      <div className="space-y-4">
                        <div className="flex items-center gap-3 text-[#6366f1]">
                          <Brain size={20} />
                          <h3 className="text-xl font-bold uppercase tracking-tight">Architectural Precision</h3>
                        </div>
                        <p className="text-[#94A3B8] leading-relaxed text-lg">
                          The candidate demonstrates exceptional systematic thinking. During the assessment, they consistently prioritized scalable patterns over quick fixes, placing them in the 98th percentile for architecture.
                        </p>
                      </div>
                      
                      <div className="p-6 rounded-2xl bg-[#6366f1]/5 border border-[#6366f1]/20 border-l-4 border-l-[#6366f1]">
                        <div className="flex items-center gap-3 mb-2 text-[#6366f1]">
                          <Activity size={18} />
                          <span className="text-xs font-bold uppercase tracking-widest">Growth Recommendation</span>
                        </div>
                        <h4 className="text-white font-bold mb-2">Development Area: Rapid Prototyping</h4>
                        <p className="text-sm text-[#94A3B8] leading-relaxed">
                          While detail-oriented, Alex occasionally over-indexes on edge cases during early-stage ideation. Focusing on 'Lean' methodologies could further improve initial velocity.
                        </p>
                      </div>

                      <blockquote className="border-l-2 border-white/10 pl-8 py-2 italic text-xl text-white/60">
                        "Alex is a heavy-weight technical leader who thrives in high-complexity environments where precision and trust are paramount."
                        <footer className="mt-4 text-xs font-bold uppercase tracking-widest not-italic text-[#6366f1]">
                          — HireSignal Core Engine V4.2
                        </footer>
                      </blockquote>
                    </div>
                  </Card>
                </TabsContent>
                
                <TabsContent value="skill-matrix" className="mt-8">
                  <Card className="bg-[#0F172A] border-white/5 p-8 rounded-[2rem] h-[400px] flex items-center justify-center">
                    <div className="text-center space-y-4">
                      <BarChart3 size={48} className="mx-auto text-white/10" />
                      <p className="text-[#94A3B8]">Skill Distribution Visualization Engine Loading...</p>
                    </div>
                  </Card>
                </TabsContent>
              </Tabs>
            </section>
          </div>

          {/* Right Column: Benchmarks & CTAs */}
          <div className="col-span-12 lg:col-span-4 space-y-8">
            <section className="space-y-6">
              <h3 className="text-xs font-bold text-[#94A3B8] uppercase tracking-[0.2em]">Market Benchmarks</h3>
              
              <div className="space-y-4">
                <Card className="bg-[#0F172A] border-white/5 p-6 rounded-2xl">
                  <div className="flex items-center justify-between mb-4">
                    <span className="text-sm font-medium text-[#94A3B8]">vs FAANG Average</span>
                    <span className="text-sm font-bold text-[#10b981]">+18%</span>
                  </div>
                  <div className="h-2 w-full bg-white/5 rounded-full overflow-hidden">
                    <div className="h-full bg-[#10b981] w-[88%]" />
                  </div>
                </Card>

                <Card className="bg-[#0F172A] border-white/5 p-6 rounded-2xl">
                  <div className="flex items-center justify-between mb-4">
                    <span className="text-sm font-medium text-[#94A3B8]">System Design</span>
                    <span className="text-sm font-bold text-[#38bdf8]">Top 5%</span>
                  </div>
                  <div className="h-2 w-full bg-white/5 rounded-full overflow-hidden">
                    <div className="h-full bg-[#38bdf8] w-[95%]" />
                  </div>
                </Card>
                
                <Card className="bg-[#0F172A] border-white/5 p-6 rounded-2xl">
                  <div className="flex items-center justify-between mb-4">
                    <span className="text-sm font-medium text-[#94A3B8]">Latency Optimization</span>
                    <span className="text-sm font-bold text-[#6366f1]">Top 1%</span>
                  </div>
                  <div className="h-2 w-full bg-white/5 rounded-full overflow-hidden">
                    <div className="h-full bg-[#6366f1] w-[99%]" />
                  </div>
                </Card>
              </div>
            </section>

            <section className="p-8 rounded-[2rem] bg-indigo-500 text-white space-y-6 relative overflow-hidden group">
              <div className="absolute -top-10 -right-10 w-40 h-40 bg-white/10 blur-3xl rounded-full group-hover:scale-150 transition-transform duration-700" />
              <h3 className="text-2xl font-bold leading-tight">Ready for the Market?</h3>
              <p className="text-indigo-100 text-sm leading-relaxed">
                Your assessment results are valid for 180 days. Publish your Skill Passport to get direct visibility with verified recruiters.
              </p>
              <Button className="w-full bg-white text-[#6366f1] hover:bg-white/90 rounded-xl font-bold h-12 shadow-xl shadow-indigo-900/20">
                Go Public
                <ChevronRight className="ml-2 h-4 w-4" />
              </Button>
            </section>

            <section className="p-8 rounded-[2rem] border border-dashed border-white/10 flex flex-col items-center text-center gap-4">
              <div className="h-12 w-12 rounded-full bg-white/5 flex items-center justify-center text-white/20">
                <Target size={24} />
              </div>
              <div>
                <h4 className="text-white font-bold">Targeted Opportunities</h4>
                <p className="text-xs text-[#94A3B8]">12 companies are looking for candidates with your specific score in System Design.</p>
              </div>
            </section>
          </div>

        </div>
      </main>

      {/* Persistent AI Assistant */}
      <motion.div 
        drag
        whileHover={{ scale: 1.05 }}
        className="fixed bottom-8 right-8 z-[100] w-14 h-14 rounded-full bg-gradient-to-br from-[#6366f1] to-[#38bdf8] shadow-2xl flex items-center justify-center cursor-pointer group"
      >
        <div className="absolute -top-10 right-0 bg-white text-[#020617] text-[10px] font-bold px-3 py-1.5 rounded-lg opacity-0 group-hover:opacity-100 transition-opacity whitespace-nowrap pointer-events-none shadow-2xl">
          Ask AI about your score
        </div>
        <Brain size={24} className="text-white" />
        <div className="absolute inset-0 rounded-full border border-white/20 animate-pulse" />
      </motion.div>

    </div>
  );
}
