import type { Metadata } from "next";
import type { ReactNode } from "react";
import "./globals.css";

export const metadata: Metadata = {
  title: "PieroloAI Analyzer | Institutional Chart Intelligence",
  description: "Evidence-led multi-timeframe SMC/ICT chart analysis with Premium–Discount validation.",
};

export default function RootLayout({ children }: Readonly<{ children: ReactNode }>) {
  return <html lang="en"><body>{children}</body></html>;
}
