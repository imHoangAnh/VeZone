import React, { type FormEvent, useMemo, useState } from "react";
import { createRoot } from "react-dom/client";
import { ApiClientError, apiBaseUrl, authApi } from "@vezone/api-client";
import { adminPermissions, canAccessAdmin, hasPermission, type AuthSession } from "@vezone/features-auth";
import "./styles.css";

const navItems = [
  ["Events", adminPermissions.manageEvents],
  ["Orders", adminPermissions.readOrders],
  ["Refunds", adminPermissions.refundOrders],
  ["Promotions", adminPermissions.managePromotions],
  ["RBAC", adminPermissions.manageRbac],
] as const;

function AdminApp() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [session, setSession] = useState<AuthSession | null>(null);
  const [status, setStatus] = useState("Signed out");
  const [isSubmitting, setIsSubmitting] = useState(false);

  const allowedNavItems = useMemo(() => {
    return navItems.filter(([, permission]) => hasPermission(session?.user, permission));
  }, [session]);

  async function submitLogin(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setIsSubmitting(true);
    setStatus("Signing in");
    try {
      setSession(await authApi.login({ email, password }));
      setStatus("Authenticated");
    } catch (error) {
      setStatus(error instanceof ApiClientError ? error.message : "Authentication failed");
    } finally {
      setIsSubmitting(false);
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
    <main className="min-h-screen bg-slate-950 text-slate-50">
      <div className="mx-auto grid max-w-6xl gap-8 px-6 py-10 lg:grid-cols-[320px_1fr]">
        <aside className="flex flex-col gap-5">
          <div>
            <p className="text-sm font-medium uppercase text-cyan-300">Admin Web</p>
            <h1 className="mt-2 text-3xl font-semibold">VeZone operations</h1>
          </div>
          <form className="grid gap-4 rounded-lg border border-slate-800 bg-slate-900 p-5" onSubmit={submitLogin}>
            <label className="grid gap-2 text-sm font-medium">
              Email
              <input
                className="rounded-md border border-slate-700 bg-slate-950 px-3 py-2"
                type="email"
                value={email}
                onChange={(event) => setEmail(event.target.value)}
              />
            </label>
            <label className="grid gap-2 text-sm font-medium">
              Password
              <input
                className="rounded-md border border-slate-700 bg-slate-950 px-3 py-2"
                type="password"
                value={password}
                onChange={(event) => setPassword(event.target.value)}
              />
            </label>
            <button
              className="rounded-md bg-cyan-400 px-4 py-2 text-sm font-semibold text-slate-950 disabled:opacity-50"
              disabled={isSubmitting}
              type="submit"
            >
              Sign in
            </button>
            <button className="rounded-md border border-slate-700 px-4 py-2 text-sm" type="button" onClick={logout} disabled={!session}>
              Logout
            </button>
            <p className="text-sm text-slate-400">{status}</p>
          </form>
        </aside>

        <section className="rounded-lg border border-slate-800 bg-slate-900 p-6">
          <div className="flex flex-col gap-1">
            <p className="text-sm text-slate-400">API {apiBaseUrl}</p>
            <h2 className="text-xl font-semibold">
              {session ? session.user.email : "Protected admin workspace"}
            </h2>
          </div>

          {canAccessAdmin(session?.user) ? (
            <nav className="mt-6 grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
              {allowedNavItems.map(([label, permission]) => (
                <div key={permission} className="rounded-md border border-slate-700 p-4">
                  <p className="font-semibold">{label}</p>
                  <p className="mt-1 text-sm text-slate-400">{permission}</p>
                </div>
              ))}
            </nav>
          ) : (
            <div className="mt-6 rounded-md border border-slate-700 p-4 text-sm text-slate-300">
              Sign in with an admin account that has `rbac.manage` to unlock
              operational navigation.
            </div>
          )}
        </section>
      </div>
    </main>
  );
}

createRoot(document.getElementById("root")!).render(
  <React.StrictMode>
    <AdminApp />
  </React.StrictMode>,
);
