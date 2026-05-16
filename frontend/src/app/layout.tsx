import type { Metadata } from "next";
import { Geist, Geist_Mono, Inter, JetBrains_Mono } from "next/font/google";
import "./globals.css";
import { QueryProvider } from "@/providers/query-provider";

const geistSans = Geist({
  variable: "--font-geist-sans",
  subsets: ["latin"],
});

const geistMono = Geist_Mono({
  variable: "--font-geist-mono",
  subsets: ["latin"],
});

const inter = Inter({
  variable: "--font-inter",
  subsets: ["latin"],
});

const jetbrainsMono = JetBrains_Mono({
  variable: "--font-jetbrains-mono",
  subsets: ["latin"],
});

export const metadata: Metadata = {
  title: "HireSignal | AI-Powered Trust Intelligence",
  description: "Verify professional competency and improve recruiter confidence with AI-driven hiring intelligence.",
};

import { AIAssistant } from "@/components/shared/ai-assistant";

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="en" className="dark" suppressHydrationWarning>
      <body
        className={`${geistSans.variable} ${inter.variable} ${jetbrainsMono.variable} antialiased selection:bg-indigo-500/30`}
        suppressHydrationWarning
      >
        <QueryProvider>
          {children}
          <AIAssistant />
        </QueryProvider>
      </body>
    </html>
  );
}
