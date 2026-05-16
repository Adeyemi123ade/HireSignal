"use client";

import * as React from "react";
import Link from "next/link";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { 
  Zap, 
  ArrowLeft, 
  Mail, 
  Lock, 
  ChevronRight,
  ShieldCheck
} from "lucide-react";
import { motion } from "framer-motion";

import { useAuth } from "@/hooks/use-auth";

export default function LoginPage() {
  const { login, isLoggingIn } = useAuth();
  const [formData, setFormData] = React.useState({ email: "", password: "" });

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    login(formData);
  };

  return (
    <div className="min-h-screen bg-[#020617] flex items-center justify-center p-6 md:p-12 relative overflow-hidden">
      {/* Background Glows */}
      <div className="absolute top-0 left-0 w-full h-full pointer-events-none opacity-10">
        <div className="absolute -top-[10%] -right-[10%] w-[50%] h-[50%] bg-indigo-500 rounded-full blur-[150px]" />
        <div className="absolute -bottom-[10%] -left-[10%] w-[50%] h-[50%] bg-sky-500 rounded-full blur-[150px]" />
      </div>

      <motion.div 
        initial={{ opacity: 0, scale: 0.95 }}
        animate={{ opacity: 1, scale: 1 }}
        className="w-full max-w-lg relative z-10"
      >
        <div className="flex flex-col items-center text-center mb-10">
          <Link href="/" className="mb-8 flex items-center gap-2 group">
            <ArrowLeft className="text-[#94A3B8] group-hover:text-white transition-colors" size={20} />
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-[#6366f1] text-white">
              <Zap size={24} fill="currentColor" />
            </div>
            <span className="text-2xl font-bold tracking-tighter text-white">HIRESIGNAL</span>
          </Link>
          <h1 className="text-3xl font-bold text-white mb-2">Welcome Back</h1>
          <p className="text-[#94A3B8]">Secure biometric credential access.</p>
        </div>

        <div className="bg-[#0F172A]/80 backdrop-blur-2xl border border-white/10 rounded-3xl p-8 md:p-10 shadow-2xl">
          <form onSubmit={handleSubmit} className="space-y-6">
            <div className="space-y-2">
              <Label htmlFor="email" className="text-white/80">Email Address</Label>
              <div className="relative">
                <Mail className="absolute left-3 top-1/2 -translate-y-1/2 text-white/20" size={18} />
                <Input 
                  id="email" 
                  type="email" 
                  required
                  value={formData.email}
                  onChange={(e) => setFormData({ ...formData, email: e.target.value })}
                  placeholder="alex@example.com" 
                  className="pl-10 bg-white/5 border-white/10 focus:border-[#6366f1] text-white h-12"
                />
              </div>
            </div>

            <div className="space-y-2">
              <div className="flex items-center justify-between">
                <Label htmlFor="password" className="text-white/80">Password</Label>
                <Link href="#" className="text-xs text-[#6366f1] hover:underline font-medium">Forgot password?</Link>
              </div>
              <div className="relative">
                <Lock className="absolute left-3 top-1/2 -translate-y-1/2 text-white/20" size={18} />
                <Input 
                  id="password" 
                  type="password" 
                  required
                  value={formData.password}
                  onChange={(e) => setFormData({ ...formData, password: e.target.value })}
                  placeholder="••••••••" 
                  className="pl-10 bg-white/5 border-white/10 focus:border-[#6366f1] text-white h-12"
                />
              </div>
            </div>

            <Button 
              type="submit"
              disabled={isLoggingIn}
              className="w-full h-12 bg-[#6366f1] hover:bg-[#4f46e5] text-white font-bold rounded-xl shadow-lg shadow-indigo-500/20 group disabled:opacity-50"
            >
              {isLoggingIn ? "Verifying..." : "Sign In"}
              <ChevronRight className="ml-2 group-hover:translate-x-1 transition-transform" size={18} />
            </Button>
          </form>

          <p className="text-center mt-8 text-sm text-[#94A3B8]">
            Don't have an account?{" "}
            <Link href="/register" className="text-[#6366f1] font-bold hover:underline">Create Account</Link>
          </p>
        </div>

        <div className="mt-10 flex items-center justify-center gap-6">
          <div className="flex items-center gap-2 text-[10px] font-bold text-white/30 uppercase tracking-[0.2em]">
            <ShieldCheck size={14} className="text-[#10b981]" />
            Session Integrity Active
          </div>
        </div>
      </motion.div>
    </div>
  );
}
