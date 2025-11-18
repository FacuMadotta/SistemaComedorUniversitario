import { useEffect, useRef, useState, useCallback } from "react";
import { BASE_API_URL } from "@/config/app-query-client";
import { getUserById } from "@/services/UserServices";

type Status = "idle" | "pending" | "confirmed" | "error" | "cancelled";

export function useEmailConfirmation() {
  const [status, setStatus] = useState<Status>("idle");
  const [error, setError] = useState<string | null>(null);
  const intervalRef = useRef<number | null>(null);

  useEffect(() => {
    return () => {
      if (intervalRef.current) window.clearInterval(intervalRef.current);
    };
  }, []);

  const start = useCallback(async (expectedEmail: string, getAccessToken: () => Promise<string>, opts?: { intervalMs?: number; timeoutMs?: number }, onConfirmed?: () => void) => {
    setStatus("pending");
    setError(null);

    const intervalMs = opts?.intervalMs ?? 3000;
    const timeoutMs = opts?.timeoutMs ?? 1000 * 60 * 5; // 5 minutes

    let elapsed = 0;

    const checkOnce = async (): Promise<boolean> => {
      try {
        const token = await getAccessToken();
        const data = await getUserById(token);

        // Prefer explicit flag if backend provides it
        // @ts-ignore
        if (data.email_verified === true && data.username === expectedEmail) {
          setStatus("confirmed");
          onConfirmed?.();
          return true;
        }

        // Fallback: if username changed back or other heuristics
        if (data.username === expectedEmail && data.email_verified === undefined) {
          // assume confirmed only if backend doesn't expose the flag
          setStatus("confirmed");
          onConfirmed?.();
          return true;
        }

        return false;
      } catch (err: any) {
        setError(err?.message || String(err));
        setStatus("error");
        if (intervalRef.current) {
          window.clearInterval(intervalRef.current);
          intervalRef.current = null;
        }
        return false;
      }
    };

    // run immediately
    const first = await checkOnce();
    if (first) return;

    intervalRef.current = window.setInterval(async () => {
      elapsed += intervalMs;
      if (elapsed >= timeoutMs) {
        setStatus("error");
        setError("Timeout esperando la confirmación del email");
        if (intervalRef.current) {
          window.clearInterval(intervalRef.current);
          intervalRef.current = null;
        }
        return;
      }

      const confirmed = await checkOnce();
      if (confirmed) {
        if (intervalRef.current) {
          window.clearInterval(intervalRef.current);
          intervalRef.current = null;
        }
      }
    }, intervalMs);
  }, []);

  const stop = useCallback(() => {
    if (intervalRef.current) window.clearInterval(intervalRef.current);
    intervalRef.current = null;
    setStatus("cancelled");
  }, []);

  const resend = useCallback(async (email: string) => {
    try {
      const res = await fetch(`${BASE_API_URL}/users/resend-verification?email=${encodeURIComponent(email)}`, {
        method: "PATCH",
        headers: { "Content-Type": "application/json" },
      });
      const data = await res.json().catch(() => ({ message: "Error desconocido" }));
      if (!res.ok) throw new Error(data.message || `Error ${res.status}`);
      return data;
    } catch (err: any) {
      throw new Error(err?.message || String(err));
    }
  }, []);

  return { status, error, start, stop, resend } as const;
}