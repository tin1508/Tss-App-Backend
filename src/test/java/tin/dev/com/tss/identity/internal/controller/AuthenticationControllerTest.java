package tin.dev.com.tss.identity.internal.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import org.junit.jupiter.api.Test;

import tin.dev.com.tss.common.exception.AppException;
import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.identity.internal.dto.request.AuthenticationRequest;
import tin.dev.com.tss.identity.internal.dto.response.AuthenticationResponse;
import tin.dev.com.tss.identity.internal.service.AuthenticationService;
import tin.dev.com.tss.testing.HttpChecks;

class AuthenticationControllerTest {
    private final AuthenticationService service = mock(AuthenticationService.class);
    private final HttpChecks http = new HttpChecks(new AuthenticationController(service));

    @Test
    void loginReturnsSession() throws Exception {
        when(service.authenticate(new AuthenticationRequest("owner", "sample")))
                .thenReturn(new AuthenticationResponse("access", "refresh", true));
        var session = http.call(
                post("/auth/login")
                        .contentType("application/json")
                        .content("""
				{"username":"owner","password":"sample"}
				"""),
                200,
                "SUCCESS");
        assertTrue(session.path("authenticated").asBoolean());
        assertEquals("refresh", session.path("refreshToken").asString());
    }

    @Test
    void failedLoginReturnsUnauthorized() throws Exception {
        when(service.authenticate(any())).thenThrow(new AppException(ErrorCode.UNAUTHENTICATED));
        http.call(post("/auth/login").contentType("application/json").content("{}"), 401, "USER_004");
    }
}
