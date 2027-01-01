package tin.dev.com.tss.testing;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.function.Executable;

import tin.dev.com.tss.common.exception.*;

public final class Checks {
    private Checks() {}

    public static void assertCode(ErrorCode expected, Executable action) {
        assertEquals(expected, assertThrows(AppException.class, action).getErrorCode());
    }
}
