"use client";

import React from "react";
import Link from "next/link";
import { Button } from "@/components/ui/button";
import { Zap, ChevronLeft } from "lucide-react";

export default function PricingPage() {
  return (
    <div className="min-h-screen bg-[#020617] text-white flex flex-col items-center justify-center p-6 text-center space-y-8">
      <div className="h-16 w-16 rounded-2xl bg-[#6366f1]/10 flex items-center justify-center text-[#6366f1]">
        <Zap size={32} fill="currentColor" />
      </div>
      <div className="space-y-4">
        <h1 className="text-4xl font-black tracking-tight">Pricing & Plans</h1>
        <p className="text-[#94A3B8] max-w-md mx-auto">
          SkillPass offers flexible, AI-audited verification tiers for candidates and advanced discovery tools for recruiters.
        </p>
      </div>
      <Button asChild variant="outline" className="border-white/10 bg-white/5 hover:bg-white/10">
        <Link href="/">
          <ChevronLeft size={18} className="mr-2" />
          Back to Home
        </Link>
      </Button>
    </div>
  );
}
