package tin.dev.com.tss.identity;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import tin.dev.com.tss.category.internal.configuration.CategoryInitializer;

@SpringBootTest
@ActiveProfiles("test")
class SignupCorsTest {
    private static final String WEB = "http://localhost:8081";
    private static final String ALLOW = "Access-Control-Allow-Origin";
    private static final String SIGNUP = "/users/sign-up";

    @MockitoBean
    CategoryInitializer categoryInitializer;

    private MockMvc mvc;

    @BeforeEach
    void setup(@Autowired WebApplicationContext context, @Autowired FilterChainProxy security) {
        mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(security).build();
    }

    @Test
    @Transactional
    void expoWebCanRegisterWithoutToken() throws Exception {
        mvc.perform(options(SIGNUP)
                        .header("Origin", WEB)
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string(ALLOW, WEB));
        mvc.perform(
                        post(SIGNUP)
                                .header("Origin", WEB)
                                .contentType("application/json")
                                .content(
                                        """
				{"email":"cors@example.test","password":"sample123","phoneNumber":"0900000181",
				"fullName":"Test Owner","storeName":"Test Shop","location":"Hue"}
				"""))
                .andExpect(status().isOk())
                .andExpect(header().string(ALLOW, WEB))
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.result.id").isNotEmpty());
    }

    @Test
    void otherOriginsAreRejected() throws Exception {
        mvc.perform(options(SIGNUP)
                        .header("Origin", "https://other.example")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist(ALLOW));
    }

    @Test
    void preflightAllowsAuthorizationButProductsStillRequireLogin() throws Exception {
        mvc.perform(options("/products")
                        .header("Origin", WEB)
                        .header("Access-Control-Request-Method", "GET")
                        .header("Access-Control-Request-Headers", "authorization,content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string(ALLOW, WEB));
        mvc.perform(get("/products").header("Origin", WEB))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(ALLOW, WEB));
    }
}
