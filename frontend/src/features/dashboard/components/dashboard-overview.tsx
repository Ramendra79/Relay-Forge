import { BarChart3 } from "lucide-react";

import { EmptyState } from "@/components/common/empty-state";
import { PageHeader } from "@/components/common/page-header";
import { BackendStatusCard } from "@/features/system/components/backend-status-card";

/**
 * Dashboard placeholder. Shows only live, real information (backend connectivity). Execution
 * metrics appear here once the execution module produces them; no mock numbers are displayed.
 */
export function DashboardOverview() {
  return (
    <>
      <PageHeader title="Dashboard" description="Platform overview." />
      <div className="grid gap-6 lg:grid-cols-2">
        <BackendStatusCard />
        <EmptyState
          icon={BarChart3}
          title="No execution data yet"
          description="Run and failure metrics will appear here once workflows start executing."
          className="min-h-full"
        />
      </div>
    </>
  );
}
