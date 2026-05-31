import type { ReactNode } from "react";

type Detail = readonly [label: string, value: ReactNode];

export function AppShell({
  title,
  description,
  details,
}: {
  title: string;
  description: string;
  details: Detail[];
}) {
  return (
    <main className="min-h-screen px-6 py-10">
      <section className="mx-auto flex max-w-4xl flex-col gap-6 rounded-lg border border-slate-200 bg-white p-8 text-slate-950 shadow-sm dark:border-slate-700 dark:bg-slate-900 dark:text-slate-50">
        <div className="flex flex-col gap-2">
          <h1 className="text-3xl font-semibold tracking-normal">{title}</h1>
          <p className="max-w-2xl text-base leading-7 text-slate-600 dark:text-slate-300">
            {description}
          </p>
        </div>
        <dl className="grid gap-3 sm:grid-cols-3">
          {details.map(([label, value]) => (
            <div
              key={label}
              className="rounded-md border border-slate-200 p-4 dark:border-slate-700"
            >
              <dt className="text-sm font-medium text-slate-500 dark:text-slate-400">
                {label}
              </dt>
              <dd className="mt-1 text-sm font-semibold">{value}</dd>
            </div>
          ))}
        </dl>
      </section>
    </main>
  );
}
