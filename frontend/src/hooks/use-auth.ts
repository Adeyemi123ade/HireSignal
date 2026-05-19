"use client";

import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { authService } from "@/services/auth-service";
import { useRouter } from "next/navigation";
import { supabase } from "@/lib/supabase";
import { useEffect } from "react";

export function useAuth() {
  const queryClient = useQueryClient();
  const router = useRouter();

  // Handle Supabase Auth State Changes
  useEffect(() => {
    const { data: { subscription } } = supabase.auth.onAuthStateChange((event, session) => {
      if (event === 'SIGNED_IN') {
        queryClient.invalidateQueries({ queryKey: ["currentUser"] });
      }
      if (event === 'SIGNED_OUT') {
        queryClient.setQueryData(["currentUser"], null);
        router.push("/login");
      }
    });

    return () => subscription.unsubscribe();
  }, [queryClient, router]);

  const { data: user, isLoading, isError } = useQuery({
    queryKey: ["currentUser"],
    queryFn: authService.getCurrentUser,
    retry: false,
  });

  const loginMutation = useMutation({
    mutationFn: authService.login,
    onSuccess: (response) => {
      queryClient.setQueryData(["currentUser"], response.user);
      const role = response.user.role;
      if (role === 'RECRUITER') {
        router.push("/recruiter/dashboard");
      } else if (role === 'ADMIN') {
        router.push("/admin/dashboard");
      } else {
        router.push("/dashboard");
      }
    },
  });

  const registerMutation = useMutation({
    mutationFn: authService.register,
    onSuccess: () => {
      router.push("/login?registered=true");
    },
  });

  const loginWithOAuthMutation = useMutation({
    mutationFn: (provider: 'google' | 'github') => authService.signInWithOAuth(provider),
  });

  const logoutMutation = useMutation({
    mutationFn: authService.logout,
    onSuccess: () => {
      queryClient.setQueryData(["currentUser"], null);
      router.push("/login");
    },
  });

  return {
    user,
    isLoading,
    isError,
    login: loginMutation.mutate,
    loginWithOAuth: loginWithOAuthMutation.mutate,
    register: registerMutation.mutate,
    logout: logoutMutation.mutate,
    isLoggingIn: loginMutation.isPending,
    isRegistering: registerMutation.isPending,
  };
}
