import type { Metadata } from "next";

import { ExecutionsOverview } from "@/features/executions/components/executions-overview";

export const metadata: Metadata = { title: "Executions" };

export default function ExecutionsPage() {
  return <ExecutionsOverview />;
}
