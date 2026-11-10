package tin.dev.com.tss.product.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import tin.dev.com.tss.product.dto.response.ProductResponse;
import tin.dev.com.tss.product.dto.request.ProductUpdateRequest;
import tin.dev.com.tss.product.dto.request.ProductCreationRequest;
import tin.dev.com.tss.common.response.ApiResponse;
import tin.dev.com.tss.product.service.ProductService;

@Slf4j
@RestController
@RequestMapping("/items")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProductController {
    ProductService itemService;

    @PostMapping
    ApiResponse<ProductResponse> createItem(@RequestBody @Valid ProductCreationRequest request) {
        return ApiResponse.<ProductResponse>builder()
                .result(itemService.createItem(request))
                .build();
    }

    @PutMapping("/{itemId}")
    ApiResponse<ProductResponse> updateItem(@PathVariable String itemId, @RequestBody ProductUpdateRequest request) {
        return ApiResponse.<ProductResponse>builder()
                .result(itemService.updateItem(itemId, request))
                .build();
    }

    @DeleteMapping("/{itemId}")
    ApiResponse<String> deleteItem(@PathVariable String itemId) {
        itemService.deleteItem(itemId);
        return ApiResponse.<String>builder().result("Item has been deleted.").build();
    }

    @GetMapping
    ApiResponse<List<ProductResponse>> getItems() {
        return ApiResponse.<List<ProductResponse>>builder()
                .result(itemService.getItems())
                .build();
    }

    @GetMapping("/{itemId}")
    ApiResponse<ProductResponse> getItem(@PathVariable String itemId) {
        return ApiResponse.<ProductResponse>builder()
                .result(itemService.getItem(itemId))
                .build();
    }
}
