package tin.dev.com.tss.identity.internal.dto.request;


import lombok.Builder;

@Builder
public record IntrospectRequest(String token){ }
