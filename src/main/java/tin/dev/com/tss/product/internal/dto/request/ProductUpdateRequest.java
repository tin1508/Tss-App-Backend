package tin.dev.com.tss.product.internal.dto.request;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductUpdateRequest {
    String sku;

    String itemName;

    String barcode;

    String costPrice;
    String sellingPrice;
    String stockQuantity;
}
