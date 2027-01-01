package tin.dev.com.tss.product.internal.controller;

import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import tin.dev.com.tss.common.response.ApiResponse;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(assignableTypes = ProductController.class)
public class ProductAdvice {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiResponse<Map<String, String>>> fields(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new TreeMap<>();
        for (var error : ex.getBindingResult().getFieldErrors()) {
            String key = error.getField().equals("imageUrlValid") ? "imageUrl" : error.getField();
            errors.putIfAbsent(key, Objects.toString(error.getDefaultMessage(), "Giá trị không hợp lệ"));
        }
        return ResponseEntity.badRequest()
                .body(ApiResponse.<Map<String, String>>builder()
                        .code("INVALID_PRODUCT")
                        .message("Kiểm tra các trường dữ liệu.")
                        .result(errors)
                        .build());
    }

    @ExceptionHandler({
        IllegalArgumentException.class,
        HttpMessageNotReadableException.class,
        MethodArgumentTypeMismatchException.class
    })
    ResponseEntity<ApiResponse<Void>> badRequest() {
        return ResponseEntity.badRequest()
                .body(ApiResponse.<Void>builder()
                        .code("INVALID_INPUT")
                        .message("Tham số hoặc nội dung yêu cầu không hợp lệ.")
                        .build());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ApiResponse<Void>> conflict(DataIntegrityViolationException ex) {
        if (ex.getMostSpecificCause() instanceof java.sql.SQLException sql
                && Set.of("23503", "23505").contains(Objects.toString(sql.getSQLState(), ""))) {
            return ResponseEntity.status(409)
                    .body(ApiResponse.<Void>builder()
                            .code("PRODUCT_CONFLICT")
                            .message("Mã đã tồn tại hoặc dữ liệu liên quan đã thay đổi.")
                            .build());
        }
        return ResponseEntity.internalServerError()
                .body(ApiResponse.<Void>builder()
                        .code("PRODUCT_WRITE_ERROR")
                        .message("Không thể lưu sản phẩm.")
                        .build());
    }
}
