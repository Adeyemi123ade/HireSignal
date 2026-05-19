"use client";

import React from "react";
import { useParams } from "next/navigation";
import { Sidebar } from "@/components/layout/sidebar";
import { Award, ShieldCheck, Zap, Globe, Share2, Download, ExternalLink, Network, Cpu } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { motion } from "framer-motion";

export default function SkillPassportPage() {
  const params = useParams();
  const userId = params.id;

  return (
    <div className="flex h-screen bg-[#020617] text-white">
      <main className="flex-1 overflow-y-auto p-10">
        <div className="max-w-5xl mx-auto space-y-12">
          {/* Header */}
          <header className="flex flex-col md:flex-row items-center justify-between gap-8">
            <div className="flex items-center gap-6">
              <div className="h-24 w-24 rounded-full bg-gradient-to-tr from-[#6366f1] to-[#38bdf8] flex items-center justify-center text-3xl font-black shadow-2xl">
                JD
              </div>
              <div className="space-y-2">
                <div className="flex items-center gap-3">
                  <h1 className="text-3xl font-black tracking-tight">John Doe</h1>
                  <Badge className="bg-[#10b981]/10 text-[#10b981] border-[#10b981]/20">Platinum Identity</Badge>
                </div>
                <p className="text-[#94A3B8] font-medium flex items-center gap-2">
                  <Globe size={14} />
                  San Francisco, CA • Verified SkillPass ID: {userId?.toString().substring(0, 8)}...
                </p>
              </div>
            </div>
            <div className="flex items-center gap-4">
              <Button variant="outline" className="border-white/10 bg-white/5 hover:bg-white/10 rounded-xl">
                <Share2 size={18} className="mr-2" />
                Share
              </Button>
              <Button className="bg-[#6366f1] hover:bg-[#4f46e5] text-white rounded-xl">
                <Download size={18} className="mr-2" />
                Download PDF
              </Button>
            </div>
          </header>

          {/* Trust Score & Velocity */}
          <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
             <Card className="bg-[#0F172A] border-white/5 p-8 rounded-[2.5rem] flex flex-col items-center text-center space-y-4">
                <div className="text-[10px] font-black text-[#94A3B8] uppercase tracking-[0.2em]">Aggregate Trust Score</div>
                <div className="text-6xl font-black text-white">98.4</div>
                <div className="text-xs font-bold text-[#10b981] uppercase">+4.2% Monthly Delta</div>
             </Card>
             <Card className="bg-[#0F172A] border-white/5 p-8 rounded-[2.5rem] flex flex-col items-center text-center space-y-4">
                <div className="text-[10px] font-black text-[#94A3B8] uppercase tracking-[0.2em]">Competency Level</div>
                <div className="text-6xl font-black text-[#38bdf8]">L8</div>
                <div className="text-xs font-bold text-[#38bdf8] uppercase">Distinguished Engineer</div>
             </Card>
             <Card className="bg-[#0F172A] border-white/5 p-8 rounded-[2.5rem] flex flex-col items-center text-center space-y-4">
                <div className="text-[10px] font-black text-[#94A3B8] uppercase tracking-[0.2em]">Verified Proofs</div>
                <div className="text-6xl font-black text-amber-500">24</div>
                <div className="text-xs font-bold text-amber-500 uppercase">Immutable Records</div>
             </Card>
          </div>

          {/* Skill Visualization */}
          <Card className="bg-[#0F172A] border-white/5 rounded-[3rem] p-12 overflow-hidden relative">
            <div className="absolute top-0 right-0 p-12 opacity-5">
              <Network size={200} />
            </div>
            <div className="relative space-y-10">
              <div className="flex items-center gap-3">
                <div className="h-10 w-10 rounded-xl bg-indigo-500/10 flex items-center justify-center text-[#6366f1]">
                  <Cpu size={24} />
                </div>
                <h2 className="text-2xl font-black tracking-tight">Competency Matrix</h2>
              </div>
              <div className="grid grid-cols-1 md:grid-cols-2 gap-12">
                {[
                  { label: "Systems Architecture", val: 94 },
                  { label: "Frontend Excellence", val: 88 },
                  { label: "Cloud Orchestration", val: 92 },
                  { label: "Team Leadership", val: 85 },
                ].map((s, i) => (
                  <div key={i} className="space-y-4">
                    <div className="flex items-center justify-between">
                      <span className="text-sm font-bold text-white">{s.label}</span>
                      <span className="text-xs font-black text-[#6366f1]">{s.val}% Verified</span>
                    </div>
                    <div className="h-2 w-full bg-white/5 rounded-full overflow-hidden">
                      <motion.div 
                        initial={{ width: 0 }}
                        animate={{ width: `${s.val}%` }}
                        className="h-full bg-gradient-to-r from-[#6366f1] to-[#38bdf8]" 
                      />
                    </div>
                  </div>
                ))}
              </div>
            </div>
          </Card>
        </div>
      </main>
    </div>
  );
}
