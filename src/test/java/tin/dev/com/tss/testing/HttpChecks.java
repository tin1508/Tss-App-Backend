package tin.dev.com.tss.testing;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import tin.dev.com.tss.common.exception.GlobalExceptionHandler;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

public final class HttpChecks {
    private final MockMvc mvc;
    private final ObjectMapper mapper = new ObjectMapper();

    public HttpChecks(Object controller, Object... advice) {
        var handlers = java.util.Arrays.copyOf(advice, advice.length + 1);
        handlers[advice.length] = new GlobalExceptionHandler();
        mvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(handlers)
                .build();
    }

    public JsonNode call(RequestBuilder request, int status, String code) throws Exception {
        var response = mvc.perform(request).andReturn().getResponse();
        String body = response.getContentAsString(StandardCharsets.UTF_8);
        assertEquals(status, response.getStatus(), body);
        var json = mapper.readTree(body);
        assertEquals(code, json.path("code").asString(), body);
        return json.path("result");
    }
}
