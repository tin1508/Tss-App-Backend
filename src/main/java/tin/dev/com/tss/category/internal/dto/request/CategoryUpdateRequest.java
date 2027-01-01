package tin.dev.com.tss.category.internal.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Size;

import lombok.*;

public record CategoryUpdateRequest(
        @NotBlank @Size(max = 255) String categoryName,
        @Null(message = "Don't support to rename parent name") String parentId) {
    public CategoryUpdateRequest {
        categoryName = categoryName == null ? null : categoryName.strip();
    }
}
