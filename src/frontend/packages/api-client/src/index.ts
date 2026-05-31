export const apiBaseUrl =
  import.meta.env.VITE_VEZONE_API_BASE_URL ?? "http://localhost:8080/api";

export type ApiHealthResponse = {
  service: string;
  status: string;
  timestamp: string;
};

export type ApiErrorResponse = {
  code: string;
  message: string;
  timestamp: string;
};

export type SessionUser = {
  id: string;
  email: string;
  roles: string[];
  permissions: string[];
};

export type TokenResponse = {
  accessToken: string;
  refreshToken: string;
  accessTokenExpiresAt: string;
  tokenType: "Bearer";
};

export type AuthResponse = {
  user: SessionUser;
  tokens: TokenResponse;
};

export type RegisterRequest = {
  email: string;
  password: string;
};

export type LoginRequest = {
  email: string;
  password: string;
};

export type RefreshRequest = {
  refreshToken: string;
};

export type LogoutRequest = {
  refreshToken: string;
};

export class ApiClientError extends Error {
  readonly status: number;
  readonly body?: ApiErrorResponse;

  constructor(status: number, body?: ApiErrorResponse) {
    super(body?.message ?? `API request failed with status ${status}`);
    this.name = "ApiClientError";
    this.status = status;
    this.body = body;
  }
}

export type ApiFetchOptions = RequestInit & {
  accessToken?: string;
};

export async function apiFetch<TResponse>(
  path: string,
  options: ApiFetchOptions = {},
): Promise<TResponse> {
  const headers = new Headers(options.headers);
  headers.set("Accept", "application/json");
  if (options.body !== undefined && !headers.has("Content-Type")) {
    headers.set("Content-Type", "application/json");
  }
  if (options.accessToken) {
    headers.set("Authorization", `Bearer ${options.accessToken}`);
  }

  const response = await fetch(`${apiBaseUrl}${path}`, {
    ...options,
    headers,
  });

  if (!response.ok) {
    let body: ApiErrorResponse | undefined;
    try {
      body = (await response.json()) as ApiErrorResponse;
    } catch {
      body = undefined;
    }
    throw new ApiClientError(response.status, body);
  }

  if (response.status === 204) {
    return undefined as TResponse;
  }

  return (await response.json()) as TResponse;
}

export const authApi = {
  register: (request: RegisterRequest) =>
    apiFetch<AuthResponse>("/auth/register", {
      method: "POST",
      body: JSON.stringify(request),
    }),
  login: (request: LoginRequest) =>
    apiFetch<AuthResponse>("/auth/login", {
      method: "POST",
      body: JSON.stringify(request),
    }),
  refresh: (request: RefreshRequest) =>
    apiFetch<AuthResponse>("/auth/refresh", {
      method: "POST",
      body: JSON.stringify(request),
    }),
  logout: (request: LogoutRequest) =>
    apiFetch<void>("/auth/logout", {
      method: "POST",
      body: JSON.stringify(request),
    }),
  me: (accessToken: string) =>
    apiFetch<SessionUser>("/auth/me", {
      accessToken,
    }),
};
