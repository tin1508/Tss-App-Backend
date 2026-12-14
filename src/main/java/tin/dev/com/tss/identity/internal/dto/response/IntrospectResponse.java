package tin.dev.com.tss.identity.internal.dto.response;


import lombok.Builder;

@Builder
public record IntrospectResponse(boolean valid) { }
