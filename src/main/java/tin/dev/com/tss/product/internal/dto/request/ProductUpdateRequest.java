package tin.dev.com.tss.product.internal.dto.request;


import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProductUpdateRequest(
    @Size(max = 255)
    String sku,
    @Size(max = 255)
    String productName,
    @Size(max = 255)
    String categoryId,
    @Pattern(regexp = "(?:|[0-9]{8}|[0-9]{12,14})")
    String barcode,
    @Digits(integer = 19, fraction = 2)
    String costPrice,
    @Digits(integer = 19, fraction = 2)
    String sellingPrice,
    @Pattern(regexp = "[0-9]{1,10}")
    String stockQuantity
) { }
