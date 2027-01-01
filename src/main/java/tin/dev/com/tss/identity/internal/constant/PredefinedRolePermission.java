package tin.dev.com.tss.identity.internal.constant;

import static tin.dev.com.tss.identity.internal.constant.PredefinedPermission.*;
import static tin.dev.com.tss.identity.internal.constant.PredefinedRole.*;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class PredefinedRolePermission {

    private static final Set<String> STAFF =
            Set.of(VIEW_PRODUCT, VIEW_CATEGORY, VIEW_INVENTORY, VIEW_ORDER, CREATE_ORDER, UPDATE_ORDER);
    private static final Set<String> MANAGER = plus(
            STAFF,
            VIEW_STAFF,
            CREATE_PRODUCT,
            UPDATE_PRODUCT,
            UPDATE_PRODUCT_PRICE,
            CREATE_CATEGORY,
            UPDATE_CATEGORY,
            UPDATE_INVENTORY,
            IMPORT_INVENTORY,
            CANCEL_ORDER);
    private static final Set<String> OWNER =
            plus(MANAGER, CREATE_STAFF, UPDATE_STAFF, DEACTIVATE_STAFF, DELETE_PRODUCT, DELETE_CATEGORY);

    private static final Set<String> ADMIN = Set.of(VIEW_USER, CREATE_STORE_OWNER, MANAGE_ROLE, MANAGE_PERMISSION);

    public static final Map<String, Set<String>> DEFAULTS = Map.of(
            ADMIN_ROLE, ADMIN,
            STORE_OWNER_ROLE, OWNER,
            MANAGER_ROLE, MANAGER,
            STAFF_ROLE, STAFF,
            USER_ROLE, Set.of());

    private static Set<String> plus(Set<String> base, String... extra) {
        var result = new HashSet<>(base);
        result.addAll(Set.of(extra));
        return Set.copyOf(result);
    }

    private PredefinedRolePermission() {}
}
