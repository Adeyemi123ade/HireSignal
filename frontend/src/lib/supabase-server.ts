import { createClient } from '@supabase/supabase-js';

/**
 * Supabase Admin Client
 * WARNING: This client bypasses Row Level Security (RLS).
 * ONLY use this in Server Actions or Edge Functions.
 * NEVER expose this to the browser.
 */
export const supabaseAdmin = createClient(
  process.env.NEXT_PUBLIC_SUPABASE_URL!,
  process.env.SUPABASE_SERVICE_ROLE_KEY! // This must be added to your .env
);

/**
 * Standard Server Client (respects RLS based on user session)
 * Use this for most server-side data fetching.
 */
export const createServerClient = (accessToken?: string) => {
  return createClient(
    process.env.NEXT_PUBLIC_SUPABASE_URL!,
    process.env.NEXT_PUBLIC_SUPABASE_ANON_KEY!,
    {
      global: {
        headers: {
          Authorization: accessToken ? `Bearer ${accessToken}` : undefined,
        },
      },
    }
  );
};
