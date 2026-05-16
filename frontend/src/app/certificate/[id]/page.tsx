"use client";

import * as React from "react";
import Link from "next/link";
import { Sidebar } from "@/components/layout/sidebar";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { 
  Zap, 
  ShieldCheck, 
  QrCode, 
  Calendar, 
  ExternalLink, 
  FileCheck,
  ChevronRight,
  User,
  Fingerprint,
  Link as LinkIcon,
  Download,
  Share2
} from "lucide-react";
import { motion } from "framer-motion";

export default function CertificatePage() {
  return (
    <div className="flex h-screen w-full overflow-hidden bg-[#020617]">
      <Sidebar />
      <main className="flex-1 overflow-y-auto p-6 md:p-12">
        <div className="mx-auto max-w-5xl space-y-12">
          
          {/* Top Actions */}
          <div className="flex items-center justify-between">
            <div className="space-y-1">
              <h1 className="text-2xl font-bold text-white tracking-tight">Skill Passport</h1>
              <p className="text-sm text-[#94A3B8]">Verified Professional Credential</p>
            </div>
            <div className="flex gap-4">
              <Button variant="outline" className="border-white/10 bg-white/5 text-white gap-2">
                <Download size={16} />
                Download PDF
              </Button>
              <Button className="bg-[#6366f1] hover:bg-[#4f46e5] text-white gap-2">
                <Share2 size={16} />
                Share Credential
              </Button>
            </div>
          </div>

          {/* Main Certificate Design */}
          <motion.div 
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            className="relative rounded-[3rem] border border-white/5 bg-[#0F172A] p-12 md:p-20 shadow-[0_40px_120px_rgba(0,0,0,0.6)] overflow-hidden"
          >
            {/* Background Textures */}
            <div className="absolute inset-0 opacity-30">
              <div className="absolute top-0 left-0 w-full h-full bg-[radial-gradient(circle_at_50%_0%,rgba(99,102,241,0.15),transparent)]" />
              <div className="absolute bottom-0 right-0 w-96 h-96 bg-indigo-500/10 blur-[100px] rounded-full" />
            </div>

            {/* Certificate Header */}
            <div className="relative flex flex-col items-center text-center mb-16 space-y-6">
              <div className="h-20 w-20 rounded-2xl bg-indigo-500/10 border border-indigo-500/20 flex items-center justify-center text-[#6366f1]">
                <Zap size={48} fill="currentColor" />
              </div>
              <div className="space-y-2">
                <div className="text-[10px] font-black uppercase tracking-[0.4em] text-[#6366f1]">HireSignal Verification Engine</div>
                <h2 className="text-sm font-bold text-[#94A3B8] uppercase tracking-[0.2em]">Professional Technical Credential</h2>
              </div>
            </div>

            {/* Main Recipient Info */}
            <div className="relative flex flex-col items-center text-center mb-20 space-y-8">
              <div className="text-[#94A3B8] italic font-serif">This serves to certify that</div>
              <div className="space-y-4">
                <h3 className="text-6xl md:text-8xl font-bold text-white tracking-tighter leading-none">Okichukwu Amadi</h3>
                <p className="text-2xl font-medium text-[#6366f1]">Senior Backend Engineer</p>
              </div>
              <div className="max-w-2xl text-lg text-[#94A3B8] leading-relaxed">
                Has successfully completed the comprehensive AI-driven technical validation for distributed systems, cloud architecture, and high-performance computing protocols.
              </div>
            </div>

            {/* Bottom Metadata & Verification Ledger */}
            <div className="relative grid md:grid-cols-3 gap-12 pt-12 border-t border-white/5">
              <div className="space-y-6">
                <div className="space-y-1">
                  <div className="text-[10px] font-bold text-[#94A3B8] uppercase tracking-widest">Verification ID</div>
                  <div className="text-sm font-mono text-white">HS-CERT-29402</div>
                </div>
                <div className="space-y-1">
                  <div className="text-[10px] font-bold text-[#94A3B8] uppercase tracking-widest">Date of Issue</div>
                  <div className="text-sm font-mono text-white">October 24, 2024</div>
                </div>
                <div className="h-24 w-24 rounded-lg bg-white p-2">
                  <QrCode size="100%" className="text-[#020617]" />
                </div>
              </div>

              <div className="md:col-span-2 space-y-8">
                <div className="grid grid-cols-2 gap-8">
                  <div className="space-y-4">
                    <div className="flex items-center gap-2 text-[#10b981]">
                      <Fingerprint size={16} />
                      <span className="text-[10px] font-bold uppercase tracking-widest">Identity Validated</span>
                    </div>
                    <p className="text-xs text-[#94A3B8]">Biometric Matching 99.8% confirmed via AI audit.</p>
                  </div>
                  <div className="space-y-4">
                    <div className="flex items-center gap-2 text-[#38bdf8]">
                      <FileCheck size={16} />
                      <span className="text-[10px] font-bold uppercase tracking-widest">Skill Verified</span>
                    </div>
                    <p className="text-xs text-[#94A3B8]">Backend Engineering Mastery confirmed via engine v4.2.</p>
                  </div>
                </div>

                <div className="p-6 rounded-2xl bg-white/[0.02] border border-white/5 space-y-3">
                  <div className="flex items-center gap-2 text-[#6366f1]">
                    <LinkIcon size={14} />
                    <span className="text-[10px] font-bold uppercase tracking-widest">Blockchain Anchored</span>
                  </div>
                  <div className="flex items-center justify-between">
                    <span className="text-[10px] font-mono text-[#94A3B8]">TX: 0x82f9b8c...d92</span>
                    <Link href="#" className="text-[10px] font-bold text-white flex items-center gap-1 hover:text-[#6366f1] transition-colors">
                      VIEW LEDGER
                      <ExternalLink size={10} />
                    </Link>
                  </div>
                </div>
              </div>
            </div>

            {/* AI Signature */}
            <div className="absolute top-12 right-12 text-right opacity-20 hidden md:block">
              <div className="text-[40px] font-serif italic text-white/50 leading-none">HireSignal AI</div>
              <div className="text-[10px] font-bold text-white/50 uppercase tracking-[0.5em] mt-2">Verification Authority</div>
            </div>
          </motion.div>

          {/* Post-Credential Navigation */}
          <div className="grid grid-cols-2 gap-6">
            <Link href="/reports/1" className="group">
              <Card className="bg-[#0F172A] border-white/5 hover:border-[#6366f1]/30 transition-all p-8 rounded-[2rem]">
                <div className="flex items-center justify-between">
                  <div className="flex items-center gap-4">
                    <div className="h-12 w-12 rounded-xl bg-indigo-500/10 flex items-center justify-center text-[#6366f1]">
                      <Activity size={24} />
                    </div>
                    <div className="space-y-1">
                      <h4 className="text-lg font-bold text-white">Performance Insights</h4>
                      <p className="text-sm text-[#94A3B8]">View deep analytical breakdown.</p>
                    </div>
                  </div>
                  <ChevronRight size={24} className="text-[#94A3B8] group-hover:text-white transition-all group-hover:translate-x-1" />
                </div>
              </Card>
            </Link>

            <Link href="/passport/1" className="group">
              <Card className="bg-[#0F172A] border-white/5 hover:border-[#38bdf8]/30 transition-all p-8 rounded-[2rem]">
                <div className="flex items-center justify-between">
                  <div className="flex items-center gap-4">
                    <div className="h-12 w-12 rounded-xl bg-sky-500/10 flex items-center justify-center text-[#38bdf8]">
                      <ShieldCheck size={24} />
                    </div>
                    <div className="space-y-1">
                      <h4 className="text-lg font-bold text-white">View Full Passport</h4>
                      <p className="text-sm text-[#94A3B8]">Public profile & verified history.</p>
                    </div>
                  </div>
                  <ChevronRight size={24} className="text-[#94A3B8] group-hover:text-white transition-all group-hover:translate-x-1" />
                </div>
              </Card>
            </Link>
          </div>

        </div>
      </main>
    </div>
  );
}
