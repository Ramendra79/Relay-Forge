import type { Metadata } from "next";

import { WorkersOverview } from "@/features/workers/components/workers-overview";

export const metadata: Metadata = { title: "Workers" };

export default function WorkersPage() {
  return <WorkersOverview />;
}
