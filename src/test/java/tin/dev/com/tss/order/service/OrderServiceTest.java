package tin.dev.com.tss.order.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static tin.dev.com.tss.testing.Checks.assertCode;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.identity.api.IdentityApi;
import tin.dev.com.tss.order.internal.dto.request.OrderCreationRequest;
import tin.dev.com.tss.order.internal.entity.Order;
import tin.dev.com.tss.order.internal.enums.OrderStatus;
import tin.dev.com.tss.order.internal.mapper.OrderMapper;
import tin.dev.com.tss.order.internal.repository.OrderRepository;
import tin.dev.com.tss.order.internal.service.OrderService;
import tin.dev.com.tss.store.api.StoreApi;
import tin.dev.com.tss.store.api.dto.StoreSummary;

class OrderServiceTest {
    private final OrderRepository orders = mock(OrderRepository.class);
    private final StoreApi stores = mock(StoreApi.class);
    private final IdentityApi identity = mock(IdentityApi.class);
    private final OrderService service =
            new OrderService(orders, Mappers.getMapper(OrderMapper.class), stores, identity);

    @Test
    void startsAnEmptyOrderWithCurrentStoreAndCashier() {
        when(stores.getCurrentStore()).thenReturn(new StoreSummary("s", "owner"));
        when(identity.getCurrentUserId()).thenReturn("cashier");
        when(orders.save(any(Order.class))).thenAnswer(call -> {
            Order order = call.getArgument(0);
            assertEquals("s", order.getStoreId());
            assertEquals("cashier", order.getCashierId());
            assertNotNull(order.getCreatedAt());
            order.setId("o");
            return order;
        });
        var saved = service.createOrder(new OrderCreationRequest(null, BigDecimal.TEN, "cash"));
        assertEquals("o", saved.id());
        assertEquals(OrderStatus.PENDING, saved.orderStatus());
        assertEquals(BigDecimal.ZERO, saved.totalAmount());
    }

    @Test
    void missingOrderInCurrentStoreCannotBeDeleted() {
        when(stores.getCurrentStore()).thenReturn(new StoreSummary("s", "owner"));
        assertCode(ErrorCode.ORDER_NOT_EXISTED, () -> service.deleteOrder("foreign"));
        verify(orders).findForUpdateByIdAndStoreId("foreign", "s");
        verify(orders, never()).delete(any());
    }
}
