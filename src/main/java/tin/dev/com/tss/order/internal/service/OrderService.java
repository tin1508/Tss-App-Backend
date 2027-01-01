package tin.dev.com.tss.order.internal.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import tin.dev.com.tss.common.exception.AppException;
import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.identity.api.IdentityApi;
import tin.dev.com.tss.order.internal.dto.request.OrderCreationRequest;
import tin.dev.com.tss.order.internal.dto.request.OrderUpdateRequest;
import tin.dev.com.tss.order.internal.dto.response.OrderResponse;
import tin.dev.com.tss.order.internal.entity.Order;
import tin.dev.com.tss.order.internal.enums.OrderStatus;
import tin.dev.com.tss.order.internal.mapper.OrderMapper;
import tin.dev.com.tss.order.internal.repository.OrderRepository;
import tin.dev.com.tss.store.api.StoreApi;

@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class OrderService {
    OrderRepository orderRepository;
    OrderMapper orderMapper;
    StoreApi stores;
    IdentityApi identity;

    @PreAuthorize("hasAuthority('CREATE_ORDER')")
    public OrderResponse createOrder(OrderCreationRequest request) {
        var order = orderMapper.toOrder(request);
        order.setStoreId(stores.getCurrentStore().id());
        order.setCashierId(identity.getCurrentUserId());
        order.setCreatedAt(Instant.now());
        if (order.getOrderDate() == null) order.setOrderDate(LocalDateTime.now());
        order.updateSubtotal(BigDecimal.ZERO);
        order.setOrderStatus(OrderStatus.PENDING);
        return orderMapper.toOrderResponse(orderRepository.save(order));
    }

    @PreAuthorize(
            "hasAuthority('UPDATE_ORDER') and "
                    + "(#request.orderStatus() != T(tin.dev.com.tss.order.internal.enums.OrderStatus).CANCELLED or hasAuthority('CANCEL_ORDER'))")
    public OrderResponse updateOrder(String orderId, OrderUpdateRequest request) {
        var order = lockPending(orderId);
        orderMapper.updateOrder(order, request);
        order.setUpdatedAt(Instant.now());
        return orderMapper.toOrderResponse(order);
    }

    @PreAuthorize("hasAuthority('CANCEL_ORDER')")
    public void deleteOrder(String orderId) {
        orderRepository.delete(lockPending(orderId));
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('VIEW_ORDER')")
    public OrderResponse getOrder(String orderId) {
        var order = orderRepository
                .findByIdAndStoreId(orderId, stores.getCurrentStore().id())
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_EXISTED));
        return orderMapper.toOrderResponse(order);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('VIEW_ORDER')")
    public List<OrderResponse> getOrders() {
        return orderRepository.findAllByStoreId(stores.getCurrentStore().id()).stream()
                .map(orderMapper::toOrderResponse)
                .toList();
    }

    private Order lockPending(String id) {
        var order = orderRepository
                .findForUpdateByIdAndStoreId(id, stores.getCurrentStore().id())
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_EXISTED));
        order.requirePending();
        return order;
    }
}
