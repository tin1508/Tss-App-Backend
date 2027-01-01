package tin.dev.com.tss.common.exception;

import org.springframework.http.HttpStatus;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum ErrorCode {
    UNCATEGORIZED("SYSTEM_001", "Uncategorized exception", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_KEY("SYSTEM_002", "Invalid message key", HttpStatus.BAD_REQUEST),
    INVALID_USERNAME("SYSTEM_003", "Username must be at least 3 characters", HttpStatus.BAD_REQUEST),
    INVALID_PASSWORD("SYSTEM_004", "Password must be at least 8 characters", HttpStatus.BAD_REQUEST),
    INVALID_EMAIL_FORMAT("SYSTEM_005", "Email format is invalid", HttpStatus.BAD_REQUEST),
    INVALID_TOKEN("SYSTEM_006", " Invalid token", HttpStatus.BAD_REQUEST),
    // User
    UNAUTHORIZED("USER_001", "You do not have permission", HttpStatus.FORBIDDEN),
    USER_NOT_EXISTED("USER_002", "User is not existed", HttpStatus.NOT_FOUND),
    USER_EXISTED("USER_003", "User is existed", HttpStatus.CONFLICT),
    UNAUTHENTICATED("USER_004", "User is not authenticated", HttpStatus.UNAUTHORIZED),
    ROLE_NOT_EXISTED("USER_005", "Role is not existed", HttpStatus.NOT_FOUND),
    USER_NOT_ACTIVE("USER_006", "User is not active", HttpStatus.CONFLICT),

    // RBAC
    RBAC_INVALID("RBAC_001", "Invalid role or permission", HttpStatus.BAD_REQUEST),
    RBAC_RESERVED("RBAC_002", "Reserved or existing name", HttpStatus.CONFLICT),

    // Store
    STORE_NOT_EXISTED("STORE_001", "Store is not existed", HttpStatus.NOT_FOUND),
    // Product
    PRODUCT_SKU_EXISTED("PRODUCT_001", "Sku must be unique across the catalog", HttpStatus.CONFLICT),
    PRODUCT_BARCODE_EXISTED("PRODUCT_002", "Barcode must be unique across the catalog", HttpStatus.CONFLICT),
    PRODUCT_NOT_EXISTED("PRODUCT_003", "Product is not existed", HttpStatus.NOT_FOUND),
    // Order
    ORDER_NOT_EXISTED("ORDER_001", "Order is not existed", HttpStatus.NOT_FOUND),
    // Category
    CATEGORY_NAME_EXISTED("CATEGORY_001", "Category name has been existed", HttpStatus.CONFLICT),
    CATEGORY_NOT_EXISTED("CATEGORY_002", "Category is not existed", HttpStatus.NOT_FOUND),
    CATEGORY_PARENT_INVALID("CATEGORY_003", "Parent must be a root category", HttpStatus.BAD_REQUEST),
    CATEGORY_IN_USE("CATEGORY_004", "Category has children or products", HttpStatus.CONFLICT),
    ORDER_CLOSED("ORDER_002", "Only pending orders can be edited", HttpStatus.CONFLICT),
    ORDER_PRICE_CHANGED("ORDER_003", "Product price has changed", HttpStatus.CONFLICT),
    INVALID_ORDER_ITEM("ORDER_004", "Invalid order item", HttpStatus.BAD_REQUEST),
    // Order Item
    ORDER_ITEM_NOT_EXISTED("ORDER_ITEM_001", "Order item is not existed", HttpStatus.NOT_FOUND);

    String code;
    String message;
    HttpStatus httpStatus;
}
