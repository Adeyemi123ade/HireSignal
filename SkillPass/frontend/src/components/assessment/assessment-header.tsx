"use client";

import * as React from "react";
import { Progress } from "@/components/ui/progress";
import { Badge } from "@/components/ui/badge";
import { Shield, Clock, AlertCircle } from "lucide-react";

interface AssessmentHeaderProps {
  title: string;
  currentStep: number;
  totalSteps: number;
  timeRemaining?: string;
  isIntegrityOk?: boolean;
}

export function AssessmentHeader({
  title,
  currentStep,
  totalSteps,
  timeRemaining,
  isIntegrityOk = true
}: AssessmentHeaderProps) {
  const progressValue = (currentStep / totalSteps) * 100;

  return (
    <div className="flex flex-col space-y-4 mb-8">
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-4">
          <h2 className="text-xl font-bold text-heading">{title}</h2>
          <Badge variant="secondary">Step {currentStep} of {totalSteps}</Badge>
        </div>
        
        <div className="flex items-center gap-6">
          {timeRemaining && (
            <div className="flex items-center gap-2 text-sm font-mono text-muted-foreground">
              <Clock size={16} />
              {timeRemaining}
            </div>
          )}
          
          <div className="flex items-center gap-2">
            <Shield size={16} className={isIntegrityOk ? "text-emerald-500" : "text-destructive"} />
            <span className="text-xs font-medium uppercase tracking-wider text-muted-foreground">
              {isIntegrityOk ? "Integrity Secure" : "Warning: Interruption Detected"}
            </span>
          </div>
        </div>
      </div>
      
      <Progress value={progressValue} className="h-1.5" />
    </div>
  );
}
