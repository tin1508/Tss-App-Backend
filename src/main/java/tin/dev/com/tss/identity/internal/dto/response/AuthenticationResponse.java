package tin.dev.com.tss.identity.internal.dto.response;

import lombok.Builder;

@Builder
public record AuthenticationResponse(
        String accessToken,
        String refreshToken,
        boolean authenticated
) { }
