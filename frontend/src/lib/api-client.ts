import axios from "axios";
import { publicEnv } from "./env";

let activeTenantId: string | null = null;
let accessTokenProvider: (() => string | null) | null = null;

export function setActiveTenantId(tenantId: string | null) {
  activeTenantId = tenantId;
}

export function registerAccessTokenProvider(provider: () => string | null) {
  accessTokenProvider = provider;
}

export const apiClient = axios.create({
  baseURL: publicEnv.NEXT_PUBLIC_API_BASE_URL,
  timeout: 15_000,
  headers: {
    "Content-Type": "application/json",
  },
});

apiClient.interceptors.request.use((config) => {
  if (activeTenantId) {
    config.headers.set("X-Tenant-Id", activeTenantId);
  }
  const token = accessTokenProvider?.();
  if (token) {
    config.headers.set("Authorization", `Bearer ${token}`);
  }
  return config;
});