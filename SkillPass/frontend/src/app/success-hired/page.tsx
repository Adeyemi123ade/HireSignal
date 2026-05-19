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
  ChevronRight, 
  ArrowLeft,
  Building2,
  Lock,
  MessageSquare,
  Sparkles
} from "lucide-react";
import { motion } from "framer-motion";
import { cn } from "@/lib/utils";

export default function SuccessHiredPage() {
  return (
    <div className="min-h-screen bg-[#020617] text-[#dce1fb] font-sans selection:bg-indigo-500/30 overflow-hidden flex flex-col items-center justify-center relative px-6">
      
      {/* Celebratory Background Elements */}
      <div className="absolute inset-0 overflow-hidden pointer-events-none">
        <div className="absolute top-[-10%] left-[-10%] w-[40%] h-[40%] bg-indigo-500/10 blur-[120px] rounded-full animate-pulse" />
        <div className="absolute bottom-[-10%] right-[-10%] w-[40%] h-[40%] bg-sky-500/10 blur-[120px] rounded-full animate-pulse" />
      </div>

      {/* Main Success Container */}
      <motion.div 
        initial={{ opacity: 0, scale: 0.9, y: 20 }}
        animate={{ opacity: 1, scale: 1, y: 0 }}
        transition={{ duration: 0.8, ease: [0.16, 1, 0.3, 1] }}
        className="max-w-3xl w-full text-center space-y-12 relative z-10"
      >
        
        {/* Animated Icon */}
        <div className="flex justify-center">
          <motion.div 
            initial={{ rotate: -15, scale: 0 }}
            animate={{ rotate: 0, scale: 1 }}
            transition={{ delay: 0.3, type: "spring", stiffness: 200, damping: 20 }}
            className="h-24 w-24 rounded-3xl bg-gradient-to-br from-[#6366f1] to-[#38bdf8] flex items-center justify-center text-white shadow-[0_20px_50px_rgba(99,102,241,0.3)]"
          >
            <PartyPopper size={48} />
          </motion.div>
        </div>

        {/* Celebration Text */}
        <div className="space-y-4">
          <motion.h1 
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.5 }}
            className="text-5xl md:text-7xl font-black text-white tracking-tighter"
          >
            Congratulations, <span className="text-[#6366f1]">Sultan!</span>
          </motion.h1>
          <motion.div 
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            transition={{ delay: 0.7 }}
            className="flex flex-col md:flex-row items-center justify-center gap-4 text-xl md:text-2xl font-medium text-[#94A3B8]"
          >
            <span className="flex items-center gap-2 text-white">
              <Building2 size={24} className="text-[#6366f1]" />
              OmniCloud
            </span>
            <span className="hidden md:inline">•</span>
            <span>Senior Systems Architect</span>
          </motion.div>
        </div>

        {/* Verification Card */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.9 }}
        >
          <Card className="bg-[#0F172A] border-white/5 p-10 rounded-[2.5rem] shadow-2xl relative overflow-hidden group">
            <div className="absolute top-0 right-0 p-8 opacity-5">
              <Zap size={120} className="text-white" />
            </div>
            
            <div className="grid md:grid-cols-2 gap-10">
              <div className="text-left space-y-6">
                <div className="space-y-2">
                  <h3 className="text-sm font-black uppercase tracking-[0.2em] text-[#6366f1]">Skill Passport Verified</h3>
                  <p className="text-sm text-[#94A3B8] leading-relaxed">
                    Your professional credential has been digitally signed and updated. This placement is now a permanent part of your blockchain-verified career history.
                  </p>
                </div>
                <div className="p-4 rounded-xl bg-white/[0.02] border border-white/5 space-y-2">
                  <div className="flex items-center gap-2 text-[10px] font-bold uppercase tracking-widest text-white/40">
                    <Lock size={12} />
                    Verification Hash
                  </div>
                  <div className="text-xs font-mono text-[#38bdf8] break-all uppercase tracking-tighter">
                    0x884E8D7F9B2C4E1A9D3B5F7A0C1E3F92A
                  </div>
                </div>
              </div>

              <div className="bg-gradient-to-br from-[#6366f1]/10 to-transparent rounded-3xl p-8 flex flex-col items-center justify-center text-center space-y-4 border border-[#6366f1]/20">
                <div className="h-16 w-16 rounded-full bg-[#10b981]/10 flex items-center justify-center text-[#10b981]">
                  <TrendingUp size={32} />
                </div>
                <div className="space-y-1">
                  <div className="text-3xl font-black text-white">Gold Tier</div>
                  <div className="text-sm font-bold text-[#10b981] uppercase tracking-widest">+120 Trust Points</div>
                </div>
                <p className="text-[10px] text-[#94A3B8] uppercase tracking-[0.2em]">Platform Authority Level Up</p>
              </div>
            </div>
          </Card>
        </motion.div>

        {/* AI Assistant Callout */}
        <motion.div 
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          transition={{ delay: 1.1 }}
          className="flex flex-col items-center gap-6"
        >
          <div className="flex items-center gap-4 bg-white/5 border border-white/10 px-6 py-4 rounded-2xl max-w-lg">
            <div className="h-10 w-10 rounded-full bg-gradient-to-br from-[#6366f1] to-[#38bdf8] flex items-center justify-center text-white shrink-0">
              <Sparkles size={20} />
            </div>
            <p className="text-sm text-left text-white/80 italic leading-relaxed">
              "Sultan, I've prepared your **OmniCloud onboarding checklist**. Ready to review your environment access protocols?"
            </p>
          </div>
          
          <div className="flex flex-col sm:flex-row items-center gap-4 w-full justify-center">
            <Link href="/dashboard" className="w-full sm:w-auto">
              <Button variant="ghost" className="w-full h-14 px-8 text-[#94A3B8] hover:text-white hover:bg-white/5 rounded-2xl font-bold group">
                <ArrowLeft className="mr-2 h-4 w-4 group-hover:-translate-x-1 transition-transform" />
                Back to Dashboard
              </Button>
            </Link>
            <Button className="w-full sm:w-auto h-14 px-12 bg-[#6366f1] hover:bg-[#4f46e5] text-white rounded-2xl font-bold shadow-xl shadow-indigo-500/20 group">
              Start Onboarding
              <ChevronRight className="ml-2 h-4 w-4 group-hover:translate-x-1 transition-transform" />
            </Button>
          </div>
        </motion.div>

      </motion.div>

      {/* Decorative Confetti Placeholder */}
      <div className="absolute top-0 left-0 w-full h-full pointer-events-none opacity-20">
        <div className="absolute top-1/4 left-1/4 w-2 h-2 bg-[#6366f1] rounded-full animate-bounce" style={{ animationDelay: "0.1s" }} />
        <div className="absolute top-1/3 right-1/3 w-3 h-3 bg-[#38bdf8] rounded-full animate-bounce" style={{ animationDelay: "0.3s" }} />
        <div className="absolute bottom-1/4 left-1/2 w-2 h-2 bg-[#10b981] rounded-full animate-bounce" style={{ animationDelay: "0.5s" }} />
        <div className="absolute top-1/2 right-1/4 w-2 h-2 bg-amber-500 rounded-full animate-bounce" style={{ animationDelay: "0.2s" }} />
      </div>

    </div>
  );
}
