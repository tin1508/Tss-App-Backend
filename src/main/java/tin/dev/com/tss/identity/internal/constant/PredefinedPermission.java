package tin.dev.com.tss.identity.internal.constant;

import java.util.Set;

public class PredefinedPermission {

    // ADMIN
    public static final String VIEW_USER = "VIEW_USER";
    public static final String CREATE_STORE_OWNER = "CREATE_STORE_OWNER";
    public static final String MANAGE_ROLE = "MANAGE_ROLE";
    public static final String MANAGE_PERMISSION = "MANAGE_PERMISSION";

    // STORE_OWNER
    public static final String CREATE_STAFF = "CREATE_STAFF";
    public static final String UPDATE_STAFF = "UPDATE_STAFF";
    public static final String DEACTIVATE_STAFF = "DEACTIVATE_STAFF";
    public static final String DELETE_PRODUCT = "DELETE_PRODUCT";
    public static final String DELETE_CATEGORY = "DELETE_CATEGORY";

    // STORE_OWNER, MANAGER
    public static final String VIEW_STAFF = "VIEW_STAFF";
    public static final String CREATE_PRODUCT = "CREATE_PRODUCT";
    public static final String UPDATE_PRODUCT = "UPDATE_PRODUCT";
    public static final String UPDATE_CATEGORY = "UPDATE_CATEGORY";
    public static final String UPDATE_INVENTORY = "UPDATE_INVENTORY";
    public static final String CREATE_CATEGORY = "CREATE_CATEGORY";
    public static final String IMPORT_INVENTORY = "IMPORT_INVENTORY";
    public static final String CANCEL_ORDER = "CANCEL_ORDER";
    public static final String UPDATE_PRODUCT_PRICE = "UPDATE_PRODUCT_PRICE";

    // STORE_OWNER, MANAGER, STAFF
    public static final String VIEW_PRODUCT = "VIEW_PRODUCT";
    public static final String VIEW_CATEGORY = "VIEW_CATEGORY";
    public static final String VIEW_INVENTORY = "VIEW_INVENTORY";
    public static final String VIEW_ORDER = "VIEW_ORDER";
    public static final String CREATE_ORDER = "CREATE_ORDER";
    public static final String UPDATE_ORDER = "UPDATE_ORDER";

    public static final Set<String> ALL = Set.of(
            VIEW_USER,
            CREATE_STORE_OWNER,
            MANAGE_ROLE,
            MANAGE_PERMISSION,
            CREATE_STAFF,
            VIEW_STAFF,
            UPDATE_STAFF,
            DEACTIVATE_STAFF,
            VIEW_PRODUCT,
            CREATE_PRODUCT,
            UPDATE_PRODUCT,
            DELETE_PRODUCT,
            UPDATE_PRODUCT_PRICE,
            VIEW_CATEGORY,
            CREATE_CATEGORY,
            UPDATE_CATEGORY,
            DELETE_CATEGORY,
            VIEW_INVENTORY,
            UPDATE_INVENTORY,
            IMPORT_INVENTORY,
            VIEW_ORDER,
            CREATE_ORDER,
            UPDATE_ORDER,
            CANCEL_ORDER);

    private PredefinedPermission() {}
}
