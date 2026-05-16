"use client";

import * as React from "react";
import Link from "next/link";
import { usePathname } from "next/navigation";
import { 
  LayoutDashboard, 
  ShieldCheck, 
  Award, 
  UserCircle, 
  Settings, 
  Zap,
  ChevronLeft,
  ChevronRight,
  LogOut,
  Bell,
  Search
} from "lucide-react";
import { cn } from "@/lib/utils";
import { Button } from "@/components/ui/button";

const navItems = [
  { icon: LayoutDashboard, label: "Dashboard", href: "/dashboard" },
  { icon: ShieldCheck, label: "Assessments", href: "/assessments" },
  { icon: Award, label: "Certificates", href: "/certificate" },
  { icon: UserCircle, label: "Skill Passport", href: "/passport/1" },
  { icon: Settings, label: "Settings", href: "/settings" },
];

import { useAuth } from "@/hooks/use-auth";

export function Sidebar() {
  const pathname = usePathname();
  const [isCollapsed, setIsCollapsed] = React.useState(false);
  const { user, logout } = useAuth();

  return (
    <aside 
      className={cn(
        "relative h-screen bg-[#0c1324] border-r border-white/5 transition-all duration-300 flex flex-col z-40",
        isCollapsed ? "w-20" : "w-72"
      )}
    >
      {/* Sidebar Header */}
      <div className="h-20 flex items-center px-6 border-b border-white/5">
        <div className="flex items-center gap-3">
          <div className="h-8 w-8 rounded-lg bg-[#6366f1] flex items-center justify-center text-white shadow-[0_0_15px_rgba(99,102,241,0.3)] shrink-0">
            <Zap size={20} fill="currentColor" />
          </div>
          {!isCollapsed && (
            <span className="text-lg font-black tracking-tighter text-white">HIRESIGNAL</span>
          )}
        </div>
      </div>

      {/* Navigation Links */}
      <nav className="flex-1 px-3 py-8 space-y-2">
        {navItems.map((item) => {
          const isActive = pathname === item.href;
          return (
            <Link 
              key={item.href} 
              href={item.href}
              className={cn(
                "flex items-center gap-3 px-3 py-3 rounded-xl transition-all group",
                isActive 
                  ? "bg-[#6366f1] text-white shadow-lg shadow-indigo-500/20" 
                  : "text-[#94A3B8] hover:bg-white/5 hover:text-white"
              )}
            >
              <item.icon size={22} className={cn(isActive ? "text-white" : "group-hover:text-white")} />
              {!isCollapsed && <span className="text-sm font-bold">{item.label}</span>}
            </Link>
          );
        })}
      </nav>

      {/* User & Actions Footer */}
      <div className="p-4 border-t border-white/5 space-y-4">
        {!isCollapsed && (
          <div className="p-4 rounded-2xl bg-white/5 border border-white/5 space-y-3">
            <div className="flex items-center gap-3">
              <div className="h-10 w-10 rounded-full bg-indigo-500/20 flex items-center justify-center text-[#6366f1] font-bold">
                {user?.name?.[0] || "U"}
              </div>
              <div className="flex-1 min-w-0">
                <p className="text-sm font-bold text-white truncate">{user?.name || "User"}</p>
                <p className="text-[10px] font-bold text-[#10b981] uppercase tracking-widest">{user?.roles?.[0]?.replace('ROLE_', '') || "CANDIDATE"}</p>
              </div>
            </div>
            <Button 
              variant="ghost" 
              onClick={() => logout()}
              className="w-full justify-start h-8 px-2 text-xs text-[#94A3B8] hover:text-white hover:bg-white/5"
            >
              <LogOut size={14} className="mr-2" />
              Sign Out
            </Button>
          </div>
        )}
        
        <button 
          onClick={() => setIsCollapsed(!isCollapsed)}
          className="w-full flex items-center justify-center h-10 rounded-lg text-[#94A3B8] hover:bg-white/5 hover:text-white transition-colors"
        >
          {isCollapsed ? <ChevronRight size={20} /> : <ChevronLeft size={20} />}
        </button>
      </div>
    </aside>
  );
}
