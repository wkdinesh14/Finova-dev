import { z } from "zod";

export const companySetupSchema = z.object({
  name: z.string().trim().min(2, "Company name is required").max(160),
  legalName: z.string().trim().min(2, "Legal name is required").max(200),
  tin: z.string().trim().max(32).optional().or(z.literal("")),
  vatNo: z.string().trim().max(32).optional().or(z.literal("")),
  ssclRegistered: z.boolean().default(false),
  svatRegistered: z.boolean().default(false),
  baseCurrency: z.enum(["LKR", "USD", "EUR", "GBP", "SGD", "AUD"]).default("LKR"),
  fiscalYearStartMonth: z.number().int().min(1).max(12).default(4),
});

export type CompanySetupInput = z.infer<typeof companySetupSchema>;