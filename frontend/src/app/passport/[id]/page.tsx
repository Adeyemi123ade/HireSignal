"use client";

import * as React from "react";
import Link from "next/link";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { 
  Zap, 
  ShieldCheck, 
  Globe, 
  Github, 
  Terminal, 
  CheckCircle2, 
  ChevronRight,
  User,
  Activity,
  Award,
  Link as LinkIcon,
  MessageSquare,
  Sparkles,
  ExternalLink,
  Lock
} from "lucide-react";
import { motion } from "framer-motion";
import { cn } from "@/lib/utils";

import { useQuery } from "@tanstack/react-query";
import { candidateService } from "@/services/candidate-service";
import { useParams } from "next/navigation";

export default function PublicPassportPage() {
  const { id: candidateId } = useParams();

  const { data: profileResponse, isLoading } = useQuery({
    queryKey: ["publicProfile", candidateId],
    queryFn: () => candidateService.getProfile(candidateId as string),
    enabled: !!candidateId,
  });

  const profile = profileResponse?.data;

  if (isLoading) {
    return (
      <div className="min-h-screen bg-[#020617] flex items-center justify-center">
        <Zap className="h-12 w-12 text-[#6366f1] animate-pulse" />
      </div>
    );
  }
  return (
    <div className="min-h-screen bg-[#020617] text-[#dce1fb] font-sans selection:bg-indigo-500/30 overflow-x-hidden">
      
      {/* Public Header */}
      <header className="h-16 border-b border-white/5 flex items-center justify-between px-6 bg-background/40 backdrop-blur-2xl sticky top-0 z-50">
        <div className="flex items-center gap-2">
          <div className="h-8 w-8 rounded-lg bg-[#6366f1] flex items-center justify-center text-white">
            <Zap size={18} fill="currentColor" />
          </div>
          <span className="text-lg font-bold tracking-tighter text-white">HIRESIGNAL</span>
        </div>
        <div className="flex items-center gap-4">
          <Badge variant="outline" className="border-white/10 bg-white/5 text-[10px] text-white py-1">
            <Lock size={12} className="mr-1.5 opacity-50" />
            SECURE VERIFICATION LINK
          </Badge>
          <Button size="sm" variant="ghost" className="text-white hover:bg-white/5">Sign In</Button>
        </div>
      </header>

      <main className="max-w-5xl mx-auto px-6 py-12 space-y-12 pb-32">
        
        {/* Profile Hero */}
        <section className="relative p-12 rounded-[3rem] bg-gradient-to-br from-indigo-500/10 via-transparent to-sky-500/10 border border-white/5 overflow-hidden">
          <div className="absolute top-0 right-0 p-8">
            <div className="h-24 w-24 rounded-2xl bg-white/[0.02] border border-white/5 overflow-hidden flex items-center justify-center text-[#6366f1] text-4xl font-bold">
              {profile?.avatarUrl ? (
                <img 
                  src={profile.avatarUrl} 
                  alt={profile.fullName}
                  className="h-full w-full object-cover"
                />
              ) : (
                profile?.fullName?.[0] || "U"
              )}
            </div>
          </div>
          
          <div className="space-y-6 max-w-2xl">
            <Badge variant="success" className={cn(
              "px-4 py-1.5 rounded-full text-xs font-bold uppercase tracking-widest",
              profile?.trustLevel === 'VERIFIED' ? "bg-[#10b981]/10 text-[#10b981] border-[#10b981]/20" : "bg-white/5 text-[#94A3B8] border-white/5"
            )}>
              <ShieldCheck size={14} className="mr-2" />
              {profile?.trustLevel === 'VERIFIED' ? "Fully Verified Profile" : "Identity Verification Pending"}
            </Badge>
            <div className="space-y-2">
              <h1 className="text-5xl font-bold text-white tracking-tighter">{profile?.fullName}</h1>
              <p className="text-2xl font-medium text-[#6366f1]">{profile?.headline || "Technical Professional"}</p>
            </div>
            <div className="flex flex-wrap gap-3">
              {(profile?.topCompetencies || ["Technology", "Software Engineering"]).map((tag: string) => (
                <Badge key={tag} className="bg-white/5 hover:bg-white/10 text-white border-white/5 px-4 py-1 cursor-default">
                  {tag}
                </Badge>
              ))}
            </div>
          </div>
        </section>

        <div className="grid grid-cols-1 md:grid-cols-12 gap-8">
          
          {/* Left Column: Verified History */}
          <div className="md:col-span-8 space-y-10">
            
            {/* Verified Certificates */}
            <section className="space-y-6">
              <h3 className="text-xs font-black uppercase tracking-[0.2em] text-[#94A3B8] flex items-center gap-2">
                <Award size={14} className="text-[#6366f1]" />
                Verified Certificates
              </h3>
              <div className="grid sm:grid-cols-2 gap-4">
                {[
                  { title: "AWS Architect Professional", date: "June 2024", icon: Globe, color: "text-amber-500" },
                  { title: "Rust Lang Foundation Cert", date: "April 2024", icon: Terminal, color: "text-[#38bdf8]" },
                ].map((cert, i) => (
                  <Card key={i} className="bg-[#0F172A] border-white/5 p-6 rounded-2xl group hover:border-[#6366f1]/20 transition-all cursor-pointer">
                    <div className="flex justify-between items-start mb-4">
                      <div className={cn("h-10 w-10 rounded-lg bg-white/5 flex items-center justify-center", cert.color)}>
                        <cert.icon size={20} />
                      </div>
                      <ExternalLink size={14} className="text-white/20 group-hover:text-white transition-colors" />
                    </div>
                    <h4 className="text-white font-bold mb-1">{cert.title}</h4>
                    <p className="text-xs text-[#94A3B8]">Issued {cert.date}</p>
                  </Card>
                ))}
              </div>
            </section>

            {/* Portfolio & Socials */}
            <section className="space-y-6">
              <h3 className="text-xs font-black uppercase tracking-[0.2em] text-[#94A3B8] flex items-center gap-2">
                <LinkIcon size={14} className="text-[#6366f1]" />
                Portfolio & Socials
              </h3>
              <div className="flex flex-col gap-4">
                <Card className="bg-[#0F172A] border-white/5 p-6 rounded-2xl flex items-center justify-between group">
                  <div className="flex items-center gap-4">
                    <div className="h-10 w-10 rounded-full bg-[#171515] flex items-center justify-center text-white">
                      <Github size={20} />
                    </div>
                    <div>
                      <h4 className="text-sm font-bold text-white">GitHub Contributions</h4>
                      <p className="text-xs text-[#94A3B8]">Active contributor to Tokio and Axum frameworks.</p>
                    </div>
                  </div>
                  <div className="text-right">
                    <div className="text-sm font-bold text-[#10b981]">4,200+ Commits</div>
                    <div className="text-[10px] text-[#94A3B8] uppercase">Last 12 Months</div>
                  </div>
                </Card>
              </div>
            </section>

            {/* Trust Indicators */}
            <section className="space-y-6">
              <h3 className="text-xs font-black uppercase tracking-[0.2em] text-[#94A3B8] flex items-center gap-2">
                <ShieldCheck size={14} className="text-[#10b981]" />
                Recruiter Trust Indicators
              </h3>
              <div className="grid sm:grid-cols-3 gap-6">
                {[
                  { label: "Identity Verified", desc: "KYC processing completed June 2024", status: "Success" },
                  { label: "Employment Proof", desc: "Confirmed Meta experience (2020-2023)", status: "Success" },
                  { label: "Assessment Valid", desc: "Passed Enterprise Architecture Exam", status: "Success" },
                ].map((item, i) => (
                  <div key={i} className="space-y-2">
                    <div className="flex items-center gap-2 text-white">
                      <CheckCircle2 size={14} className="text-[#10b981]" />
                      <span className="text-sm font-bold">{item.label}</span>
                    </div>
                    <p className="text-xs text-[#94A3B8] leading-relaxed">{item.desc}</p>
                  </div>
                ))}
              </div>
            </section>
          </div>

          {/* Right Column: AI Analysis & Actions */}
          <div className="md:col-span-4 space-y-8">
            
            {/* AI Recruiter Insight Card */}
            <Card className="relative overflow-hidden p-8 rounded-[2rem] bg-gradient-to-br from-[#6366f1] to-[#4f46e5] border-none text-white shadow-2xl shadow-indigo-500/20">
              <div className="absolute top-0 right-0 p-6 opacity-20">
                <Sparkles size={64} />
              </div>
              <div className="relative space-y-6">
                <div className="space-y-2">
                  <div className="text-xs font-bold uppercase tracking-widest text-indigo-100/60">AI Recruiter Insight</div>
                  <h3 className="text-2xl font-bold leading-tight">Okichukwu matches 94% of your profile.</h3>
                </div>
                <p className="text-sm text-indigo-50/80 leading-relaxed">
                  Key differentiator: Extensive distributed systems experience and verified high-load architectural patterns.
                </p>
                <div className="pt-4 space-y-3">
                  <Button className="w-full bg-white text-[#6366f1] hover:bg-white/90 rounded-xl font-bold h-12">
                    Request Deep-Dive
                  </Button>
                  <Button variant="ghost" className="w-full text-white hover:bg-white/10 rounded-xl font-bold h-12">
                    View Results
                  </Button>
                </div>
              </div>
            </Card>

            {/* AI Confidence Score */}
            <Card className="bg-[#0F172A] border-white/5 p-8 rounded-[2rem] space-y-6">
              <div className="space-y-2">
                <div className="flex items-center justify-between">
                  <h3 className="text-xs font-black uppercase tracking-widest text-[#94A3B8]">AI Confidence</h3>
                  <span className="text-sm font-black text-[#10b981]">HIGH</span>
                </div>
                <div className="h-2 w-full bg-white/5 rounded-full overflow-hidden">
                  <div className="h-full bg-gradient-to-r from-[#6366f1] to-[#38bdf8] w-[96%]" />
                </div>
              </div>
              <p className="text-[10px] text-[#94A3B8] leading-relaxed">
                Our proprietary verification engine has high confidence in this candidate's claimed expertise based on verified contribution data.
              </p>
            </Card>

            <div className="p-6 rounded-2xl border border-dashed border-white/10 text-center space-y-4">
              <div className="h-10 w-10 rounded-full bg-white/5 flex items-center justify-center mx-auto text-white/20">
                <MessageSquare size={20} />
              </div>
              <p className="text-[11px] text-[#94A3B8]">Interested in Okichukwu? Contact his HireSignal account manager for direct placement terms.</p>
            </div>
          </div>

        </div>
      </main>

      {/* Floating Action Bar (Mobile) */}
      <div className="md:hidden fixed bottom-6 left-6 right-6 z-50">
        <Button className="w-full h-14 bg-[#6366f1] text-white rounded-full shadow-2xl font-bold">
          Request Interview
        </Button>
      </div>

    </div>
  );
}
