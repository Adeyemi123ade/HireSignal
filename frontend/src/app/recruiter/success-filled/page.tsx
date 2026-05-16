"use client";

import * as React from "react";
import Link from "next/link";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { 
  Zap, 
  PartyPopper, 
  ShieldCheck, 
  TrendingUp, 
  ArrowLeft, 
  CheckCircle2, 
  Clock, 
  UserCheck, 
  FileText, 
  Activity,
  ArrowRight,
  Sparkles,
  Archive,
  BarChart3
} from "lucide-react";
import { motion } from "framer-motion";
import { cn } from "@/lib/utils";

export default function RecruiterSuccessPage() {
  return (
    <div className="min-h-screen bg-[#020617] text-[#dce1fb] font-sans selection:bg-indigo-500/30 overflow-x-hidden flex flex-col items-center justify-center px-6 relative">
      
      {/* Background Flourish */}
      <div className="absolute inset-0 overflow-hidden pointer-events-none">
        <div className="absolute top-[-10%] right-[-10%] w-[50%] h-[50%] bg-[#6366f1]/10 blur-[120px] rounded-full" />
        <div className="absolute bottom-[-10%] left-[-10%] w-[50%] h-[50%] bg-[#10b981]/5 blur-[120px] rounded-full" />
      </div>

      <motion.div 
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.8 }}
        className="max-w-4xl w-full space-y-12 relative z-10"
      >
        
        {/* Success Header */}
        <div className="text-center space-y-6">
          <motion.div 
            initial={{ scale: 0 }}
            animate={{ scale: 1 }}
            transition={{ delay: 0.3, type: "spring" }}
            className="h-20 w-20 rounded-3xl bg-[#10b981] flex items-center justify-center text-[#0F172A] mx-auto shadow-2xl shadow-emerald-500/20"
          >
            <PartyPopper size={40} />
          </motion.div>
          <div className="space-y-2">
            <h1 className="text-5xl font-bold text-white tracking-tighter">Position Filled!</h1>
            <p className="text-xl text-[#94A3B8]">Senior Full-Stack Engineer role successfully closed.</p>
          </div>
        </div>

        {/* Primary Success Card */}
        <Card className="bg-[#0F172A] border-white/5 p-12 rounded-[3rem] shadow-2xl relative overflow-hidden group">
          <div className="absolute top-0 right-0 p-12 opacity-5">
            <CheckCircle2 size={120} />
          </div>
          
          <div className="grid lg:grid-cols-2 gap-12 items-center relative z-10">
            <div className="space-y-8">
              <div className="space-y-4">
                <div className="flex items-center gap-4">
                  <div className="h-16 w-16 rounded-2xl bg-indigo-500 flex items-center justify-center text-white text-xl font-black">
                    OA
                  </div>
                  <div>
                    <h3 className="text-2xl font-bold text-white">Okichukwu Amadi</h3>
                    <p className="text-[#6366f1] font-medium">Senior Systems Architect</p>
                  </div>
                </div>
                <p className="text-[#94A3B8] leading-relaxed">
                  Okichukwu has officially accepted the offer and is cleared for onboarding. Verification status is **100% complete**.
                </p>
              </div>

              <div className="p-6 rounded-2xl bg-white/[0.02] border border-white/5 space-y-4">
                <div className="flex items-center gap-3 text-[#10b981]">
                  <Sparkles size={18} />
                  <p className="text-xs font-bold uppercase tracking-widest">Onboarding Triggered</p>
                </div>
                <p className="text-[11px] text-[#94A3B8] leading-relaxed">
                  Onboarding documentation has been automatically generated and sent to the **Talent Operations** team.
                </p>
              </div>
            </div>

            <div className="grid grid-cols-1 gap-6">
              {[
                { label: "Time to Hire", value: "14.8 Days", sub: "Optimal Efficiency", icon: Clock, color: "text-[#38bdf8]" },
                { label: "AI Fit Score", value: "98%", sub: "High Parity", icon: Brain, color: "text-[#6366f1]" },
                { label: "Verification", value: "Verified", sub: "ID: SH-9928-XZ", icon: ShieldCheck, color: "text-[#10b981]" }
              ].map((stat, i) => (
                <div key={i} className="flex items-center justify-between p-6 rounded-2xl bg-white/5 border border-white/5 group hover:bg-white/10 transition-all">
                  <div className="flex items-center gap-4">
                    <div className={cn("h-10 w-10 rounded-xl bg-white/5 flex items-center justify-center", stat.color)}>
                      <stat.icon size={20} />
                    </div>
                    <div className="space-y-0.5">
                      <p className="text-[10px] font-bold text-[#94A3B8] uppercase tracking-widest">{stat.label}</p>
                      <p className="text-xs font-bold text-white/60">{stat.sub}</p>
                    </div>
                  </div>
                  <div className="text-2xl font-black text-white">{stat.value}</div>
                </div>
              ))}
            </div>
          </div>
        </Card>

        {/* Action Controls */}
        <div className="flex flex-col md:flex-row items-center justify-center gap-6">
          <Link href="/recruiter/dashboard">
            <Button variant="ghost" className="h-14 px-8 text-[#94A3B8] hover:text-white hover:bg-white/5 rounded-2xl font-bold group">
              <ArrowLeft className="mr-2 h-4 w-4 group-hover:-translate-x-1 transition-transform" />
              Back to Dashboard
            </Button>
          </Link>
          <Button className="h-14 px-10 bg-white/5 hover:bg-white/10 text-white border border-white/10 rounded-2xl font-bold gap-2">
            <Archive size={18} />
            Archive Pipeline
          </Button>
          <Button className="h-14 px-10 bg-[#6366f1] hover:bg-[#4f46e5] text-white rounded-2xl font-bold shadow-xl shadow-indigo-500/20 gap-2">
            View Onboarding
            <ArrowRight size={18} />
          </Button>
        </div>

        {/* Efficiency Benchmarking */}
        <div className="flex items-center justify-center gap-8 py-8 border-t border-white/5">
          <div className="flex items-center gap-3">
            <BarChart3 size={20} className="text-[#6366f1]" />
            <span className="text-sm text-[#94A3B8]">HireSignal ROI: <span className="text-white font-bold">$12,400 saved</span> in recruitment costs.</span>
          </div>
          <div className="h-4 w-[1px] bg-white/10" />
          <div className="flex items-center gap-3">
            <Activity size={20} className="text-[#10b981]" />
            <span className="text-sm text-[#94A3B8]">Pipeline Velocity: <span className="text-white font-bold">4.2x faster</span> than sector average.</span>
          </div>
        </div>

      </motion.div>

    </div>
  );
}

import { Brain } from "lucide-react";
