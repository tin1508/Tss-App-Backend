package tin.dev.com.tss.product.internal.controller;


import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import tin.dev.com.tss.common.response.ApiResponse;
import tin.dev.com.tss.common.response.PagedResponse;
import tin.dev.com.tss.product.internal.dto.request.ProductCreationRequest;
import tin.dev.com.tss.product.internal.dto.request.ProductUpdateRequest;
import tin.dev.com.tss.product.internal.dto.response.ProductListResponse;
import tin.dev.com.tss.product.internal.dto.response.ProductResponse;
import tin.dev.com.tss.product.internal.service.ProductQuery;
import tin.dev.com.tss.product.internal.service.ProductService;

@Slf4j
@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProductController {
    ProductService productService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ApiResponse<ProductResponse> createProduct(@RequestBody @Valid ProductCreationRequest request) {
        return ApiResponse.<ProductResponse>builder()
                .result(productService.createProduct(request))
                .build();
    }

    @PutMapping("/{productId}")
    ApiResponse<ProductResponse> updateItem(@PathVariable String productId,
                                            @RequestBody @Valid ProductUpdateRequest request) {
        return ApiResponse.<ProductResponse>builder()
                .result(productService.updateProduct(productId, request))
                .build();
    }

    @DeleteMapping("/{productId}")
    ApiResponse<String> deleteItem(@PathVariable String productId) {
        productService.deleteItem(productId);
        return ApiResponse.<String>builder().result("Item has been deleted.").build();
    }

    @GetMapping
    ApiResponse<PagedResponse<ProductListResponse>> getItems(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "") String categoryId,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String order,
            @RequestParam(defaultValue = "false") boolean inStock) {
        var q = new ProductQuery(page, size, keyword, categoryId, sortBy, order, inStock);
        return ApiResponse.<PagedResponse<ProductListResponse>>builder()
                .result(productService.getProducts(q)).build();
    }

    @GetMapping("/{productId}")
    ApiResponse<ProductResponse> getItem(@PathVariable String productId) {
        return ApiResponse.<ProductResponse>builder()
                .result(productService.getProduct(productId))
                .build();
    }
}
