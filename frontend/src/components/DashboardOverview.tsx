"use client";

import { Card, CardContent, Typography } from "@mui/material";
import { BackendStatusBadge } from "./BackendStatusBadge";

export interface ModuleCardItem {
  title: string;
  description: string;
}

interface DashboardOverviewProps {
  modules: ModuleCardItem[];
}

export function DashboardOverview({ modules }: DashboardOverviewProps) {
  return (
    <main className="min-h-screen bg-finova-slate px-6 py-10">
      <div className="mx-auto max-w-6xl space-y-8">
        <header className="flex flex-wrap items-center justify-between gap-4 rounded-xl bg-white p-6 shadow-sm">
          <div>
            <Typography variant="h4" component="h1" className="font-bold text-finova-navy">
              Finova Accounting
            </Typography>
            <Typography variant="body2" color="text.secondary" className="mt-1">
              Multi-tenant SME accounting platform for Sri Lanka (VAT · SSCL · WHT · SVAT · Multi-currency)
            </Typography>
          </div>
          <BackendStatusBadge />
        </header>

        <section className="grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
          {modules.map((mod) => (
            <Card key={mod.title} elevation={0} className="border border-slate-200">
              <CardContent className="space-y-2 p-5">
                <Typography variant="h6" className="font-semibold text-finova-navy">
                  {mod.title}
                </Typography>
                <Typography variant="body2" color="text.secondary">
                  {mod.description}
                </Typography>
              </CardContent>
            </Card>
          ))}
        </section>
      </div>
    </main>
  );
}