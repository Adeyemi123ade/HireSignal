"use client";

import React from "react";
import Link from "next/link";
import DashboardLayout from "@/components/layout/dashboard-layout";
import { Search, Filter, ShieldCheck, Zap, ChevronRight, Clock, Brain, Code } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";

const assessments = [
  { 
    id: "fs-001", 
    title: "Full-Stack System Architecture", 
    duration: "60 min", 
    difficulty: "Expert", 
    skills: ["React", "Node.js", "System Design"],
    type: "Technical Scenario"
  },
  { 
    id: "fe-001", 
    title: "Advanced React Patterns", 
    duration: "45 min", 
    difficulty: "Intermediate", 
    skills: ["React", "TypeScript", "Performance"],
    type: "Code Implementation"
  },
  { 
    id: "be-001", 
    title: "Scalable Microservices", 
    duration: "90 min", 
    difficulty: "Advanced", 
    skills: ["Go", "Kubernetes", "Redis"],
    type: "Architecture Audit"
  }
];

export default function AssessmentsPage() {
  return (
    <DashboardLayout>
      <div className="space-y-10">
        <header className="flex flex-col md:flex-row items-start md:items-center justify-between gap-6">
          <div className="space-y-1">
            <h1 className="text-3xl font-black text-white tracking-tight">Available Assessments</h1>
            <p className="text-sm text-[#94A3B8] font-medium">Verify your skills and boost your Trust Score.</p>
          </div>
          <div className="relative w-full md:w-72">
            <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-white/20" size={18} />
            <input 
              type="text" 
              placeholder="Search skills..." 
              className="w-full bg-white/5 border border-white/5 rounded-xl py-2 pl-10 pr-4 text-sm text-white focus:outline-none focus:border-[#6366f1] transition-colors"
            />
          </div>
        </header>

        <div className="grid gap-6">
          {assessments.map((a) => (
            <Card key={a.id} className="bg-[#0F172A] border-white/5 p-8 rounded-[2.5rem] group hover:border-[#6366f1]/30 transition-all">
              <div className="flex flex-col md:flex-row items-start md:items-center justify-between gap-8">
                <div className="flex items-center gap-6">
                  <div className="h-16 w-16 rounded-2xl bg-indigo-500/10 flex items-center justify-center text-[#6366f1] group-hover:scale-110 transition-transform">
                    {a.type.includes("Code") ? <Code size={32} /> : <Brain size={32} />}
                  </div>
                  <div className="space-y-2">
                    <div className="flex items-center gap-3">
                      <h3 className="text-xl font-bold text-white group-hover:text-[#6366f1] transition-colors">{a.title}</h3>
                      <Badge variant="outline" className="border-white/10 text-[#94A3B8] text-[10px] uppercase">{a.type}</Badge>
                    </div>
                    <div className="flex items-center gap-4 text-xs text-[#94A3B8] font-medium">
                      <span className="flex items-center gap-1">
                        <Clock size={14} />
                        {a.duration}
                      </span>
                      <span className="flex items-center gap-1">
                        <ShieldCheck size={14} />
                        {a.difficulty}
                      </span>
                      <div className="flex gap-2">
                        {a.skills.map(s => (
                          <span key={s} className="px-2 py-0.5 rounded-md bg-white/5 text-[10px]">{s}</span>
                        ))}
                      </div>
                    </div>
                  </div>
                </div>
                <Link href={`/assessments/${a.id}`} className="w-full md:w-auto">
                  <Button className="bg-white text-[#020617] hover:bg-white/90 rounded-xl px-8 h-12 font-bold w-full md:w-auto">
                    Start Assessment
                    <ChevronRight size={18} className="ml-2" />
                  </Button>
                </Link>
              </div>
            </Card>
          ))}
        </div>
      </div>
    </DashboardLayout>
  );
}
