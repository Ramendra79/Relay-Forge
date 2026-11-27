import type { Metadata, Viewport } from "next";
import type { ReactNode } from "react";

import { env } from "@/config/env";

import { AppProviders } from "./providers/app-providers";

import "@/styles/globals.css";

export const metadata: Metadata = {
  title: {
    default: env.NEXT_PUBLIC_APP_NAME,
    template: `%s · ${env.NEXT_PUBLIC_APP_NAME}`,
  },
  description: "Distributed, fault-tolerant workflow orchestration and job execution.",
  robots: { index: false, follow: false },
};

export const viewport: Viewport = {
  themeColor: [
    { media: "(prefers-color-scheme: light)", color: "#ffffff" },
    { media: "(prefers-color-scheme: dark)", color: "#0a0a0a" },
  ],
};

export default function RootLayout({ children }: { children: ReactNode }) {
  return (
    // next-themes sets the theme class before hydration, so the attribute intentionally differs.
    <html lang="en" suppressHydrationWarning>
      <body className="min-h-svh font-sans">
        <AppProviders>{children}</AppProviders>
      </body>
    </html>
  );
}
