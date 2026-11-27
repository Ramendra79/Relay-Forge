import { Activity } from "lucide-react";

import { EmptyState } from "@/components/common/empty-state";
import { PageHeader } from "@/components/common/page-header";

export function ExecutionsOverview() {
  return (
    <>
      <PageHeader title="Executions" description="Monitor workflow runs and their steps." />
      <EmptyState
        icon={Activity}
        title="No executions yet"
        description="Workflow runs will be listed here with their status, duration and retries."
      />
    </>
  );
}
