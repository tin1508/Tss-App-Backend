package tin.dev.com.tss.identity.dto.request;


public record AuthenticationRequest(
        String username,
        String password
){ }
