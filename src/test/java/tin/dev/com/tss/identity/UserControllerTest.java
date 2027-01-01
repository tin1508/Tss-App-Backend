package tin.dev.com.tss.identity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import java.util.Set;

import org.junit.jupiter.api.Test;

import tin.dev.com.tss.common.exception.AppException;
import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.identity.internal.controller.UserController;
import tin.dev.com.tss.identity.internal.dto.response.UserResponse;
import tin.dev.com.tss.identity.internal.service.UserService;
import tin.dev.com.tss.testing.HttpChecks;

class UserControllerTest {
    private final UserService service = mock(UserService.class);
    private final HttpChecks http = new HttpChecks(new UserController(service));

    @Test
    void currentProfileContainsIdentityButNoPassword() throws Exception {
        when(service.getMyInfo()).thenReturn(new UserResponse("u", "owner", null, null, true, Set.of()));
        var result = http.call(get("/users/myInfo"), 200, "SUCCESS");
        assertEquals("owner", result.path("username").asString());
        assertFalse(result.has("password"));
    }

    @Test
    void missingUserReturnsNotFound() throws Exception {
        when(service.getUser("missing")).thenThrow(new AppException(ErrorCode.USER_NOT_EXISTED));
        http.call(get("/users/missing"), 404, "USER_002");
    }

    @Test
    void duplicateRegistrationReturnsConflict() throws Exception {
        when(service.registerNewStoreOwner(any())).thenThrow(new AppException(ErrorCode.USER_EXISTED));
        http.call(
                post("/users/sign-up")
                        .contentType("application/json")
                        .content(
                                """
				{"email":"owner@example.org","fullName":"Owner","phoneNumber":"0900000000",
				"password":"sample123","storeName":"Shop","location":"Hue"}
				"""),
                409,
                "USER_003");
    }
}
