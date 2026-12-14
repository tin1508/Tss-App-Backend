package tin.dev.com.tss.identity.internal.dto.request;


public record AuthenticationRequest(
        String username,
        String password
){ }
