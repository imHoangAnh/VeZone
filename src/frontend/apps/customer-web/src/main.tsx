import React, { type FormEvent, useMemo, useState } from "react";
import { createRoot } from "react-dom/client";
import { ApiClientError, apiBaseUrl, authApi, type AuthResponse } from "@vezone/api-client";
import { requiresAuthenticatedUser, type AuthSession } from "@vezone/features-auth";
import { formatCurrency } from "@vezone/shared";
import "./styles.css";

type AuthMode = "login" | "register";

function CustomerApp() {
  const [mode, setMode] = useState<AuthMode>("login");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [session, setSession] = useState<AuthSession | null>(null);
  const [status, setStatus] = useState<string>("Signed out");
  const [isSubmitting, setIsSubmitting] = useState(false);

  const sessionLabel = useMemo(() => {
    if (!requiresAuthenticatedUser(session)) {
      return "Guest";
    }
    return `${session.user.email} (${session.user.roles.join(", ")})`;
  }, [session]);

  async function submitAuth(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setIsSubmitting(true);
    setStatus(mode === "login" ? "Signing in" : "Creating account");
    try {
      const response: AuthResponse =
        mode === "login"
          ? await authApi.login({ email, password })
          : await authApi.register({ email, password });
      setSession(response);
      setStatus("Authenticated");
    } catch (error) {
      setStatus(error instanceof ApiClientError ? error.message : "Authentication failed");
    } finally {
      setIsSubmitting(false);
    }
  }

  async function refreshSession() {
    if (!session) {
      return;
    }
    setStatus("Refreshing session");
    try {
      setSession(await authApi.refresh({ refreshToken: session.tokens.refreshToken }));
      setStatus("Session refreshed");
    } catch (error) {
      setStatus(error instanceof ApiClientError ? error.message : "Refresh failed");
    }
  }

  async function logout() {
    if (session) {
      await authApi.logout({ refreshToken: session.tokens.refreshToken });
    }
    setSession(null);
    setStatus("Signed out");
  }

  return (
    <main className="min-h-screen bg-slate-50 text-slate-950">
      <div className="mx-auto grid max-w-5xl gap-8 px-6 py-10 lg:grid-cols-[1fr_1.2fr]">
        <section className="flex flex-col gap-5">
          <div>
            <p className="text-sm font-medium uppercase text-teal-700">Customer Web</p>
            <h1 className="mt-2 text-3xl font-semibold">VeZone account access</h1>
          </div>
          <dl className="grid gap-3 text-sm">
            <div className="rounded-md border border-slate-200 bg-white p-4">
              <dt className="text-slate-500">API</dt>
              <dd className="mt-1 font-medium">{apiBaseUrl}</dd>
            </div>
            <div className="rounded-md border border-slate-200 bg-white p-4">
              <dt className="text-slate-500">Sample ticket</dt>
              <dd className="mt-1 font-medium">{formatCurrency(250000)}</dd>
            </div>
            <div className="rounded-md border border-slate-200 bg-white p-4">
              <dt className="text-slate-500">Session</dt>
              <dd className="mt-1 font-medium">{sessionLabel}</dd>
            </div>
          </dl>
        </section>

        <section className="rounded-lg border border-slate-200 bg-white p-6 shadow-sm">
          <div className="mb-5 inline-flex rounded-md border border-slate-200 p-1">
            <button
              className={`rounded px-3 py-2 text-sm font-medium ${mode === "login" ? "bg-slate-950 text-white" : "text-slate-600"}`}
              type="button"
              onClick={() => setMode("login")}
            >
              Login
            </button>
            <button
              className={`rounded px-3 py-2 text-sm font-medium ${mode === "register" ? "bg-slate-950 text-white" : "text-slate-600"}`}
              type="button"
              onClick={() => setMode("register")}
            >
              Register
            </button>
          </div>

          <form className="grid gap-4" onSubmit={submitAuth}>
            <label className="grid gap-2 text-sm font-medium">
              Email
              <input
                className="rounded-md border border-slate-300 px-3 py-2"
                type="email"
                value={email}
                onChange={(event) => setEmail(event.target.value)}
              />
            </label>
            <label className="grid gap-2 text-sm font-medium">
              Password
              <input
                className="rounded-md border border-slate-300 px-3 py-2"
                type="password"
                value={password}
                onChange={(event) => setPassword(event.target.value)}
              />
            </label>
            <button
              className="rounded-md bg-teal-700 px-4 py-2 text-sm font-semibold text-white disabled:opacity-50"
              disabled={isSubmitting}
              type="submit"
            >
              {mode === "login" ? "Sign in" : "Create account"}
            </button>
          </form>

          <div className="mt-6 flex flex-wrap gap-3">
            <button className="rounded-md border border-slate-300 px-3 py-2 text-sm" type="button" onClick={refreshSession} disabled={!session}>
              Refresh
            </button>
            <button className="rounded-md border border-slate-300 px-3 py-2 text-sm" type="button" onClick={logout} disabled={!session}>
              Logout
            </button>
          </div>
          <p className="mt-4 text-sm text-slate-600">{status}</p>
        </section>
      </div>
    </main>
  );
}

createRoot(document.getElementById("root")!).render(
  <React.StrictMode>
    <CustomerApp />
  </React.StrictMode>,
);
