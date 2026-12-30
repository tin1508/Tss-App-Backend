package tin.dev.com.tss.category.internal.dto.request;

import jakarta.validation.constraints.NotBlank;

import jakarta.validation.constraints.Size;
import lombok.*;

public record CategoryCreationRequest(
        @NotBlank @Size(max = 255) String categoryName,
        @Size(max = 255) String parentId,
        @Size(max = 32) String icon) {
    public CategoryCreationRequest {
        categoryName = categoryName == null ? null : categoryName.strip();
        parentId = parentId == null ? null : parentId.strip();
        icon = icon == null || icon.isBlank() ? null : icon.strip();
    }
}
