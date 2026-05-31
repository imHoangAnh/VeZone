package com.vezone.identity.application.service;

import java.util.List;
import java.util.Map;
import java.util.Set;

public final class IdentityConstants {

    public static final String ROLE_CUSTOMER = "CUSTOMER";
    public static final String ROLE_ADMIN = "ADMIN";

    public static final List<String> MVP_PERMISSIONS = List.of(
            "events.manage",
            "orders.read",
            "orders.refund",
            "promotions.manage",
            "rbac.manage"
    );

    public static final Map<String, Set<String>> ROLE_PERMISSIONS = Map.of(
            ROLE_CUSTOMER, Set.of(),
            ROLE_ADMIN, Set.copyOf(MVP_PERMISSIONS)
    );

    private IdentityConstants() {
    }
}
