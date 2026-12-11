import { render, screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import App from "./App";
describe("App", () => {
  it("shows the library shell and health status", async () => {
    vi.stubGlobal("fetch", vi.fn().mockResolvedValue({
      ok: true,
      json: async () => ({ code: "OK", message: "ok", data: { status: "ok" } }),
    }));
    render(<App />);
    expect(screen.getByRole("heading", { name: "Library" })).toBeTruthy();
    expect(await screen.findByText("Health: ok")).toBeTruthy();
    vi.unstubAllGlobals();
  });
});
