"use client";

import { Zap } from "lucide-react";
import Link from "next/link";
import { usePathname } from "next/navigation";

import { env } from "@/config/env";
import { primaryNavigation, secondaryNavigation } from "@/config/navigation";
import { cn } from "@/lib/utils";
import { useUiStore } from "@/stores/ui-store";
import type { NavItem } from "@/types/navigation";

export const SIDEBAR_ID = "app-sidebar";

function isActive(pathname: string, href: string): boolean {
  return pathname === href || pathname.startsWith(`${href}/`);
}

function NavLink({ item, collapsed, active }: { item: NavItem; collapsed: boolean; active: boolean }) {
  const Icon = item.icon;
  return (
    <Link
      href={item.href}
      aria-current={active ? "page" : undefined}
      title={collapsed ? item.title : undefined}
      className={cn(
        "flex h-9 items-center gap-3 rounded-md px-3 text-sm font-medium transition-colors",
        "text-sidebar-foreground/80 hover:bg-sidebar-accent hover:text-sidebar-accent-foreground",
        "focus-visible:ring-2 focus-visible:ring-sidebar-ring focus-visible:outline-none",
        active && "bg-sidebar-accent text-sidebar-accent-foreground",
        collapsed && "justify-center px-0",
        "max-md:justify-center max-md:px-0",
      )}
    >
      <Icon className="size-4 shrink-0" aria-hidden="true" />
      <span className={cn(collapsed && "sr-only", "max-md:sr-only")}>{item.title}</span>
    </Link>
  );
}

export function Sidebar() {
  const pathname = usePathname() ?? "";
  const collapsed = useUiStore((state) => state.sidebarCollapsed);

  return (
    <aside
      id={SIDEBAR_ID}
      aria-label="Main navigation"
      data-collapsed={collapsed}
      className={cn(
        "sticky top-0 flex h-svh shrink-0 flex-col border-r border-sidebar-border bg-sidebar transition-[width] duration-200",
        collapsed ? "w-16" : "w-64",
        "max-md:w-16",
      )}
    >
      <div
        className={cn(
          "flex h-14 items-center gap-2 border-b border-sidebar-border px-4",
          collapsed && "justify-center px-0",
          "max-md:justify-center max-md:px-0",
        )}
      >
        <div className="flex size-8 items-center justify-center rounded-md bg-sidebar-primary text-sidebar-primary-foreground">
          <Zap className="size-4" aria-hidden="true" />
        </div>
        <span className={cn("font-semibold", collapsed && "sr-only", "max-md:sr-only")}>
          {env.NEXT_PUBLIC_APP_NAME}
        </span>
      </div>

      <nav className="flex flex-1 flex-col justify-between gap-4 p-2">
        <ul className="space-y-1">
          {primaryNavigation.map((item) => (
            <li key={item.href}>
              <NavLink item={item} collapsed={collapsed} active={isActive(pathname, item.href)} />
            </li>
          ))}
        </ul>
        <ul className="space-y-1">
          {secondaryNavigation.map((item) => (
            <li key={item.href}>
              <NavLink item={item} collapsed={collapsed} active={isActive(pathname, item.href)} />
            </li>
          ))}
        </ul>
      </nav>
    </aside>
  );
}
