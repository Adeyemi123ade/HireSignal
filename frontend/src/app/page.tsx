"use client";

import * as React from "react";
import Link from "next/link";
import { Button } from "@/components/ui/button";
import { 
  Zap, 
  ShieldCheck, 
  BarChart3, 
  ChevronRight, 
  Play, 
  Search, 
  Fingerprint, 
  Cpu, 
  Lock,
  MessageSquare,
  Move
} from "lucide-react";
import { cn } from "@/lib/utils";
import { motion, useDragControls } from "framer-motion";

export default function LandingPage() {
  const dragControls = useDragControls();

  return (
    <div className="flex flex-col min-h-screen bg-[#020617] text-[#dce1fb] selection:bg-indigo-500/30 overflow-x-hidden">
      
      {/* Navigation */}
      <header className="h-20 flex items-center justify-between px-6 md:px-12 border-b border-white/5 backdrop-blur-xl sticky top-0 z-50">
        <div className="flex items-center gap-2">
          <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-[#6366f1] text-white shadow-[0_0_20px_rgba(99,102,241,0.3)]">
            <Zap size={24} fill="currentColor" />
          </div>
          <span className="text-2xl font-bold tracking-tighter text-white font-sans">
            SkillPass
          </span>
        </div>
        
        <nav className="hidden md:flex items-center gap-10">
          <Link href="/" className="text-sm font-medium text-[#94A3B8] hover:text-[#6366f1] transition-colors">Home</Link>
          <Link href="/solutions" className="text-sm font-medium text-[#94A3B8] hover:text-[#6366f1] transition-colors">Solutions</Link>
          <Link href="/talent" className="text-sm font-medium text-[#94A3B8] hover:text-[#6366f1] transition-colors">Talent</Link>
          <Link href="/pricing" className="text-sm font-medium text-[#94A3B8] hover:text-[#6366f1] transition-colors">Pricing</Link>
          <div className="h-4 w-[1px] bg-white/10" />
          <Button variant="ghost" className="text-[#94A3B8] hover:text-white" asChild>
            <Link href="/login">Log in</Link>
          </Button>
          <Button className="bg-[#6366f1] hover:bg-[#4f46e5] text-white px-6 rounded-full shadow-[0_0_15px_rgba(99,102,241,0.4)]" asChild>
            <Link href="/register">Get Started</Link>
          </Button>
        </nav>

        <Button variant="ghost" size="icon" className="md:hidden text-white">
          <Search size={24} />
        </Button>
      </header>

      <main className="flex-1">
        {/* Hero Section */}
        <section className="relative pt-24 pb-32 px-6 overflow-hidden">
          {/* Background Glows */}
          <div className="absolute top-0 left-1/2 -translate-x-1/2 w-full max-w-7xl h-full pointer-events-none opacity-20">
            <div className="absolute top-0 left-0 w-[500px] h-[500px] bg-indigo-500 rounded-full blur-[120px] -translate-x-1/2 -translate-y-1/2" />
            <div className="absolute top-1/2 right-0 w-[400px] h-[400px] bg-sky-500 rounded-full blur-[120px] translate-x-1/2 translate-y-1/2" />
          </div>

          <div className="max-w-6xl mx-auto flex flex-col items-center text-center">
            <motion.div 
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              className="inline-flex items-center gap-2 px-4 py-1.5 rounded-full bg-indigo-500/10 border border-indigo-500/20 text-[#6366f1] text-[10px] font-bold uppercase tracking-[0.2em] mb-10"
            >
              <ShieldCheck size={14} className="animate-pulse" />
              AI-Powered Trust Intelligence
            </motion.div>

            <motion.h1 
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: 0.1 }}
              className="text-6xl md:text-8xl font-bold tracking-tighter text-white mb-8 max-w-4xl leading-[0.95]"
            >
              The gold standard in <br />
              <span className="text-transparent bg-clip-text bg-gradient-to-r from-[#6366f1] via-[#38bdf8] to-[#10b981]">
                Verified Hiring.
              </span>
            </motion.h1>

            <motion.p 
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: 0.2 }}
              className="text-xl text-[#94A3B8] mb-12 max-w-2xl leading-relaxed"
            >
              SkillPass is the high-trust verification platform where candidates prove their skills through AI-audited assessments, and recruiters find elite talent backed by immutable data.
            </motion.p>

            <motion.div 
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: 0.3 }}
              className="flex flex-col sm:flex-row gap-5"
            >
              <Button size="lg" className="h-14 px-10 text-base bg-[#6366f1] hover:bg-[#4f46e5] text-white rounded-full shadow-[0_10px_30px_rgba(99,102,241,0.4)] transition-all hover:scale-105" asChild>
                <Link href="/login?role=recruiter">
                  For Recruiters
                  <ChevronRight className="ml-2 h-5 w-5" />
                </Link>
              </Button>
              <Button size="lg" variant="outline" className="h-14 px-10 text-base border-white/10 bg-white/5 hover:bg-white/10 text-white rounded-full backdrop-blur-sm" asChild>
                <Link href="/login?role=candidate">
                  For Candidates
                </Link>
              </Button>
            </motion.div>
          </div>

        {/* Hero Visual - Dashboard Preview */}
        <motion.div 
          initial={{ opacity: 0, scale: 0.9, y: 40 }}
          animate={{ opacity: 1, scale: 1, y: 0 }}
          transition={{ delay: 0.5, duration: 0.8 }}
          className="mt-24 max-w-7xl mx-auto px-4"
        >
          <div className="relative rounded-[2.5rem] border border-white/10 bg-[#0F172A]/40 backdrop-blur-3xl overflow-hidden shadow-[0_40px_100px_rgba(0,0,0,0.5)] group">
            {/* Fake Dashboard Header */}
            <div className="h-14 border-b border-white/5 flex items-center px-6 justify-between">
              <div className="flex gap-2">
                <div className="w-3 h-3 rounded-full bg-rose-500/40" />
                <div className="w-3 h-3 rounded-full bg-amber-500/40" />
                <div className="w-3 h-3 rounded-full bg-emerald-500/40" />
              </div>
              <div className="text-[10px] font-black font-mono text-[#6366f1] uppercase tracking-[0.3em]">
                Live Signal Feed // Core-Protocol-v4.2
              </div>
              <div className="flex gap-4">
                <div className="h-4 w-4 rounded bg-white/5" />
                <div className="h-4 w-4 rounded bg-white/5" />
              </div>
            </div>
            
            {/* Dashboard Content Mockup */}
            <div className="p-10 lg:p-16 grid grid-cols-1 md:grid-cols-12 gap-12">
              <div className="md:col-span-8 space-y-8">
                <div className="aspect-video rounded-3xl bg-gradient-to-br from-indigo-500/20 to-sky-500/10 border border-white/5 flex items-center justify-center relative overflow-hidden group">
                   <div className="absolute inset-0 bg-[url('https://images.unsplash.com/photo-1550751827-4bd374c3f58b?auto=format&fit=crop&q=80&w=2070')] opacity-20 grayscale group-hover:scale-110 transition-transform duration-1000" />
                   <div className="relative z-10 h-24 w-24 rounded-full bg-white text-[#6366f1] flex items-center justify-center shadow-2xl scale-90 group-hover:scale-100 transition-transform duration-500">
                     <Play size={40} fill="currentColor" className="ml-1" />
                   </div>
                   <div className="absolute top-6 right-6 px-3 py-1 rounded-full bg-[#10b981]/20 border border-[#10b981]/30 text-[#10b981] text-[10px] font-bold uppercase tracking-widest">
                     Verified Session
                   </div>
                </div>
                <div className="grid grid-cols-3 gap-6">
                  {[
                    { label: "Trust Score", val: "98.2", color: "text-[#6366f1]" },
                    { label: "Integrity", val: "High", color: "text-[#10b981]" },
                    { label: "Competency", val: "L7", color: "text-[#38bdf8]" }
                  ].map((m, i) => (
                    <div key={i} className="p-6 rounded-2xl bg-white/[0.02] border border-white/5 space-y-1">
                      <div className="text-[9px] font-bold text-[#94A3B8] uppercase tracking-[0.2em]">{m.label}</div>
                      <div className={cn("text-2xl font-black", m.color)}>{m.val}</div>
                    </div>
                  ))}
                </div>
              </div>
              <div className="md:col-span-4 space-y-8">
                <div className="p-8 rounded-3xl bg-white/[0.03] border border-white/10 space-y-6">
                   <div className="h-12 w-12 rounded-2xl bg-indigo-500/20 flex items-center justify-center text-[#6366f1]">
                     <Fingerprint size={28} />
                   </div>
                   <div className="space-y-2">
                     <h4 className="text-lg font-bold text-white">Candidate Audit</h4>
                     <p className="text-xs text-[#94A3B8] leading-relaxed">
                       Real-time biometric verification and behavioral analysis powered by SignalAI.
                     </p>
                   </div>
                   <div className="pt-4 space-y-4">
                     {[85, 92, 78].map((w, i) => (
                       <div key={i} className="h-1.5 w-full bg-white/5 rounded-full overflow-hidden">
                         <motion.div 
                           initial={{ width: 0 }}
                           whileInView={{ width: `${w}%` }}
                           className="h-full bg-indigo-500" 
                         />
                       </div>
                     ))}
                   </div>
                </div>
              </div>
            </div>
          </div>
        </motion.div>
      </section>
    </main>

        {/* AI Insights Section */}
        <section className="py-32 px-6 bg-white/[0.02]">
          <div className="max-w-6xl mx-auto grid md:grid-cols-2 gap-24 items-center">
            <div className="space-y-8">
              <div className="inline-flex items-center gap-2 px-3 py-1 rounded-lg bg-sky-500/10 border border-sky-500/20 text-[#38bdf8] text-[10px] font-bold uppercase tracking-widest">
                <Cpu size={14} />
                AI Insights
              </div>
              <h2 className="text-4xl md:text-6xl font-bold tracking-tighter text-white leading-tight">
                Watch code evolve in real-time.
              </h2>
              <p className="text-lg text-[#94A3B8] leading-relaxed">
                Our proprietary "Playback Engine" lets recruiters see how a developer solves a problem, not just the final result. Identify architectural foresight and debugging patterns instantly.
              </p>
              <div className="grid grid-cols-2 gap-8 pt-8">
                <div className="space-y-2">
                  <div className="text-2xl font-bold text-white">Zero Trust</div>
                  <div className="text-sm text-[#94A3B8]">Automated KYC and technical background checks integrated directly.</div>
                </div>
                <div className="space-y-2">
                  <div className="text-2xl font-bold text-white">Smart Ranking</div>
                  <div className="text-sm text-[#94A3B8]">AI clusters candidates by skill density, not generic keywords.</div>
                </div>
              </div>
            </div>
            <div className="relative">
              <div className="absolute inset-0 bg-[#6366f1]/20 blur-[100px] rounded-full" />
              <div className="relative aspect-square rounded-3xl border border-white/10 bg-[#0F172A] p-4 flex items-center justify-center">
                <BarChart3 size={120} className="text-[#6366f1] opacity-20" />
                <div className="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-full h-full flex items-center justify-center">
                  <div className="w-64 h-64 border border-white/5 rounded-full animate-ping opacity-20" />
                </div>
              </div>
            </div>
          </div>
        </section>

        {/* CTA Section */}
        <section className="py-32 px-6">
          <div className="max-w-5xl mx-auto rounded-[3rem] bg-gradient-to-br from-[#6366f1] to-[#4f46e5] p-12 md:p-24 text-center space-y-10 relative overflow-hidden">
            <div className="absolute top-0 right-0 w-96 h-96 bg-white/10 blur-[80px] rounded-full -translate-y-1/2 translate-x-1/2" />
            <h2 className="text-5xl md:text-7xl font-bold tracking-tighter text-white max-w-3xl mx-auto leading-none">
              Ready to access the Signal talent pool?
            </h2>
            <div className="flex flex-col sm:flex-row gap-4 justify-center">
              <Button size="lg" className="h-16 px-12 text-lg bg-white text-[#6366f1] hover:bg-white/90 rounded-full font-bold shadow-2xl">
                Get Started Now
              </Button>
              <Button size="lg" variant="outline" className="h-16 px-12 text-lg border-white/20 text-white hover:bg-white/10 rounded-full font-bold">
                Talk to Sales
              </Button>
            </div>
            <div className="text-[10px] font-bold text-white/50 uppercase tracking-[0.3em]">
              Powering verification at world-class teams
            </div>
          </div>
        </section>

      {/* Footer */}
      <footer className="py-24 border-t border-white/5 px-6 md:px-12 bg-black/20 backdrop-blur-md">
        <div className="max-w-7xl mx-auto grid grid-cols-2 md:grid-cols-4 gap-12">
          <div className="col-span-2 space-y-6">
            <div className="flex items-center gap-2">
              <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-[#6366f1] text-white shadow-[0_0_15px_rgba(99,102,241,0.5)]">
                <Zap size={20} fill="currentColor" />
              </div>
              <span className="text-xl font-bold tracking-tighter text-white">SkillPass</span>
            </div>
            <p className="text-sm text-[#94A3B8] max-w-sm leading-relaxed">
              Establishing the global standard for professional competency and trust in the AI era.
            </p>
          </div>
          <div className="space-y-6">
            <h4 className="text-[10px] font-black text-white uppercase tracking-[0.3em]">For Candidates</h4>
            <nav className="flex flex-col gap-4">
              <Link href="#" className="text-sm text-[#94A3B8] hover:text-[#6366f1] transition-colors">Free Assessments</Link>
              <Link href="#" className="text-sm text-[#94A3B8] hover:text-[#6366f1] transition-colors">Trust Level Guide</Link>
              <Link href="#" className="text-sm text-[#94A3B8] hover:text-[#6366f1] transition-colors">Success Stories</Link>
            </nav>
          </div>
          <div className="space-y-6">
            <h4 className="text-[10px] font-black text-white uppercase tracking-[0.3em]">For Recruiters</h4>
            <nav className="flex flex-col gap-4">
              <Link href="#" className="text-sm text-[#94A3B8] hover:text-[#6366f1] transition-colors">Pipeline Management</Link>
              <Link href="#" className="text-sm text-[#94A3B8] hover:text-[#6366f1] transition-colors">Intelligence Dash</Link>
              <Link href="#" className="text-sm text-[#94A3B8] hover:text-[#6366f1] transition-colors">Enterprise Pricing</Link>
            </nav>
          </div>
        </div>
        <div className="max-w-7xl mx-auto mt-24 pt-12 border-t border-white/5 flex flex-col md:flex-row justify-between items-center gap-8">
          <p className="text-[11px] text-[#94A3B8] font-medium">
            © 2024 SkillPass AI. Engineering Trust.
          </p>
          <div className="flex gap-10">
            <Link href="#" className="text-[11px] text-[#94A3B8] hover:text-[#6366f1] transition-colors font-medium">Privacy</Link>
            <Link href="#" className="text-[11px] text-[#94A3B8] hover:text-[#6366f1] transition-colors font-medium">Ethics</Link>
            <Link href="#" className="text-[11px] text-[#94A3B8] hover:text-[#6366f1] transition-colors font-medium">Terms</Link>
          </div>
        </div>
      </footer>
    </div>
  );
}
