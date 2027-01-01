package tin.dev.com.tss.category.internal.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import tin.dev.com.tss.category.internal.dto.response.CategoryResponse;
import tin.dev.com.tss.category.internal.dto.response.CategoryTreeResponse;
import tin.dev.com.tss.category.internal.service.CategoryService;
import tin.dev.com.tss.common.exception.AppException;
import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.testing.HttpChecks;

class CategoryControllerTest {
    private final CategoryService service = mock(CategoryService.class);
    private final HttpChecks http = new HttpChecks(new CategoryController(service));

    @Test
    void createTrimsNameAndReturnsCreated() throws Exception {
        when(service.createCategory(any())).thenReturn(new CategoryResponse("c", "Tea", null, null, false));
        var result = http.call(
                post("/categories").contentType("application/json").content("""
				{"categoryName":" Tea "}
				"""),
                201,
                "SUCCESS");
        assertEquals("c", result.path("id").asString());
        verify(service).createCategory(argThat(r -> r.categoryName().equals("Tea")));
    }

    @Test
    void treeRouteReturnsChildrenInsteadOfLookingUpTreeAsId() throws Exception {
        var tea = new CategoryResponse("c", "Tea", "root", null, false);
        when(service.getTree()).thenReturn(List.of(new CategoryTreeResponse("root", "Drinks", null, List.of(tea))));
        var result = http.call(get("/categories/tree"), 200, "SUCCESS");
        assertEquals(
                "Tea",
                result.get(0).path("children").get(0).path("categoryName").asString());
        verify(service, never()).getCategory(any());
    }

    @Test
    void inUseReturnsConflict() throws Exception {
        doThrow(new AppException(ErrorCode.CATEGORY_IN_USE)).when(service).deleteCategory("c");
        http.call(delete("/categories/c"), 409, "CATEGORY_004");
    }
}
