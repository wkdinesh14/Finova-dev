import { publicEnv } from "../env";

/**
 * Keycloak OIDC configuration scaffold.
 * Full server-side / PKCE login & session wiring will be implemented in FIN-E2.
 */
export const keycloakConfig = {
  url: publicEnv.NEXT_PUBLIC_KEYCLOAK_URL,
  realm: publicEnv.NEXT_PUBLIC_KEYCLOAK_REALM,
  clientId: publicEnv.NEXT_PUBLIC_KEYCLOAK_CLIENT_ID,
} as const;