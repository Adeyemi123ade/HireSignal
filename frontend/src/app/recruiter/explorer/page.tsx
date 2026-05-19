"use client";

import React from "react";
import { Sidebar } from "@/components/layout/sidebar";
import { Search, Filter, Users, ShieldCheck, Zap } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";

export default function TalentExplorerPage() {
  return (
    <div className="p-10">
      <div className="max-w-7xl mx-auto space-y-10">
          <header className="flex items-center justify-between">
            <div className="space-y-1">
              <h1 className="text-4xl font-black tracking-tight">Talent Explorer</h1>
              <p className="text-sm text-[#94A3B8] font-medium">Discover verified talent with high competency scores.</p>
            </div>
            <Button className="bg-[#6366f1] hover:bg-[#4f46e5] text-white rounded-xl">
              Advanced Filters
              <Filter size={18} className="ml-2" />
            </Button>
          </header>

          <div className="relative">
            <Search className="absolute left-4 top-1/2 -translate-y-1/2 text-[#94A3B8]" size={20} />
            <input 
              type="text" 
              placeholder="Search by skill, role, or trust level..." 
              className="w-full bg-[#0F172A] border border-white/5 rounded-2xl py-4 pl-12 pr-6 text-white focus:outline-none focus:border-[#6366f1] transition-all"
            />
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {[1, 2, 3, 4, 5, 6].map((i) => (
              <Card key={i} className="bg-[#0F172A] border-white/5 p-6 rounded-[2rem] space-y-6 group hover:border-[#6366f1]/30 transition-all">
                <div className="flex items-center justify-between">
                  <div className="h-14 w-14 rounded-full bg-indigo-500/10 flex items-center justify-center text-[#6366f1] font-bold text-xl">
                    J{i}
                  </div>
                  <Badge className="bg-[#10b981]/10 text-[#10b981] border-[#10b981]/20">Platinum Verified</Badge>
                </div>
                <div className="space-y-1">
                  <h3 className="text-xl font-bold">John Doe {i}</h3>
                  <p className="text-sm text-[#94A3B8]">Senior Full-Stack Engineer</p>
                </div>
                <div className="flex items-center gap-4 py-2 border-y border-white/5">
                  <div className="flex-1 space-y-1">
                    <div className="text-xs font-bold text-[#94A3B8] uppercase">Trust Score</div>
                    <div className="text-lg font-black text-[#6366f1]">9{i}.2</div>
                  </div>
                  <div className="flex-1 space-y-1">
                    <div className="text-xs font-bold text-[#94A3B8] uppercase">Integrity</div>
                    <div className="text-lg font-black text-[#10b981]">High</div>
                  </div>
                </div>
                <Button className="w-full h-12 bg-white/5 hover:bg-white/10 text-white rounded-xl font-bold">
                  View Full Profile
                </Button>
              </Card>
            ))}
          </div>
        </div>
    </div>
  );
}
