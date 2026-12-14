package tin.dev.com.tss.product.internal.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductResponse {
    String id;
    String sku;
    String itemName;
    String barcode;
    String costPrice;
    String sellingPrice;
    String stockQuantity;
}
