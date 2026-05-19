"use client";

import React from "react";
import { Briefcase, ChevronRight, Users, Clock, Plus } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { useQuery } from "@tanstack/react-query";
import { recruiterService } from "@/services/recruiter-service";

export default function PipelinesPage() {
  const { data: jobsResponse, isLoading } = useQuery({
    queryKey: ["recruiterJobs"],
    queryFn: recruiterService.getMyJobs,
  });

  const myJobs = jobsResponse?.data || [];

  return (
    <div className="p-10">
      <div className="max-w-7xl mx-auto space-y-10">
        <header className="flex items-center justify-between">
          <div className="space-y-1">
            <h1 className="text-4xl font-black tracking-tight">Active Pipelines</h1>
            <p className="text-sm text-[#94A3B8] font-medium">Manage your active job postings and candidate flows.</p>
          </div>
          <Button className="bg-[#6366f1] hover:bg-[#4f46e5] text-white rounded-xl h-12 px-6">
            <Plus size={18} className="mr-2" />
            Create New Pipeline
          </Button>
        </header>

        {isLoading ? (
          <div className="grid gap-6 sm:grid-cols-2">
            {[1, 2].map(i => (
              <div key={i} className="h-48 rounded-[2.5rem] bg-white/5 animate-pulse" />
            ))}
          </div>
        ) : (
          <div className="grid gap-6 sm:grid-cols-2">
            {myJobs.length > 0 ? myJobs.map((job: any) => (
              <Card key={job.id} className="bg-[#0F172A] border-white/5 p-8 rounded-[2.5rem] group hover:border-[#6366f1]/30 transition-all cursor-pointer relative overflow-hidden">
                <div className="absolute top-0 right-0 p-8 opacity-0 group-hover:opacity-100 transition-opacity">
                  <ChevronRight size={24} className="text-[#6366f1]" />
                </div>
                <div className="space-y-6">
                  <div className="space-y-1">
                    <h4 className="text-xl font-bold text-white group-hover:text-[#6366f1] transition-colors">{job.title}</h4>
                    <p className="text-xs text-[#94A3B8] font-medium flex items-center gap-2">
                      <div className="h-1.5 w-1.5 rounded-full bg-emerald-500" />
                      {job.location} • {job.postedAt || "Just posted"}
                    </p>
                  </div>
                  <div className="flex items-center gap-8">
                    <div className="space-y-0.5">
                      <div className="text-2xl font-black text-white">{job.applicants || 0}</div>
                      <div className="text-[10px] font-bold text-[#94A3B8] uppercase tracking-widest">Candidates</div>
                    </div>
                    <div className="h-8 w-[1px] bg-white/5" />
                    <div className="space-y-0.5">
                      <div className="text-2xl font-black text-[#6366f1]">92%</div>
                      <div className="text-[10px] font-bold text-[#94A3B8] uppercase tracking-widest">Avg. Match</div>
                    </div>
                  </div>
                  <div className="flex items-center justify-between pt-2">
                    <div className="flex -space-x-3">
                      {[1, 2, 3].map(i => (
                        <div key={i} className="h-8 w-8 rounded-full border-2 border-[#0F172A] bg-white/10" />
                      ))}
                    </div>
                    <Badge variant="outline" className="border-white/10 text-white capitalize">{job.status}</Badge>
                  </div>
                </div>
              </Card>
            )) : (
              <div className="col-span-full py-20 text-center space-y-4 border-2 border-dashed border-white/5 rounded-[3rem]">
                <div className="h-16 w-16 rounded-full bg-white/5 flex items-center justify-center text-[#94A3B8] mx-auto">
                  <Briefcase size={32} />
                </div>
                <div className="space-y-1">
                  <p className="text-white font-bold">No active pipelines found</p>
                  <p className="text-sm text-[#94A3B8]">Start by creating your first job posting to see candidate signals.</p>
                </div>
                <Button variant="outline" className="border-white/10 text-white">Create Pipeline</Button>
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  );
}
