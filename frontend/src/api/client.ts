export interface ApiResponse<T> {
  code: string;
  message: string;
  data: T | null;
}
export function parseApiResponse<T>(value: unknown): T {
  const body = value as ApiResponse<T>;
  if (!body || typeof body !== "object" || body.code !== "OK") {
    throw new Error("Unexpected API response");
  }
  if (body.data === null || body.data === undefined) {
    throw new Error("Missing API response data");
  }
  return body.data;
}
export async function getHealth(): Promise<{ status: string }> {
  const response = await fetch("/api/v1/health");
  if (!response.ok) {
    throw new Error("Health check failed");
  }
  return parseApiResponse<{ status: string }>(await response.json());
}
