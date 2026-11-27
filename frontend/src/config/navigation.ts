import { Activity, LayoutDashboard, Server, Settings, Workflow } from "lucide-react";

import type { NavItem } from "@/types/navigation";

export const primaryNavigation: readonly NavItem[] = [
  { title: "Dashboard", href: "/dashboard", icon: LayoutDashboard },
  { title: "Workflows", href: "/workflows", icon: Workflow },
  { title: "Executions", href: "/executions", icon: Activity },
  { title: "Workers", href: "/workers", icon: Server },
];

export const secondaryNavigation: readonly NavItem[] = [
  { title: "Settings", href: "/settings", icon: Settings },
];
