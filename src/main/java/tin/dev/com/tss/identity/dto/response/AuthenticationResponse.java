package tin.dev.com.tss.identity.dto.response;

import lombok.Builder;

@Builder
public record AuthenticationResponse(
        String token,
        boolean authenticated
) { }
