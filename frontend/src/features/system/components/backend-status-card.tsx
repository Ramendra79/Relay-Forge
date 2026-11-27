"use client";

import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Skeleton } from "@/components/ui/skeleton";
import { env } from "@/config/env";
import { getErrorMessage } from "@/services/api/api-error";

import { useSystemStatus } from "../hooks/use-system-status";

/** Detailed backend connectivity, based only on the live response of GET /system/status. */
export function BackendStatusCard() {
  const { connectivity, data, error, refetch, isFetching, dataUpdatedAt } = useSystemStatus();

  return (
    <Card>
      <CardHeader>
        <CardTitle>Backend connectivity</CardTitle>
        <CardDescription className="break-all">{env.NEXT_PUBLIC_API_BASE_URL}</CardDescription>
      </CardHeader>
      <CardContent className="space-y-4">
        {connectivity === "checking" ? (
          <div className="space-y-2">
            <Skeleton className="h-4 w-32" />
            <Skeleton className="h-4 w-48" />
          </div>
        ) : null}

        {connectivity === "online" && data ? (
          <dl className="grid grid-cols-[auto_1fr] gap-x-6 gap-y-2 text-sm">
            <dt className="text-muted-foreground">Status</dt>
            <dd>
              <Badge className="bg-success text-white">{data.status}</Badge>
            </dd>
            <dt className="text-muted-foreground">Service</dt>
            <dd className="font-mono">{data.service}</dd>
            <dt className="text-muted-foreground">Version</dt>
            <dd className="font-mono">{data.version}</dd>
            <dt className="text-muted-foreground">Last checked</dt>
            <dd>{new Date(dataUpdatedAt).toLocaleTimeString()}</dd>
          </dl>
        ) : null}

        {connectivity === "offline" ? (
          <div className="space-y-3">
            <Badge variant="destructive">Unreachable</Badge>
            <p className="text-sm text-muted-foreground">{getErrorMessage(error)}</p>
            <Button
              variant="outline"
              size="sm"
              onClick={() => void refetch()}
              disabled={isFetching}
            >
              {isFetching ? "Retrying…" : "Retry"}
            </Button>
          </div>
        ) : null}
      </CardContent>
    </Card>
  );
}
