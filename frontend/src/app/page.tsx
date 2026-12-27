import { DashboardOverview, type ModuleCardItem } from "@/components/DashboardOverview";

const MVP_MODULES: ModuleCardItem[] = [
  {
    title: "Core Ledger & Reports",
    description: "Chart of Accounts, double-entry journals, reversals, Trial Balance, P&L, and Balance Sheet (accrual & cash).",
  },
  {
    title: "Sales & Accounts Receivable",
    description: "Customers, quotes, IRD-compliant Tax Invoices, credit notes, multi-currency receipts, and AR aging.",
  },
  {
    title: "Purchases & Accounts Payable",
    description: "Vendors, bills, expenses, debit notes, WHT deductions, certificates, and AP aging.",
  },
  {
    title: "Banking & Reconciliation",
    description: "Bank & cash accounts, cross-currency transfers, CSV statement import, and reconciliation matching.",
  },
  {
    title: "Sri Lanka Tax Engine",
    description: "Configurable effective-dated VAT, SSCL, WHT, SVAT schedules, tax summaries, and RAMIS exports.",
  },
  {
    title: "Multi-Tenant Security",
    description: "Keycloak OIDC authentication, strict tenant isolation, RBAC, and immutable audit logging.",
  },
];

export default function HomePage() {
  return <DashboardOverview modules={MVP_MODULES} />;
}