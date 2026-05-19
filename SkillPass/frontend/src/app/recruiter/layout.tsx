"use client";

import * as React from "react";
import { Sidebar } from "@/components/layout/sidebar";
import { Zap, Menu } from "lucide-react";
import { VerificationGate } from "@/components/shared/verification-gate";

export default function RecruiterLayout({ children }: { children: React.ReactNode }) {
  return (
    <div className="flex h-screen w-full overflow-hidden bg-[#020617] relative">
      <Sidebar />
      <main className="flex-1 overflow-y-auto">
        {/* Mobile Header */}
        <div className="lg:hidden h-16 border-b border-white/5 flex items-center justify-between px-6 bg-[#0c1324]/50 backdrop-blur-xl sticky top-0 z-30">
          <div className="flex items-center gap-3">
             <div className="h-8 w-8 rounded-lg bg-[#6366f1] flex items-center justify-center text-white">
                <Zap size={20} fill="currentColor" />
             </div>
             <span className="text-lg font-black tracking-tighter text-white">SkillPass</span>
          </div>
          <button 
            onClick={() => document.dispatchEvent(new CustomEvent('toggle-sidebar'))}
            className="h-10 w-10 flex items-center justify-center rounded-xl bg-white/5 text-white"
          >
            <Menu size={20} />
          </button>
        </div>
        <VerificationGate>
          {children}
        </VerificationGate>
      </main>
    </div>
  );
}
