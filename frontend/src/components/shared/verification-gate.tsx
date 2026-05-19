"use client";

import React from "react";
import { useAuth } from "@/hooks/use-auth";
import { ShieldAlert, Mail, ArrowRight } from "lucide-react";
import { Button } from "@/components/ui/button";
import { motion } from "framer-motion";

export function VerificationGate({ children }: { children: React.ReactNode }) {
  const { user, isLoading } = useAuth();

  if (isLoading) return <>{children}</>;

  // If user exists but email is not verified
  // In Supabase, this is user.email_confirmed_at
  if (user && !user.email_confirmed_at) {
    return (
      <div className="fixed inset-0 z-[100] bg-[#020617] flex items-center justify-center p-6">
        <motion.div 
          initial={{ opacity: 0, scale: 0.95 }}
          animate={{ opacity: 1, scale: 1 }}
          className="max-w-md w-full bg-[#0c1324] border border-white/5 rounded-[2.5rem] p-10 text-center space-y-8 shadow-2xl"
        >
          <div className="h-20 w-20 rounded-3xl bg-amber-500/10 flex items-center justify-center text-amber-500 mx-auto">
            <Mail size={40} />
          </div>
          
          <div className="space-y-2">
            <h2 className="text-2xl font-black text-white tracking-tight">Verify your email</h2>
            <p className="text-[#94A3B8] text-sm leading-relaxed">
              To maintain the integrity of the SkillPass ecosystem, we require email verification before accessing the dashboard.
            </p>
          </div>

          <div className="p-4 rounded-2xl bg-white/5 border border-white/5 text-left flex items-start gap-3">
            <ShieldAlert size={18} className="text-amber-500 shrink-0 mt-0.5" />
            <p className="text-[11px] text-[#94A3B8] font-medium leading-normal">
              A verification link was sent to <span className="text-white font-bold">{user.email}</span>. Please check your inbox and spam folder.
            </p>
          </div>

          <div className="space-y-4 pt-4">
            <Button 
              className="w-full h-14 bg-[#6366f1] hover:bg-[#4f46e5] text-white rounded-2xl font-bold"
              onClick={() => window.location.reload()}
            >
              I've verified my email
            </Button>
            <Button 
              variant="ghost" 
              className="w-full text-[#94A3B8] hover:text-white"
            >
              Resend verification link
            </Button>
          </div>
        </motion.div>
      </div>
    );
  }

  return <>{children}</>;
}
