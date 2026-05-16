"use client";

import * as React from "react";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Textarea } from "@/components/ui/textarea";
import { Badge } from "@/components/ui/badge";
import { Brain, Code2, MessageSquare } from "lucide-react";

interface QuestionCardProps {
  type: "mcq" | "scenario" | "video" | "technical";
  question: string;
  context?: string;
  onResponseChange?: (value: string) => void;
}

export function QuestionCard({ type, question, context, onResponseChange }: QuestionCardProps) {
  return (
    <Card className="bg-card/50 border-border/50">
      <CardHeader className="flex flex-row items-start gap-4 space-y-0">
        <div className="mt-1 h-8 w-8 rounded-lg bg-primary/10 flex items-center justify-center text-primary">
          {type === "technical" && <Code2 size={18} />}
          {type === "scenario" && <Brain size={18} />}
          {type === "video" && <MessageSquare size={18} />}
        </div>
        <div className="flex-1 space-y-1">
          <div className="flex items-center gap-2">
            <Badge variant="outline" className="uppercase text-[10px] tracking-wider">
              {type}
            </Badge>
          </div>
          <CardTitle className="text-xl leading-relaxed text-heading">
            {question}
          </CardTitle>
        </div>
      </CardHeader>
      <CardContent className="space-y-6">
        {context && (
          <div className="rounded-md bg-slate-900 p-4 font-mono text-sm text-sky-400 overflow-x-auto whitespace-pre">
            {context}
          </div>
        )}
        
        <div className="space-y-2">
          <label className="text-sm font-medium text-muted-foreground">
            {type === "video" ? "Recording Transcript Preview" : "Your Reasoning"}
          </label>
          <Textarea 
            placeholder="Identify the primary bottleneck and explain your reasoning in 2-3 sentences..."
            className="min-h-[120px] bg-background/50 focus:bg-background transition-colors"
            onChange={(e) => onResponseChange?.(e.target.value)}
          />
        </div>
      </CardContent>
    </Card>
  );
}
