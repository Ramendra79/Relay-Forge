import type { Metadata } from "next";

import { WorkflowsOverview } from "@/features/workflows/components/workflows-overview";

export const metadata: Metadata = { title: "Workflows" };

export default function WorkflowsPage() {
  return <WorkflowsOverview />;
}
