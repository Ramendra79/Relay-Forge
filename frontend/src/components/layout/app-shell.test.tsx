import { fireEvent, render, screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";

import { AppShell } from "./app-shell";

vi.mock("next/navigation", () => ({
  usePathname: () => "/workflows",
  useRouter: () => ({ push: vi.fn(), replace: vi.fn(), prefetch: vi.fn() }),
}));

vi.mock("@/features/system/hooks/use-system-status", () => ({
  useSystemStatus: () => ({ connectivity: "online", data: { service: "relayforge-backend", version: "test" } }),
}));

describe("AppShell", () => {
  it("renders navigation, top bar and page content", () => {
    render(
      <AppShell>
        <p>Page content</p>
      </AppShell>,
    );

    const nav = screen.getByRole("complementary", { name: "Main navigation" });
    for (const label of ["Dashboard", "Workflows", "Executions", "Workers", "Settings"]) {
      expect(nav).toHaveTextContent(label);
    }
    expect(screen.getByRole("link", { name: "Workflows" })).toHaveAttribute("aria-current", "page");
    expect(screen.getByText("API online")).toBeInTheDocument();
    expect(screen.getByRole("main")).toHaveTextContent("Page content");
  });

  it("collapses and expands the sidebar", () => {
    render(
      <AppShell>
        <p>Page content</p>
      </AppShell>,
    );

    const toggle = screen.getByRole("button", { name: "Collapse sidebar" });
    expect(toggle).toHaveAttribute("aria-expanded", "true");

    fireEvent.click(toggle);

    expect(screen.getByRole("button", { name: "Expand sidebar" })).toHaveAttribute(
      "aria-expanded",
      "false",
    );
    expect(screen.getByRole("complementary", { name: "Main navigation" })).toHaveAttribute(
      "data-collapsed",
      "true",
    );
  });
});
