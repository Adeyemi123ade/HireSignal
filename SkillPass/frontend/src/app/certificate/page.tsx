"use client";

import React from "react";
import Link from "next/link";
import DashboardLayout from "@/components/layout/dashboard-layout";
import { Award, Search, Download, ExternalLink, ShieldCheck, Zap } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";

const certificates = [
  { 
    id: "cert-001", 
    title: "Senior System Architect", 
    issuer: "SkillPass Global", 
    date: "May 2024", 
    score: "98.4",
    status: "Verified"
  },
  { 
    id: "cert-002", 
    title: "Advanced React Developer", 
    issuer: "SkillPass Global", 
    date: "April 2024", 
    score: "95.2",
    status: "Verified"
  }
];

export default function CertificatesPage() {
  return (
    <DashboardLayout>
      <div className="space-y-10">
        <header className="flex flex-col md:flex-row items-start md:items-center justify-between gap-6">
          <div className="space-y-1">
            <h1 className="text-3xl font-black text-white tracking-tight">Your Certificates</h1>
            <p className="text-sm text-[#94A3B8] font-medium">Immutable proof of your professional competency.</p>
          </div>
          <Button className="bg-[#6366f1] hover:bg-[#4f46e5] text-white rounded-xl h-12 px-6 shadow-lg shadow-indigo-500/20 font-bold">
            Download All
          </Button>
        </header>

        <div className="grid gap-6 md:grid-cols-2">
          {certificates.map((c) => (
            <Card key={c.id} className="bg-[#0F172A] border-white/5 p-8 rounded-[2.5rem] group hover:border-[#6366f1]/30 transition-all relative overflow-hidden">
              <div className="absolute top-0 right-0 p-8 opacity-5 group-hover:opacity-10 transition-opacity">
                <Award size={120} />
              </div>
              <div className="space-y-6 relative">
                <div className="flex items-center justify-between">
                  <div className="h-12 w-12 rounded-xl bg-amber-500/10 flex items-center justify-center text-amber-500">
                    <Award size={28} />
                  </div>
                  <Badge className="bg-[#10b981]/10 text-[#10b981] border-[#10b981]/20">{c.status}</Badge>
                </div>
                <div className="space-y-1">
                  <h3 className="text-xl font-bold text-white group-hover:text-[#6366f1] transition-colors">{c.title}</h3>
                  <p className="text-xs text-[#94A3B8] font-medium">{c.issuer} • Issued {c.date}</p>
                </div>
                <div className="flex items-center justify-between pt-4">
                  <div className="space-y-0.5">
                    <div className="text-2xl font-black text-white">{c.score}</div>
                    <div className="text-[10px] font-bold text-[#94A3B8] uppercase tracking-widest">Trust Score</div>
                  </div>
                  <div className="flex gap-2">
                    <Button size="icon" variant="outline" className="border-white/10 bg-white/5 text-[#94A3B8] hover:text-white">
                      <Download size={18} />
                    </Button>
                    <Link href={`/certificate/${c.id}`}>
                      <Button size="icon" variant="outline" className="border-white/10 bg-white/5 text-[#94A3B8] hover:text-white">
                        <ExternalLink size={18} />
                      </Button>
                    </Link>
                  </div>
                </div>
              </div>
            </Card>
          ))}
          
          <Card className="bg-[#0F172A] border-2 border-dashed border-white/5 p-8 rounded-[2.5rem] flex flex-col items-center justify-center text-center space-y-4 group hover:border-white/10 transition-all min-h-[250px]">
             <div className="h-16 w-16 rounded-full bg-white/5 flex items-center justify-center text-[#94A3B8]">
                <Zap size={32} />
             </div>
             <div className="space-y-1">
                <p className="text-white font-bold">New Milestone Awaits</p>
                <p className="text-sm text-[#94A3B8]">Complete more assessments to unlock higher-tier certificates.</p>
             </div>
             <Link href="/assessments">
                <Button variant="ghost" className="text-[#6366f1] hover:text-[#6366f1] hover:bg-[#6366f1]/10 font-bold">
                  Explore Assessments
                </Button>
             </Link>
          </Card>
        </div>
      </div>
    </DashboardLayout>
  );
}
