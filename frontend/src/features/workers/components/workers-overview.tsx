import { Server } from "lucide-react";

import { EmptyState } from "@/components/common/empty-state";
import { PageHeader } from "@/components/common/page-header";

export function WorkersOverview() {
  return (
    <>
      <PageHeader title="Workers" description="Worker runtimes that execute workflow steps." />
      <EmptyState
        icon={Server}
        title="No workers registered"
        description="Workers will appear here once they register and send heartbeats."
      />
    </>
  );
}
