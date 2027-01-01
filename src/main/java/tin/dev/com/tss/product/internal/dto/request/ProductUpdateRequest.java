package tin.dev.com.tss.product.internal.dto.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProductUpdateRequest(
        @Size(max = 255) String sku,
        @Size(max = 255) String productName,
        @Size(max = 255) String categoryId,
        @Pattern(regexp = "(?:|[0-9]{8}|[0-9]{12,14})") String barcode,
        @Digits(integer = 17, fraction = 2) String costPrice,
        @Digits(integer = 17, fraction = 2) String sellingPrice,
        @Pattern(regexp = "[0-9]{1,10}") @Max(Integer.MAX_VALUE) String stockQuantity) {}
