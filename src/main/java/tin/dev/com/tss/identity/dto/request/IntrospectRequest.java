package tin.dev.com.tss.identity.dto.request;


import lombok.Builder;

@Builder
public record IntrospectRequest(String token){ }
