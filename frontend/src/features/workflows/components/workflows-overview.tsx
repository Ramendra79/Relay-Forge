import { Workflow } from "lucide-react";

import { EmptyState } from "@/components/common/empty-state";
import { PageHeader } from "@/components/common/page-header";

export function WorkflowsOverview() {
  return (
    <>
      <PageHeader title="Workflows" description="Define and version automated workflows." />
      <EmptyState
        icon={Workflow}
        title="No workflows yet"
        description="Workflow definitions become available with the workflow module."
      />
    </>
  );
}
