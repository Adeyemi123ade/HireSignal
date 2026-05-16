"use client";

import * as React from "react";
import Link from "next/link";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { 
  Calendar as CalendarIcon, 
  Clock, 
  Video, 
  ShieldCheck, 
  ChevronLeft, 
  ChevronRight, 
  User, 
  ArrowLeft,
  Mail,
  FileText,
  Lock,
  Sparkles,
  Info,
  CheckCircle2
} from "lucide-react";
import { motion } from "framer-motion";
import { cn } from "@/lib/utils";

const timeSlots = [
  { time: "09:00 AM", available: true },
  { time: "10:30 AM", available: false },
  { time: "01:00 PM", available: true },
  { time: "02:30 PM", available: true },
  { time: "04:00 PM", available: false },
];

export default function InterviewSchedulingPage() {
  const [selectedSlot, setSelectedSlot] = React.useState<string | null>(null);

  return (
    <div className="min-h-screen bg-[#020617] text-[#dce1fb] font-sans selection:bg-indigo-500/30 overflow-x-hidden">
      
      {/* Header Navigation */}
      <header className="h-16 border-b border-white/5 flex items-center justify-between px-6 lg:px-12 bg-background/40 backdrop-blur-2xl sticky top-0 z-50">
        <div className="flex items-center gap-6">
          <Link href="/recruiter/pipelines" className="flex items-center gap-2 group text-[#94A3B8] hover:text-white transition-colors">
            <ArrowLeft size={18} className="group-hover:-translate-x-1 transition-transform" />
            <span className="text-xs font-bold uppercase tracking-widest">Back to Pipelines</span>
          </Link>
          <div className="h-4 w-[1px] bg-white/10" />
          <div className="flex items-center gap-2">
            <CalendarIcon size={18} className="text-[#6366f1]" />
            <span className="text-xs font-black tracking-tighter text-white uppercase">INTERVIEW SCHEDULING</span>
          </div>
        </div>
        <div className="flex items-center gap-4">
          <Button variant="ghost" className="text-[#94A3B8] hover:text-white text-xs font-bold uppercase tracking-widest">Cancel</Button>
          <Button 
            disabled={!selectedSlot}
            className="bg-[#6366f1] hover:bg-[#4f46e5] text-white px-8 h-10 rounded-xl font-bold shadow-lg shadow-indigo-500/20 transition-all disabled:opacity-50"
          >
            Confirm Interview
          </Button>
        </div>
      </header>

      <main className="max-w-7xl mx-auto px-6 py-12">
        <div className="grid grid-cols-12 gap-10">
          
          {/* Left Side: Scheduling Controls */}
          <div className="col-span-12 lg:col-span-8 space-y-10">
            <div className="space-y-2">
              <h1 className="text-4xl font-bold text-white tracking-tighter">Confirm interview with Fatima Hassan</h1>
              <p className="text-[#94A3B8] text-lg">Review her verified availability and secure the session.</p>
            </div>

            {/* Calendar Widget Placeholder */}
            <Card className="bg-[#0F172A] border-white/5 p-8 rounded-[2.5rem]">
              <div className="flex items-center justify-between mb-8">
                <h3 className="text-xl font-bold text-white">October 2024</h3>
                <div className="flex gap-2">
                  <Button variant="outline" size="icon" className="border-white/5 bg-white/5 text-white h-10 w-10">
                    <ChevronLeft size={18} />
                  </Button>
                  <Button variant="outline" size="icon" className="border-white/5 bg-white/5 text-white h-10 w-10">
                    <ChevronRight size={18} />
                  </Button>
                </div>
              </div>
              
              <div className="grid grid-cols-7 gap-4 text-center mb-4">
                {["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"].map(day => (
                  <div key={day} className="text-[10px] font-bold text-[#94A3B8] uppercase tracking-[0.2em]">{day}</div>
                ))}
              </div>
              
              <div className="grid grid-cols-7 gap-4">
                {Array.from({ length: 31 }).map((_, i) => {
                  const day = i + 1;
                  const isSelected = day === 7;
                  const hasAvailability = [7, 8, 12, 15, 20].includes(day);
                  
                  return (
                    <button
                      key={day}
                      className={cn(
                        "h-14 rounded-2xl flex items-center justify-center text-sm font-bold transition-all relative group",
                        isSelected ? "bg-[#6366f1] text-white shadow-xl shadow-indigo-500/20" : "text-white/40 hover:bg-white/5 hover:text-white",
                        !hasAvailability && !isSelected && "opacity-20 cursor-not-allowed"
                      )}
                    >
                      {day}
                      {hasAvailability && !isSelected && (
                        <div className="absolute bottom-2 h-1 w-1 rounded-full bg-[#6366f1]" />
                      )}
                    </button>
                  );
                })}
              </div>
            </Card>

            {/* Time Slots */}
            <div className="space-y-6">
              <h3 className="text-xs font-black uppercase tracking-[0.2em] text-[#94A3B8] px-2">Available Time Slots — Mon, Oct 7</h3>
              <div className="grid grid-cols-1 md:grid-cols-5 gap-4">
                {timeSlots.map((slot) => (
                  <button
                    key={slot.time}
                    disabled={!slot.available}
                    onClick={() => setSelectedSlot(slot.time)}
                    className={cn(
                      "h-16 rounded-2xl border flex flex-col items-center justify-center gap-1 transition-all",
                      selectedSlot === slot.time 
                        ? "bg-[#6366f1]/20 border-[#6366f1] text-[#6366f1]" 
                        : slot.available 
                          ? "bg-white/5 border-white/5 text-white hover:border-white/20" 
                          : "bg-white/[0.02] border-white/5 text-white/10 cursor-not-allowed"
                    )}
                  >
                    <Clock size={16} />
                    <span className="text-sm font-bold">{slot.time}</span>
                  </button>
                ))}
              </div>
            </div>

            {/* Video Link & Security */}
            <Card className="bg-gradient-to-br from-indigo-500/10 to-transparent border border-white/5 p-8 rounded-[2.5rem] flex items-center gap-8">
              <div className="h-16 w-16 rounded-3xl bg-[#6366f1] flex items-center justify-center text-white shrink-0 shadow-lg">
                <Video size={32} />
              </div>
              <div className="space-y-1 flex-1">
                <h4 className="text-lg font-bold text-white flex items-center gap-2">
                  Video Link Generated
                  <Badge className="bg-[#10b981]/10 text-[#10b981] border-none text-[10px] font-black uppercase tracking-widest px-2">Secure</Badge>
                </h4>
                <p className="text-sm text-[#94A3B8] leading-relaxed">
                  Secure end-to-end encrypted room. **ID verification required** upon entry for candidate Fatima Hassan.
                </p>
              </div>
              <div className="p-4 rounded-xl bg-white/5 border border-white/5 text-xs font-mono text-[#6366f1]">
                HS-VM-9921-X
              </div>
            </Card>
          </div>

          {/* Right Side: Candidate Context */}
          <div className="col-span-12 lg:col-span-4 space-y-10">
            
            {/* Candidate Quick View */}
            <Card className="bg-[#0F172A] border-white/5 p-8 rounded-[2.5rem] space-y-8">
              <div className="flex flex-col items-center text-center space-y-4">
                <div className="h-24 w-24 rounded-3xl bg-amber-500 flex items-center justify-center text-white text-3xl font-black shadow-xl">
                  FH
                </div>
                <div>
                  <h3 className="text-2xl font-bold text-white">Fatima Hassan</h3>
                  <p className="text-sm text-[#94A3B8]">Lead ML Engineer • Dubai, UAE</p>
                </div>
                <div className="flex gap-2">
                  <Badge className="bg-[#6366f1]/10 text-[#6366f1] border-none px-3 py-1 text-[10px] font-black uppercase tracking-widest">96% Match</Badge>
                  <Badge className="bg-[#10b981]/10 text-[#10b981] border-none px-3 py-1 text-[10px] font-black uppercase tracking-widest flex items-center gap-1">
                    <ShieldCheck size={10} />
                    Verified
                  </Badge>
                </div>
              </div>

              <div className="grid grid-cols-2 gap-4">
                <Button variant="outline" className="border-white/5 bg-white/5 text-white gap-2 rounded-xl h-12">
                  <User size={16} />
                  Profile
                </Button>
                <Button variant="outline" className="border-white/5 bg-white/5 text-white gap-2 rounded-xl h-12">
                  <FileText size={16} />
                  Passport
                </Button>
              </div>
            </Card>

            {/* Preparation Kit */}
            <Card className="bg-[#6366f1] text-white p-8 rounded-[2.5rem] shadow-2xl relative overflow-hidden group">
              <div className="absolute top-0 right-0 p-8 opacity-10">
                <Sparkles size={80} />
              </div>
              <div className="relative space-y-6">
                <h3 className="text-xl font-black leading-tight">Send Interview Prep Kit</h3>
                <p className="text-indigo-100 text-sm opacity-80 leading-relaxed">
                  Include technical requirements, environment access, and ID verification instructions.
                </p>
                <Button className="w-full h-12 bg-white text-[#6366f1] hover:bg-white/90 rounded-xl font-bold gap-2">
                  <Mail size={18} />
                  Email Kit to Fatima
                </Button>
              </div>
            </Card>

            {/* Security Alert */}
            <div className="p-6 rounded-2xl bg-amber-500/10 border border-amber-500/20 flex gap-4">
              <div className="h-10 w-10 rounded-full bg-amber-500/20 flex items-center justify-center text-amber-400 shrink-0">
                <Lock size={20} />
              </div>
              <div className="space-y-1">
                <h4 className="text-xs font-black text-amber-400 uppercase tracking-widest">Integrity Protocol</h4>
                <p className="text-[11px] text-[#94A3B8] leading-relaxed">
                  Live session will be monitored by **HireSignal AI Vigilance** to ensure assessment parity and biometric alignment.
                </p>
              </div>
            </div>
          </div>

        </div>
      </main>

    </div>
  );
}
