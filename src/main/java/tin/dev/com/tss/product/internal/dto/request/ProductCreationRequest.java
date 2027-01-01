package tin.dev.com.tss.product.internal.dto.request;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.constraints.*;

public record ProductCreationRequest(
        @NotBlank @Size(max = 255) String sku,
        @NotBlank @Size(min = 3, max = 255) String productName,
        @Pattern(regexp = "(?:[0-9]{8}|[0-9]{12,14})", message = "Barcode are 8, 12, 13 or 14 digits") String barcode,
        @NotNull @PositiveOrZero @Digits(integer = 17, fraction = 2) BigDecimal costPrice,
        @NotNull @Positive @Digits(integer = 17, fraction = 2) BigDecimal sellingPrice,
        @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 0) @Max(2147483647) BigDecimal stockQuantity,
        @NotBlank @Size(max = 255) String unit,
        @NotBlank @Size(max = 255) String categoryId,
        @Size(max = 255) String description,
        @Size(max = 255) @Pattern(regexp = "https?://[^\\s]+") String imageUrl,
        List<String> packaging) {
    public ProductCreationRequest {
        sku = clean(sku);
        productName = clean(productName);
        barcode = clean(barcode);
        unit = clean(unit);
        categoryId = clean(categoryId);
        description = clean(description);
        imageUrl = clean(imageUrl);
        packaging = packaging == null
                ? java.util.List.of()
                : packaging.stream()
                        .flatMap(line ->
                                java.util.Objects.requireNonNullElse(line, "").lines())
                        .map(String::strip)
                        .filter(line -> !line.isEmpty())
                        .toList();
    }

    @AssertTrue(message = "Image url is invalid")
    @com.fasterxml.jackson.annotation.JsonIgnore
    public boolean isImageUrlValid() {
        if (imageUrl == null) return true;
        try {
            var uri = java.net.URI.create(imageUrl);
            return uri.getHost() != null
                    && uri.getUserInfo() == null
                    && uri.getPort() <= 65535
                    && ("https".equals(uri.getScheme()) || "http".equals(uri.getScheme()));
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private static String clean(String s) {
        return s == null || s.isBlank() ? null : s.strip();
    }
}
