package tin.dev.com.tss.order.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import tin.dev.com.tss.common.exception.AppException;
import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.order.internal.controller.OrderItemController;
import tin.dev.com.tss.order.internal.dto.request.OrderItemCreationRequest;
import tin.dev.com.tss.order.internal.dto.response.OrderItemResponse;
import tin.dev.com.tss.order.internal.service.OrderItemService;
import tin.dev.com.tss.testing.HttpChecks;

class OrderItemControllerTest {
    private final OrderItemService service = mock(OrderItemService.class);
    private final HttpChecks http = new HttpChecks(new OrderItemController(service));

    @Test
    void postBindsQuantityAndPriceAndReturnsSavedItem() throws Exception {
        var request = new OrderItemCreationRequest("o", "p", 3, new BigDecimal("12.25"));
        when(service.createOrderItem(request))
                .thenReturn(new OrderItemResponse(7L, "o", "p", "Tea", 3, request.price(), new BigDecimal("36.75")));

        var result = http.call(
                post("/orderItems")
                        .contentType("application/json")
                        .content("""
				{"orderId":"o","productId":"p","quantity":3,"price":12.25}
				"""),
                200,
                "SUCCESS");

        verify(service).createOrderItem(request);
        assertEquals("o", result.path("orderId").asString());
        assertEquals("p", result.path("productId").asString());
        assertEquals(7, result.path("id").asLong());
        assertEquals(3, result.path("quantity").asInt());
        assertEquals(36.75, result.path("totalPrice").asDouble());
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "{\"orderId\":\"o\",\"productId\":\"p\",\"quantity\":0,\"price\":10}",
                "{\"orderId\":\"o\",\"productId\":\"p\",\"quantity\":2,\"price\":-1}",
                "{\"quantity\":1}",
                "{\"price\":10}",
                "{\"paymentMethod\":\"Cash\",\"totalAmount\":100}"
            })
    void invalidOrOrderLevelBodyDoesNotReachService(String body) throws Exception {
        http.call(post("/orderItems").contentType("application/json").content(body), 400, "ORDER_004");
        verifyNoInteractions(service);
    }

    @Test
    void missingItemReturnsNotFound() throws Exception {
        when(service.getOrderItem(8L)).thenThrow(new AppException(ErrorCode.ORDER_ITEM_NOT_EXISTED));
        http.call(get("/orderItems/8"), 404, "ORDER_ITEM_001");
    }
}
