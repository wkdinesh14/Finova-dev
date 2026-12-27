"use client";

import { Chip } from "@mui/material";
import { useQuery } from "@tanstack/react-query";
import { apiClient } from "@/lib/api-client";

interface SystemInfo {
  service: string;
  version: string;
  status: string;
}

export function BackendStatusBadge() {
  const { data, isLoading, isError } = useQuery({
    queryKey: ["system-info"],
    queryFn: async () => {
      const response = await apiClient.get<SystemInfo>("/system/info");
      return response.data;
    },
  });

  if (isLoading) {
    return <Chip size="small" label="Checking API..." variant="outlined" />;
  }

  if (isError || !data) {
    return <Chip size="small" color="warning" label="API offline (start backend)" variant="outlined" />;
  }

  return <Chip size="small" color="success" label={`API ${data.status} · v${data.version}`} />;
}