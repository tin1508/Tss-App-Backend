package tin.dev.com.tss.category.internal.controller;

import java.util.List;


import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import tin.dev.com.tss.category.internal.dto.request.CategoryCreationRequest;
import tin.dev.com.tss.category.internal.dto.request.CategoryUpdateRequest;
import tin.dev.com.tss.category.internal.dto.response.CategoryResponse;
import tin.dev.com.tss.category.internal.dto.response.CategoryTreeResponse;
import tin.dev.com.tss.category.internal.service.CategoryService;
import tin.dev.com.tss.common.response.ApiResponse;

@Slf4j
@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CategoryController {
    CategoryService categoryService;

    @GetMapping("/tree")
    public ApiResponse<List<CategoryTreeResponse>> categoryTree() {
        return ApiResponse.<List<CategoryTreeResponse>>builder()
                .result(categoryService.getTree()).build();
    }

//    @PostMapping("/defaults")
//    public ApiResponse<List<CategoryResponse>> defaults(){
//        return ApiResponse.<List<CategoryResponse>>builder()
//                .result(categoryService.installDefaults()).build();
//    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ApiResponse<CategoryResponse> createCategory(@RequestBody @Valid CategoryCreationRequest request){
        return ApiResponse.<CategoryResponse>builder()
                .result(categoryService.createCategory(request))
                .build();
    }

    @PutMapping("/{categoryId}")
    ApiResponse<CategoryResponse> updateCategory(
            @PathVariable String categoryId, @RequestBody @Valid CategoryUpdateRequest request) {
        return ApiResponse.<CategoryResponse>builder()
                .result(categoryService.updateCategory(categoryId, request))
                .build();
    }

    @GetMapping("/{categoryId}")
    ApiResponse<CategoryResponse> getCategory(@PathVariable String categoryId) {
        return ApiResponse.<CategoryResponse>builder()
                .result(categoryService.getCategory(categoryId))
                .build();
    }

    @GetMapping
    ApiResponse<List<CategoryResponse>> getCategories() {
        return ApiResponse.<List<CategoryResponse>>builder()
                .result(categoryService.getCategories())
                .build();
    }

    @DeleteMapping("/{categoryId}")
    ApiResponse<String> deleteCategory(@PathVariable String categoryId) {
        categoryService.deleteCategory(categoryId);
        return ApiResponse.<String>builder()
                .result("Category has been deleted.")
                .build();
    }
}
