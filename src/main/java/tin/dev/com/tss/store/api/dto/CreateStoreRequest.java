package tin.dev.com.tss.store.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateStoreRequest(
        @NotBlank String storeName,
        @Email String storeEmail,
        @NotBlank @Size(max = 255) String location,
        @Size(max = 100) String businessHours,
        String storePicture) {}
