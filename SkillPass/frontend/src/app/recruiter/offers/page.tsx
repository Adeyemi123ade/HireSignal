"use client";

import * as React from "react";
import Link from "next/link";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { 
  Zap, 
  ShieldCheck, 
  TrendingUp, 
  DollarSign, 
  Gift, 
  Heart, 
  Globe, 
  FileText, 
  CheckCircle2, 
  Clock, 
  Download, 
  Send, 
  ArrowLeft,
  Briefcase,
  ExternalLink,
  ChevronRight,
  Sparkles,
  Info
} from "lucide-react";
import { motion } from "framer-motion";
import { cn } from "@/lib/utils";

export default function OfferManagementPage() {
  return (
    <div className="min-h-screen bg-[#020617] text-[#dce1fb] font-sans selection:bg-indigo-500/30 overflow-x-hidden">
      
      {/* Global Header */}
      <header className="h-16 border-b border-white/5 flex items-center justify-between px-6 lg:px-12 bg-background/40 backdrop-blur-2xl sticky top-0 z-50">
        <div className="flex items-center gap-6">
          <Link href="/recruiter/pipelines" className="flex items-center gap-2 group text-[#94A3B8] hover:text-white transition-colors">
            <ArrowLeft size={18} className="group-hover:-translate-x-1 transition-transform" />
            <span className="text-xs font-bold uppercase tracking-widest">Back to Pipelines</span>
          </Link>
          <div className="h-4 w-[1px] bg-white/10" />
          <div className="flex items-center gap-2">
            <DollarSign size={18} className="text-[#6366f1]" />
            <span className="text-xs font-black tracking-tighter text-white uppercase">OFFER MANAGEMENT</span>
          </div>
        </div>
        <div className="flex items-center gap-4">
          <Button variant="outline" className="border-white/10 bg-white/5 text-white gap-2">
            <Download size={16} />
            Download PDF
          </Button>
          <Button className="bg-[#6366f1] hover:bg-[#4f46e5] text-white px-6 h-10 rounded-xl font-bold shadow-lg shadow-indigo-500/20">
            Finalize Hire
          </Button>
        </div>
      </header>

      <main className="max-w-7xl mx-auto px-6 py-12 space-y-12">
        
        {/* Candidate & Role Overview */}
        <div className="flex flex-col md:flex-row items-start md:items-center justify-between gap-8 p-10 rounded-[3rem] bg-gradient-to-br from-[#6366f1]/10 to-transparent border border-white/5 relative overflow-hidden">
          <div className="absolute top-0 right-0 p-10 opacity-5">
            <Briefcase size={120} />
          </div>
          <div className="flex items-center gap-6 relative z-10">
            <div className="h-20 w-20 rounded-3xl bg-indigo-500 flex items-center justify-center text-white text-2xl font-black shadow-xl">
              OA
            </div>
            <div className="space-y-1">
              <h1 className="text-3xl font-bold text-white tracking-tighter">Okichukwu Amadi</h1>
              <p className="text-[#94A3B8] font-medium flex items-center gap-2 text-lg">
                Senior Systems Architect • Cloud Infrastructure Team
              </p>
              <div className="flex gap-2 pt-2">
                <Badge className="bg-[#10b981]/10 text-[#10b981] border-none uppercase text-[10px] tracking-widest">98% Match</Badge>
                <Badge className="bg-[#6366f1]/10 text-[#6366f1] border-none uppercase text-[10px] tracking-widest">Verified</Badge>
              </div>
            </div>
          </div>
          <div className="bg-[#0F172A] border border-white/5 rounded-2xl p-6 relative z-10 flex flex-col items-center justify-center min-w-[200px]">
            <div className="text-[10px] font-bold text-[#94A3B8] uppercase tracking-widest mb-1">Current Status</div>
            <div className="flex items-center gap-2 text-[#6366f1]">
              <Clock size={16} className="animate-spin-slow" />
              <span className="text-lg font-black uppercase tracking-tighter">Awaiting Signature</span>
            </div>
          </div>
        </div>

        <div className="grid grid-cols-12 gap-10">
          
          {/* Left Column: Financials & Perks */}
          <div className="col-span-12 lg:col-span-7 space-y-10">
            
            {/* Financial Package */}
            <section className="space-y-6">
              <h3 className="text-xs font-black uppercase tracking-[0.2em] text-[#94A3B8] px-2">Financial Package</h3>
              <div className="grid md:grid-cols-3 gap-6">
                {[
                  { label: "Base Salary", value: "$185,000", detail: "Top 5% for role", icon: DollarSign, color: "text-[#10b981]" },
                  { label: "Equity (RSUs)", value: "12,500", detail: "4-year vest, 1-yr cliff", icon: TrendingUp, color: "text-[#6366f1]" },
                  { label: "Signing Bonus", value: "$25,000", detail: "Paid in first cycle", icon: Gift, color: "text-[#38bdf8]" }
                ].map((item, i) => (
                  <Card key={i} className="bg-[#0F172A] border-white/5 p-6 rounded-2xl space-y-3">
                    <div className="flex items-center justify-between">
                      <div className={cn("h-8 w-8 rounded-lg bg-white/5 flex items-center justify-center", item.color)}>
                        <item.icon size={16} />
                      </div>
                      {item.label === "Base Salary" && <TrendingUp size={14} className="text-[#10b981]" />}
                    </div>
                    <div className="space-y-0.5">
                      <p className="text-[10px] font-bold text-[#94A3B8] uppercase tracking-widest">{item.label}</p>
                      <h4 className="text-2xl font-black text-white">{item.value}</h4>
                    </div>
                    <p className="text-[10px] text-[#94A3B8] font-medium">{item.detail}</p>
                  </Card>
                ))}
              </div>
            </section>

            {/* Perks & Benefits */}
            <section className="space-y-6">
              <h3 className="text-xs font-black uppercase tracking-[0.2em] text-[#94A3B8] px-2">Additional Perks & Benefits</h3>
              <div className="grid md:grid-cols-2 gap-6">
                {[
                  { title: "Platinum Health", desc: "Full dental, vision, and medical for family.", icon: Heart },
                  { title: "Remote Stipend", desc: "$3,000 annual home office budget.", icon: Globe },
                  { title: "Unlimited PTO", desc: "Minimum 15 days mandatory per year.", icon: Clock },
                  { title: "L&D Budget", desc: "$5,000 annual education allowance.", icon: Sparkles }
                ].map((perk, i) => (
                  <div key={i} className="flex gap-4 p-6 rounded-2xl bg-white/[0.02] border border-white/5 group hover:bg-white/5 transition-all">
                    <div className="h-10 w-10 rounded-xl bg-[#6366f1]/10 flex items-center justify-center text-[#6366f1] group-hover:scale-110 transition-transform">
                      <perk.icon size={20} />
                    </div>
                    <div className="space-y-1">
                      <h4 className="text-sm font-bold text-white">{perk.title}</h4>
                      <p className="text-xs text-[#94A3B8] leading-relaxed">{perk.desc}</p>
                    </div>
                  </div>
                ))}
              </div>
            </section>

            {/* Offer Preview */}
            <section className="space-y-6">
              <div className="flex items-center justify-between px-2">
                <h3 className="text-xs font-black uppercase tracking-[0.2em] text-[#94A3B8]">Offer Document Preview</h3>
                <Button variant="ghost" size="sm" className="h-6 text-[10px] text-[#6366f1] uppercase tracking-widest font-bold">Full Preview</Button>
              </div>
              <Card className="bg-[#0F172A] border-white/5 p-10 rounded-[2.5rem] relative group">
                <div className="absolute inset-0 bg-gradient-to-b from-transparent to-[#0F172A] pointer-events-none" />
                <div className="space-y-6 font-mono text-[11px] leading-relaxed text-white/40 select-none opacity-60">
                  <p className="text-white font-bold text-center underline mb-8">EMPLOYMENT AGREEMENT — CONFIDENTIAL</p>
                  <p>
                    This Employment Agreement ("Agreement") is made effective as of October 24, 2024, by and between [COMPANY NAME] ("Employer") and Okichukwu Amadi ("Employee").
                  </p>
                  <p>
                    1. POSITION AND DUTIES. The Employer shall employ the Employee in the position of Senior Systems Architect. The Employee shall report to the VP of Engineering...
                  </p>
                  <p>
                    2. COMPENSATION. The Employer shall pay the Employee a base salary of $185,000 per annum, payable in accordance with the Employer's standard payroll practice...
                  </p>
                  <p>
                    3. EQUITY. Subject to the approval of the Board of Directors, the Employee will be granted 12,500 Restricted Stock Units (RSUs)...
                  </p>
                </div>
                <div className="absolute bottom-10 left-1/2 -translate-x-1/2">
                  <Button variant="outline" className="border-white/10 bg-[#0F172A] text-white gap-2 rounded-xl backdrop-blur-xl">
                    <ExternalLink size={14} />
                    Review Document
                  </Button>
                </div>
              </Card>
            </section>
          </div>

          {/* Right Column: Status & Admin */}
          <div className="col-span-12 lg:col-span-5 space-y-10">
            
            {/* Status Timeline */}
            <section className="space-y-6">
              <h3 className="text-xs font-black uppercase tracking-[0.2em] text-[#94A3B8] px-2">Status Tracking</h3>
              <Card className="bg-[#0F172A] border-white/5 p-8 rounded-[2.5rem] space-y-8 relative overflow-hidden">
                <div className="absolute left-10 top-20 bottom-20 w-[1px] bg-white/5" />
                {[
                  { label: "Offer Drafted", date: "Oct 20, 2024", user: "Adewale Adeyemi", done: true },
                  { label: "Approval Received", date: "Oct 21, 2024", user: "Finance VP", done: true },
                  { label: "Sent to Candidate", date: "Oct 22, 2024", user: "09:14 AM", done: true },
                  { label: "Candidate Accepted", date: "Awaiting signature...", user: "In Progress", done: false },
                ].map((step, i) => (
                  <div key={i} className="flex items-start gap-6 relative z-10">
                    <div className={cn(
                      "h-5 w-5 rounded-full border-2 flex items-center justify-center shrink-0",
                      step.done ? "bg-[#10b981] border-[#10b981] text-[#0F172A]" : "bg-transparent border-white/10"
                    )}>
                      {step.done && <CheckCircle2 size={12} strokeWidth={4} />}
                    </div>
                    <div className="space-y-0.5">
                      <h4 className={cn("text-sm font-bold", step.done ? "text-white" : "text-[#94A3B8]")}>{step.label}</h4>
                      <div className="flex items-center gap-2 text-[10px] text-[#94A3B8] font-medium">
                        <span>{step.date}</span>
                        <span>•</span>
                        <span>{step.user}</span>
                      </div>
                    </div>
                  </div>
                ))}
              </Card>
            </section>

            {/* Offer Administration */}
            <section className="space-y-6">
              <h3 className="text-xs font-black uppercase tracking-[0.2em] text-[#94A3B8] px-2">Offer Administration</h3>
              <Card className="bg-white/5 border border-white/10 p-8 rounded-[2.5rem] space-y-6">
                <div className="p-4 rounded-2xl bg-indigo-500/10 border border-indigo-500/20 flex gap-4">
                  <div className="h-10 w-10 rounded-xl bg-indigo-500/20 flex items-center justify-center text-[#6366f1] shrink-0">
                    <Info size={20} />
                  </div>
                  <p className="text-[11px] text-indigo-100/80 leading-relaxed font-medium">
                    Start date aligned with **Q4 Onboarding Cohort** (Nov 15, 2024).
                  </p>
                </div>
                <div className="space-y-3">
                  <Button className="w-full h-12 bg-white text-[#6366f1] hover:bg-white/90 rounded-xl font-bold gap-2">
                    <Send size={16} />
                    Resend Offer Email
                  </Button>
                  <Button variant="ghost" className="w-full h-12 text-[#94A3B8] hover:text-white hover:bg-white/5 rounded-xl font-bold uppercase tracking-widest text-[10px]">
                    Revoke Offer
                  </Button>
                </div>
              </Card>
            </section>

            {/* AI Assistant Insight */}
            <div className="p-8 rounded-[2.5rem] bg-gradient-to-br from-[#6366f1] to-[#4f46e5] text-white space-y-4 shadow-2xl shadow-indigo-500/20">
              <div className="flex items-center gap-3">
                <Sparkles size={20} />
                <h3 className="text-sm font-black uppercase tracking-tight">AI Negotiator Insight</h3>
              </div>
              <p className="text-sm text-indigo-100/90 leading-relaxed">
                "Okichukwu's engagement signals are **positive**. He reviewed the equity terms twice in the last hour. I suggest holding firm on the base salary."
              </p>
            </div>
          </div>

        </div>
      </main>

    </div>
  );
}
