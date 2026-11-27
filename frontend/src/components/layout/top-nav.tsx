"use client";

import { PanelLeftClose, PanelLeftOpen } from "lucide-react";

import { Button } from "@/components/ui/button";
import { BackendStatusIndicator } from "@/features/system/components/backend-status-indicator";
import { useUiStore } from "@/stores/ui-store";

import { SIDEBAR_ID } from "./sidebar";
import { ThemeToggle } from "./theme-toggle";

export function TopNav() {
  const collapsed = useUiStore((state) => state.sidebarCollapsed);
  const toggleSidebar = useUiStore((state) => state.toggleSidebar);

  return (
    <header className="sticky top-0 z-10 flex h-14 items-center justify-between gap-4 border-b bg-background/80 px-4 backdrop-blur supports-[backdrop-filter]:bg-background/60">
      <Button
        variant="ghost"
        size="icon"
        onClick={toggleSidebar}
        aria-controls={SIDEBAR_ID}
        aria-expanded={!collapsed}
        aria-label={collapsed ? "Expand sidebar" : "Collapse sidebar"}
        className="max-md:hidden"
      >
        {collapsed ? <PanelLeftOpen aria-hidden="true" /> : <PanelLeftClose aria-hidden="true" />}
      </Button>
      <div className="ml-auto flex items-center gap-2">
        <BackendStatusIndicator />
        <ThemeToggle />
      </div>
    </header>
  );
}
