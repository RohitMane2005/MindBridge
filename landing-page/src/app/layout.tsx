import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "MindBridge — Your Emotional Support Companion in Marathi",
  description:
    "India's first Marathi AI emotional wellness companion on WhatsApp. No app install needed. Support for exam stress, career anxiety, loneliness — in your language.",
  keywords: [
    "MindBridge",
    "Marathi mental health",
    "emotional support",
    "WhatsApp wellness",
    "Maharashtra youth",
    "exam stress support",
    "career anxiety help",
    "AI companion",
    "mental wellness India",
  ],
  openGraph: {
    title: "MindBridge — Your Emotional Support Companion in Marathi",
    description:
      "AI emotional support on WhatsApp, in Marathi. No app install. Free. 🧡",
    type: "website",
    locale: "en_IN",
  },
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="en">
      <body>{children}</body>
    </html>
  );
}
