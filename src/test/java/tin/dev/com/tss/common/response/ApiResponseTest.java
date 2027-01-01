package tin.dev.com.tss.common.response;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.ObjectMapper;

class ApiResponseTest {
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void successUsesDefaultCodeAndOmitsNullMessage() {
        var response = ApiResponse.<Integer>builder().result(42).build();
        var json = mapper.readTree(mapper.writeValueAsString(response));
        assertEquals("SUCCESS", json.path("code").asString());
        assertEquals(42, json.path("result").asInt());
        assertFalse(json.has("message"));
    }

    @Test
    void errorPreservesExplicitCodeAndOmitsNullResult() {
        var response =
                ApiResponse.<Void>builder().code("NOT_FOUND").message("Missing").build();
        var json = mapper.readTree(mapper.writeValueAsString(response));
        assertEquals("NOT_FOUND", json.path("code").asString());
        assertEquals("Missing", json.path("message").asString());
        assertFalse(json.has("result"));
    }
}
