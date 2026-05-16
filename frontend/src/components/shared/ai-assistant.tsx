"use client";

import * as React from "react";
import { motion, AnimatePresence } from "framer-motion";
import { Sparkles, X, MessageSquare, Send, Zap } from "lucide-react";
import { cn } from "@/lib/utils";
import { Button } from "@/components/ui/button";

export function AIAssistant() {
  const [isOpen, setIsOpen] = React.useState(false);
  const [message, setMessage] = React.useState("");

  return (
    <div className="fixed bottom-8 right-8 z-[100]">
      <AnimatePresence>
        {isOpen && (
          <motion.div
            initial={{ opacity: 0, scale: 0.9, y: 20 }}
            animate={{ opacity: 1, scale: 1, y: 0 }}
            exit={{ opacity: 0, scale: 0.9, y: 20 }}
            className="absolute bottom-20 right-0 w-80 md:w-96 bg-[#0c1324]/90 backdrop-blur-2xl border border-white/10 rounded-[2.5rem] shadow-2xl overflow-hidden"
          >
            {/* Header */}
            <div className="p-6 bg-gradient-to-r from-[#6366f1]/20 to-[#38bdf8]/20 border-b border-white/5 flex items-center justify-between">
              <div className="flex items-center gap-3">
                <div className="h-10 w-10 rounded-xl overflow-hidden bg-[#0c1324] border border-white/10 flex items-center justify-center">
                  <img 
                    src="/ai_assistant_avatar_1778885025183.png" 
                    alt="AI Assistant" 
                    className="h-full w-full object-cover"
                  />
                </div>
                <div>
                  <h4 className="text-sm font-black text-white uppercase tracking-widest">Signal AI</h4>
                  <p className="text-[10px] font-bold text-[#10b981] uppercase tracking-tighter flex items-center gap-1.5">
                    <div className="h-1.5 w-1.5 rounded-full bg-[#10b981] animate-pulse" />
                    Online & Analyzing
                  </p>
                </div>
              </div>
              <button 
                onClick={() => setIsOpen(false)}
                className="h-8 w-8 rounded-full bg-white/5 flex items-center justify-center text-[#94A3B8] hover:text-white transition-colors"
              >
                <X size={16} />
              </button>
            </div>

            {/* Chat Content */}
            <div className="h-96 p-6 overflow-y-auto space-y-6 custom-scrollbar">
              <div className="flex gap-3">
                <div className="h-8 w-8 rounded-lg overflow-hidden shrink-0 border border-white/10">
                  <img 
                    src="/ai_assistant_avatar_1778885025183.png" 
                    alt="AI" 
                    className="h-full w-full object-cover"
                  />
                </div>
                <div className="p-4 rounded-2xl bg-white/5 border border-white/5 text-sm text-[#dce1fb] leading-relaxed">
                  Greetings. I'm Signal AI. I've analyzed your current session. Everything is looking intentional and premium. How can I assist with your recruitment intelligence today?
                </div>
              </div>
            </div>

            {/* Input */}
            <div className="p-6 border-t border-white/5 bg-white/[0.01]">
              <div className="relative">
                <input 
                  type="text" 
                  value={message}
                  onChange={(e) => setMessage(e.target.value)}
                  placeholder="Ask Signal AI..."
                  className="w-full bg-[#020617] border border-white/5 rounded-2xl py-3 pl-4 pr-12 text-sm text-white focus:outline-none focus:border-[#6366f1] transition-all shadow-inner"
                />
                <button className="absolute right-2 top-1/2 -translate-y-1/2 h-8 w-8 rounded-xl bg-[#6366f1] flex items-center justify-center text-white hover:bg-[#4f46e5] transition-colors shadow-lg shadow-indigo-500/20">
                  <Send size={14} />
                </button>
              </div>
            </div>
          </motion.div>
        )}
      </AnimatePresence>

      <motion.button
        whileHover={{ scale: 1.05 }}
        whileTap={{ scale: 0.95 }}
        onClick={() => setIsOpen(!isOpen)}
        className={cn(
          "h-16 w-16 rounded-[2rem] flex items-center justify-center shadow-2xl transition-all duration-500 relative group overflow-hidden",
          isOpen ? "bg-white text-[#0c1324]" : "bg-[#6366f1] text-white shadow-indigo-500/40"
        )}
      >
        <div className="absolute inset-0 bg-gradient-to-tr from-transparent via-white/10 to-transparent translate-x-[-100%] group-hover:translate-x-[100%] transition-transform duration-1000" />
        
        {isOpen ? (
          <X size={28} />
        ) : (
          <div className="relative h-full w-full flex items-center justify-center">
             <img 
                src="/ai_assistant_avatar_1778885025183.png" 
                alt="AI Assistant" 
                className="h-full w-full object-cover scale-125 group-hover:scale-150 transition-transform duration-500"
              />
              <div className="absolute inset-0 bg-indigo-500/20 mix-blend-overlay" />
          </div>
        )}
      </motion.button>
    </div>
  );
}
