package tin.dev.com.tss.product.internal.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import tin.dev.com.tss.common.exception.AppException;
import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.common.response.PagedResponse;
import tin.dev.com.tss.product.internal.dto.response.ProductListResponse;
import tin.dev.com.tss.product.internal.dto.response.ProductResponse;
import tin.dev.com.tss.product.internal.service.ProductQuery;
import tin.dev.com.tss.product.internal.service.ProductService;
import tin.dev.com.tss.testing.HttpChecks;

class ProductControllerTest {
    private final ProductService service = mock(ProductService.class);
    private final ProductController controller = new ProductController(service);

    @Test
    void forwardsFiltersAndReturnsPage() {
        var query = new ProductQuery(1, 10, "tea", "", "sellingPrice", "desc", true);
        var page = new PagedResponse<ProductListResponse>(1, 2, 10, 11, true, List.of());
        when(service.getProducts(query)).thenReturn(page);

        var response = controller.getItems(1, 10, " tea ", "", "sellingPrice", "DESC", true);
        assertEquals("SUCCESS", response.code());
        assertSame(page, response.result());
    }

    @Test
    void rejectsMixedFiltersBeforeCallingService() {
        assertThrows(IllegalArgumentException.class, () -> controller.getItems(0, 10, "tea", "c", "id", "asc", false));
        verifyNoInteractions(service);
    }

    private final HttpChecks http = new HttpChecks(controller, new ProductAdvice());
    private final ProductResponse tea = new ProductResponse(
            "p", "T1", "Tea", null, BigDecimal.ONE, BigDecimal.TEN, 2, "box", "c", "Drink", null, null, List.of());

    @Test
    void defaultPageHasTenSlotsAndMetadata() throws Exception {
        var query = new ProductQuery(0, 10, "", "", "id", "asc", false);
        when(service.getProducts(query)).thenReturn(new PagedResponse<>(0, 0, 10, 0, true, List.of()));
        var result = http.call(get("/products"), 200, "SUCCESS");
        assertEquals(10, result.path("pageSize").asInt());
        assertTrue(result.path("last").asBoolean());
        assertTrue(result.path("data").isArray());
    }

    @Test
    void acceptsSmallerPageAndStockSort() throws Exception {
        http.call(
                get("/products?size=5&page=2&sortBy=stockQuantity&order=desc&categoryId=c&inStock=true"),
                200,
                "SUCCESS");
        verify(service).getProducts(new ProductQuery(2, 5, "", "c", "stockQuantity", "desc", true));
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "size=0",
                "size=11",
                "page=-1",
                "page=abc",
                "keyword=x",
                "keyword=tea&categoryId=c",
                "order=random",
                "sortBy=costPrice"
            })
    void invalidQueryDoesNotReachService(String query) throws Exception {
        http.call(get("/products?" + query), 400, "INVALID_INPUT");
        verifyNoInteractions(service);
    }

    @Test
    void createdResponseContainsIdAndCleanPackaging() throws Exception {
        when(service.createProduct(any())).thenReturn(tea);
        var result = http.call(
                post("/products")
                        .contentType("application/json")
                        .content(
                                """
				{"sku":" T1 ","productName":" Tea ","costPrice":1,"sellingPrice":10,"stockQuantity":2,
				"categoryId":"c","unit":"box","packaging":[" small "," ","large"]}
				"""),
                201,
                "SUCCESS");
        assertEquals("p", result.path("id").asString());
        verify(service)
                .createProduct(argThat(r -> r.sku().equals("T1")
                        && r.productName().equals("Tea")
                        && r.packaging().equals(List.of("small", "large"))));
    }

    @Test
    void reportsAllInvalidFieldsBeforeCreating() throws Exception {
        var errors = http.call(
                post("/products")
                        .contentType("application/json")
                        .content(
                                """
				{"productName":" ab ","sellingPrice":0,"stockQuantity":1.5,"barcode":"123","imageUrl":"bad"}
				"""),
                400,
                "INVALID_PRODUCT");
        for (String key : List.of(
                "productName",
                "sellingPrice",
                "stockQuantity",
                "barcode",
                "sku",
                "costPrice",
                "unit",
                "categoryId",
                "imageUrl")) assertTrue(errors.has(key), key);
        verifyNoInteractions(service);
    }

    @Test
    void rejectsUpdateOutsideStorageLimits() throws Exception {
        var errors = http.call(
                put("/products/p")
                        .contentType("application/json")
                        .content("""
				{"stockQuantity":"2147483648","sellingPrice":"123456789012345678"}
				"""),
                400,
                "INVALID_PRODUCT");
        assertTrue(errors.has("stockQuantity"));
        assertTrue(errors.has("sellingPrice"));
        verifyNoInteractions(service);
    }

    @Test
    void detailAndMissingProductUseDifferentStatuses() throws Exception {
        when(service.getProduct("p")).thenReturn(tea);
        when(service.getProduct("missing")).thenThrow(new AppException(ErrorCode.PRODUCT_NOT_EXISTED));
        assertEquals(
                "Tea",
                http.call(get("/products/p"), 200, "SUCCESS")
                        .path("productName")
                        .asString());
        http.call(get("/products/missing"), 404, "PRODUCT_003");
    }

    @Test
    void updateAndDeleteForwardPathId() throws Exception {
        when(service.updateProduct(eq("p"), any())).thenReturn(tea);
        var result = http.call(
                put("/products/p").contentType("application/json").content("""
				{"sellingPrice":"10"}
				"""),
                200,
                "SUCCESS");
        assertEquals("p", result.path("id").asString());
        http.call(delete("/products/p"), 200, "SUCCESS");
        verify(service).deleteItem("p");
    }
}
