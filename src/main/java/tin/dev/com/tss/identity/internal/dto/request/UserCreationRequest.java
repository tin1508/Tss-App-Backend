package tin.dev.com.tss.identity.internal.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserCreationRequest(
        @Size(min = 3, message = "INVALID_USERNAME")
        String username,

        @Size(min = 8, message = "INVALID_PASSWORD")
        String password,

        @NotBlank(message = "Email is required")
        @Email(message = "INVALID_EMAIL_FORMAT")
        String email,

        String storeName,
        String avatarUrl,

        Boolean isActive
) {
}
