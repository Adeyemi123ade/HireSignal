"use client";

import * as React from "react";
import Link from "next/link";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Checkbox } from "@/components/ui/checkbox";
import { 
  Zap, 
  ShieldCheck, 
  ArrowLeft, 
  User, 
  Mail, 
  Lock, 
  Github,
  ChevronRight
} from "lucide-react";
import { motion } from "framer-motion";

import { useAuth } from "@/hooks/use-auth";

export default function RegisterPage() {
  const { register, loginWithOAuth, isRegistering } = useAuth();
  const [formData, setFormData] = React.useState({
    name: "",
    email: "",
    password: "",
    role: "CANDIDATE" as "CANDIDATE" | "RECRUITER",
  });

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    register(formData);
  };

  return (
    <div className="min-h-screen bg-[#020617] flex items-center justify-center p-6 md:p-12 relative overflow-hidden">
      {/* Background Glows */}
      <div className="absolute top-0 left-0 w-full h-full pointer-events-none opacity-10">
        <div className="absolute -top-[10%] -left-[10%] w-[50%] h-[50%] bg-indigo-500 rounded-full blur-[150px]" />
        <div className="absolute -bottom-[10%] -right-[10%] w-[50%] h-[50%] bg-sky-500 rounded-full blur-[150px]" />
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
            <span className="text-2xl font-bold tracking-tighter text-white">SkillPass</span>
          </Link>
          <h1 className="text-3xl font-bold text-white mb-2">Create Account</h1>
          <p className="text-[#94A3B8]">Start your verification journey today.</p>
        </div>

        <div className="bg-[#0F172A]/80 backdrop-blur-2xl border border-white/10 rounded-3xl p-8 md:p-10 shadow-2xl">
          <div className="grid grid-cols-2 gap-4 mb-8">
            <button
              type="button"
              onClick={() => setFormData({ ...formData, role: "CANDIDATE" })}
              className={cn(
                "p-4 rounded-2xl border transition-all text-left space-y-2",
                formData.role === "CANDIDATE" 
                  ? "bg-[#6366f1]/10 border-[#6366f1] ring-1 ring-[#6366f1]" 
                  : "bg-white/5 border-white/5 hover:border-white/10"
              )}
            >
              <User size={20} className={formData.role === "CANDIDATE" ? "text-[#6366f1]" : "text-[#94A3B8]"} />
              <div>
                <p className={cn("text-sm font-bold", formData.role === "CANDIDATE" ? "text-white" : "text-[#94A3B8]")}>Candidate</p>
                <p className="text-[10px] text-[#94A3B8]">Find verified roles</p>
              </div>
            </button>
            <button
              type="button"
              onClick={() => setFormData({ ...formData, role: "RECRUITER" })}
              className={cn(
                "p-4 rounded-2xl border transition-all text-left space-y-2",
                formData.role === "RECRUITER" 
                  ? "bg-[#6366f1]/10 border-[#6366f1] ring-1 ring-[#6366f1]" 
                  : "bg-white/5 border-white/5 hover:border-white/10"
              )}
            >
              <ShieldCheck size={20} className={formData.role === "RECRUITER" ? "text-[#6366f1]" : "text-[#94A3B8]"} />
              <div>
                <p className={cn("text-sm font-bold", formData.role === "RECRUITER" ? "text-white" : "text-[#94A3B8]")}>Recruiter</p>
                <p className="text-[10px] text-[#94A3B8]">Hire verified talent</p>
              </div>
            </button>
          </div>

          <form onSubmit={handleSubmit} className="space-y-6">
            <div className="space-y-2">
              <Label htmlFor="name" className="text-white/80">Full Name</Label>
              <div className="relative">
                <User className="absolute left-3 top-1/2 -translate-y-1/2 text-white/20" size={18} />
                <Input 
                  id="name" 
                  required
                  value={formData.name}
                  onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                  placeholder="Alex Rivera" 
                  className="pl-10 bg-white/5 border-white/10 focus:border-[#6366f1] text-white h-12"
                />
              </div>
            </div>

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
              <Label htmlFor="password" className="text-white/80">Password</Label>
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

            <div className="flex items-start space-x-3 pt-2">
              <Checkbox id="terms" required className="mt-1 border-white/20" />
              <label 
                htmlFor="terms" 
                className="text-xs text-[#94A3B8] leading-relaxed cursor-pointer select-none"
              >
                By creating an account, you agree to our{" "}
                <Link href="/terms" className="text-[#6366f1] hover:underline">Terms of Service</Link> and{" "}
                <Link href="/privacy" className="text-[#6366f1] hover:underline">Privacy Policy</Link>. All verification data is processed by AI Signal Processing.
              </label>
            </div>

            <Button 
              type="submit"
              disabled={isRegistering}
              className="w-full h-12 bg-[#6366f1] hover:bg-[#4f46e5] text-white font-bold rounded-xl shadow-lg shadow-indigo-500/20 group disabled:opacity-50"
            >
              {isRegistering ? "Creating Account..." : "Create Account"}
              <ChevronRight className="ml-2 group-hover:translate-x-1 transition-transform" size={18} />
            </Button>
          </form>

          <div className="relative my-8">
            <div className="absolute inset-0 flex items-center">
              <div className="w-full border-t border-white/5"></div>
            </div>
            <div className="relative flex justify-center text-xs uppercase">
              <span className="bg-[#0F172A] px-4 text-[#94A3B8] font-bold tracking-widest">Or continue with</span>
            </div>
          </div>

          <div className="grid grid-cols-2 gap-4">
            <Button 
              variant="outline" 
              onClick={() => loginWithOAuth('github')}
              className="h-12 border-white/10 bg-white/5 hover:bg-white/10 text-white gap-2"
            >
              <Github size={20} />
              GitHub
            </Button>
            <Button 
              variant="outline" 
              onClick={() => loginWithOAuth('google')}
              className="h-12 border-white/10 bg-white/5 hover:bg-white/10 text-white gap-2"
            >
              <svg className="w-5 h-5" viewBox="0 0 24 24" fill="currentColor">
                <path d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z" fill="#4285F4"/>
                <path d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z" fill="#34A853"/>
                <path d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.22.81-.62z" fill="#FBBC05"/>
                <path d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z" fill="#EA4335"/>
              </svg>
              Google
            </Button>
          </div>

          <p className="text-center mt-8 text-sm text-[#94A3B8]">
            Already have an account?{" "}
            <Link href="/login" className="text-[#6366f1] font-bold hover:underline">Sign In</Link>
          </p>
        </div>

        {/* Verification Badge Signal */}
        <div className="mt-10 flex items-center justify-center gap-6">
          <div className="flex items-center gap-2 text-[10px] font-bold text-white/30 uppercase tracking-[0.2em]">
            <ShieldCheck size={14} className="text-[#10b981]" />
            End-to-End Encrypted
          </div>
          <div className="h-4 w-[1px] bg-white/10" />
          <div className="flex items-center gap-2 text-[10px] font-bold text-white/30 uppercase tracking-[0.2em]">
            <Zap size={14} className="text-[#6366f1]" />
            AI-Audited Path
          </div>
        </div>
      </motion.div>
    </div>
  );
}
