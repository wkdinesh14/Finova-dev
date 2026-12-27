import { z } from "zod";

const envSchema = z.object({
  NEXT_PUBLIC_API_BASE_URL: z.string().url().default("http://localhost:8080/api/v1"),
  NEXT_PUBLIC_KEYCLOAK_URL: z.string().url().default("http://localhost:8081"),
  NEXT_PUBLIC_KEYCLOAK_REALM: z.string().min(1).default("finova"),
  NEXT_PUBLIC_KEYCLOAK_CLIENT_ID: z.string().min(1).default("finova-web"),
});

export const publicEnv = envSchema.parse({
  NEXT_PUBLIC_API_BASE_URL: process.env.NEXT_PUBLIC_API_BASE_URL,
  NEXT_PUBLIC_KEYCLOAK_URL: process.env.NEXT_PUBLIC_KEYCLOAK_URL,
  NEXT_PUBLIC_KEYCLOAK_REALM: process.env.NEXT_PUBLIC_KEYCLOAK_REALM,
  NEXT_PUBLIC_KEYCLOAK_CLIENT_ID: process.env.NEXT_PUBLIC_KEYCLOAK_CLIENT_ID,
});