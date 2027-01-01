package tin.dev.com.tss.product.internal.service;

import java.util.Locale;

public record ProductQuery(
        int page, int size, String keyword, String categoryId, String sortBy, String order, boolean inStock) {
    public ProductQuery {
        if (size < 1 || size > 10 || page < 0 || page > Integer.MAX_VALUE / size)
            throw new IllegalArgumentException("page/size");
        keyword = keyword == null ? "" : keyword.strip();
        categoryId = categoryId == null ? "" : categoryId.strip();
        if (!keyword.isEmpty() && (keyword.length() < 2 || keyword.length() > 255 || !categoryId.isEmpty()))
            throw new IllegalArgumentException("keyword/categoryId");
        order = order.toLowerCase(Locale.ROOT);
        if (!order.equals("asc") && !order.equals("desc")) throw new IllegalArgumentException("order");
        if (!java.util.Set.of("id", "productName", "sellingPrice", "stockQuantity")
                .contains(sortBy)) throw new IllegalArgumentException("sortBy");
    }

    public String ordering() {
        if (sortBy.equals("stockQuantity")) return "p.id asc";
        String column =
                switch (sortBy) {
                    case "productName" -> "lower(p.productName)";
                    case "sellingPrice" -> "p.sellingPrice";
                    default -> "p.id";
                };
        return column + " " + order + (sortBy.equals("id") ? "" : ", p.id asc");
    }
}
