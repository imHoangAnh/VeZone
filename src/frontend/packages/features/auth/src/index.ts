import type { AuthResponse, SessionUser, TokenResponse } from "@vezone/api-client";

export type { AuthResponse, SessionUser, TokenResponse };

export type AuthSession = {
  user: SessionUser;
  tokens: TokenResponse;
};

export const authFeatureName = "auth";

export const adminPermissions = {
  manageEvents: "events.manage",
  readOrders: "orders.read",
  refundOrders: "orders.refund",
  managePromotions: "promotions.manage",
  manageRbac: "rbac.manage",
} as const;

export type AdminPermission =
  (typeof adminPermissions)[keyof typeof adminPermissions];

export function hasPermission(
  user: Pick<SessionUser, "permissions"> | null | undefined,
  permission: string,
): boolean {
  return user?.permissions.includes(permission) ?? false;
}

export function hasAnyPermission(
  user: Pick<SessionUser, "permissions"> | null | undefined,
  permissions: string[],
): boolean {
  return permissions.some((permission) => hasPermission(user, permission));
}

export function hasRole(
  user: Pick<SessionUser, "roles"> | null | undefined,
  role: string,
): boolean {
  return user?.roles.includes(role) ?? false;
}

export function canAccessAdmin(user: SessionUser | null | undefined): boolean {
  return hasRole(user, "ADMIN") && hasPermission(user, adminPermissions.manageRbac);
}

export function requiresAuthenticatedUser(
  session: AuthSession | null | undefined,
): session is AuthSession {
  return Boolean(session?.tokens.accessToken && session.user.id);
}
