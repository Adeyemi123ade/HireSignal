"use client";

import * as React from "react";
import { Badge } from "@/components/ui/badge";
import { User, Eye, Video } from "lucide-react";
import { cn } from "@/lib/utils";

export function IntegrityMonitor() {
  return (
    <div className="relative aspect-video w-full max-w-[280px] rounded-lg overflow-hidden bg-slate-900 border border-border/50 group">
      {/* Webcam Placeholder */}
      <div className="absolute inset-0 flex items-center justify-center">
        <User size={48} className="text-slate-700 opacity-50 group-hover:scale-110 transition-transform duration-500" />
      </div>
      
      {/* Scanners / AI Overlays */}
      <div className="absolute inset-0 border-[0.5px] border-emerald-500/20 pointer-events-none" />
      <div className="absolute top-2 left-2 flex flex-col gap-1">
        <Badge variant="success" className="h-5 px-1.5 bg-emerald-500/10 text-[10px] backdrop-blur-md border-emerald-500/20">
          <Eye size={10} className="mr-1" />
          TRACKING
        </Badge>
        <Badge variant="outline" className="h-5 px-1.5 bg-slate-900/50 text-[10px] backdrop-blur-md border-white/10 text-white">
          <Video size={10} className="mr-1" />
          HD STREAM
        </Badge>
      </div>
      
      {/* Pulse Effect */}
      <div className="absolute bottom-2 right-2 flex items-center gap-1.5">
        <div className="h-1.5 w-1.5 rounded-full bg-emerald-500 animate-pulse" />
        <span className="text-[10px] font-mono text-emerald-500">LIVE</span>
      </div>
      
      {/* Corner Brackets */}
      <div className="absolute top-0 left-0 w-2 h-2 border-t border-l border-emerald-500/50" />
      <div className="absolute top-0 right-0 w-2 h-2 border-t border-r border-emerald-500/50" />
      <div className="absolute bottom-0 left-0 w-2 h-2 border-b border-l border-emerald-500/50" />
      <div className="absolute bottom-0 right-0 w-2 h-2 border-b border-r border-emerald-500/50" />
    </div>
  );
}
