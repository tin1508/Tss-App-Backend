package tin.dev.com.tss.order.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static tin.dev.com.tss.testing.Checks.assertCode;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import tin.dev.com.tss.common.exception.AppException;
import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.order.internal.dto.request.OrderItemCreationRequest;
import tin.dev.com.tss.order.internal.dto.request.OrderItemUpdateRequest;
import tin.dev.com.tss.order.internal.entity.Order;
import tin.dev.com.tss.order.internal.entity.OrderItem;
import tin.dev.com.tss.order.internal.enums.OrderStatus;
import tin.dev.com.tss.order.internal.mapper.OrderItemMapper;
import tin.dev.com.tss.order.internal.repository.OrderItemRepository;
import tin.dev.com.tss.order.internal.repository.OrderRepository;
import tin.dev.com.tss.order.internal.service.OrderItemService;
import tin.dev.com.tss.product.api.ProductApi;
import tin.dev.com.tss.product.api.dto.ProductSummary;
import tin.dev.com.tss.store.api.StoreApi;
import tin.dev.com.tss.store.api.dto.StoreSummary;

class OrderItemServiceTest {
    private final OrderItemRepository items = mock(OrderItemRepository.class);
    private final OrderRepository orders = mock(OrderRepository.class);
    private final ProductApi products = mock(ProductApi.class);
    private final StoreApi stores = mock(StoreApi.class);
    private final OrderItemService service =
            new OrderItemService(items, Mappers.getMapper(OrderItemMapper.class), orders, stores, products);
    private final Order order = Order.builder()
            .id("o")
            .storeId("s")
            .orderStatus(OrderStatus.PENDING)
            .fee(BigDecimal.ONE)
            .build();
    private final OrderItemCreationRequest request = new OrderItemCreationRequest("o", "p", 3, null);
    private final BigDecimal price = new BigDecimal("12.25");

    @BeforeEach
    void setup() {
        when(stores.getCurrentStore()).thenReturn(new StoreSummary("s", "owner"));
        when(orders.findForUpdateByIdAndStoreId("o", "s")).thenReturn(Optional.of(order));
        when(products.getProductById("p"))
                .thenReturn(new ProductSummary("p", "sku", "Tea", "cat", "box", null, null, price));
    }

    @Test
    void savesOrderAndProductSnapshotThenIncludesExistingLinesAndFee() {
        when(items.saveAndFlush(any(OrderItem.class))).thenAnswer(call -> {
            OrderItem item = call.getArgument(0);
            assertSame(order, item.getOrder());
            assertEquals("p", item.getProductId());
            assertEquals("Tea", item.getProductName());
            assertEquals(price, item.getPrice());
            assertEquals(new BigDecimal("36.75"), item.getTotalPrice());
            item.setOrderItemId(7L);
            return item;
        });
        when(items.subtotal("o")).thenReturn(Optional.of(new BigDecimal("42.75")));
        var result = service.createOrderItem(request);
        assertEquals(7L, result.id());
        assertEquals("o", result.orderId());
        assertEquals(new BigDecimal("43.75"), order.getTotalAmount());
    }

    @Test
    void foreignOrderIsNotVisible() {
        var foreign = new OrderItemCreationRequest("foreign", "p", 1, null);
        assertCode(ErrorCode.ORDER_NOT_EXISTED, () -> service.createOrderItem(foreign));
        verifyNoInteractions(items);
        verify(products, never()).getProductById(any());
    }

    @Test
    void closedOrderIsImmutable() {
        order.setOrderStatus(OrderStatus.PAID);
        assertCode(ErrorCode.ORDER_CLOSED, () -> service.createOrderItem(request));
        verifyNoInteractions(items);
    }

    @Test
    void unavailableProductIsNotSaved() {
        when(products.getProductById("p")).thenThrow(new AppException(ErrorCode.PRODUCT_NOT_EXISTED));
        assertCode(ErrorCode.PRODUCT_NOT_EXISTED, () -> service.createOrderItem(request));
        verifyNoInteractions(items);
    }

    @Test
    void stalePriceIsRejected() {
        var stale = new OrderItemCreationRequest("o", "p", 3, BigDecimal.ONE);
        assertCode(ErrorCode.ORDER_PRICE_CHANGED, () -> service.createOrderItem(stale));
        verifyNoInteractions(items);
    }

    @Test
    void missingItemCannotBeUpdated() {
        assertCode(ErrorCode.ORDER_ITEM_NOT_EXISTED, () -> service.updateOrderItem(8L, new OrderItemUpdateRequest(2)));
        verify(items, never()).saveAndFlush(any());
    }
}
