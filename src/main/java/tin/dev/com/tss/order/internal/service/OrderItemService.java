package tin.dev.com.tss.order.internal.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tin.dev.com.tss.common.exception.AppException;
import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.order.internal.dto.request.OrderItemCreationRequest;
import tin.dev.com.tss.order.internal.dto.request.OrderItemUpdateRequest;
import tin.dev.com.tss.order.internal.dto.response.OrderItemResponse;
import tin.dev.com.tss.order.internal.entity.Order;
import tin.dev.com.tss.order.internal.entity.OrderItem;
import tin.dev.com.tss.order.internal.mapper.OrderItemMapper;
import tin.dev.com.tss.order.internal.repository.OrderItemRepository;
import tin.dev.com.tss.order.internal.repository.OrderRepository;
import tin.dev.com.tss.product.api.ProductApi;
import tin.dev.com.tss.store.api.StoreApi;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderItemService {
    private final OrderItemRepository items;
    private final OrderItemMapper mapper;
    private final OrderRepository orders;
    private final StoreApi stores;
    private final ProductApi products;

    @PreAuthorize("hasAuthority('CREATE_ORDER')")
    public OrderItemResponse createOrderItem(OrderItemCreationRequest request) {
        var order = lockPending(request.orderId(), stores.getCurrentStore().id());
        var product = products.getProductById(request.productId());
        // A supplied price is the client's last known value, never the source of truth.
        if (request.price() != null && request.price().compareTo(product.sellingPrice()) != 0) {
            throw new AppException(ErrorCode.ORDER_PRICE_CHANGED);
        }
        var item = mapper.toOrderItem(request);
        item.setOrder(order);
        item.setProductId(product.id());
        item.setProductName(product.name());
        item.setPrice(product.sellingPrice());
        return save(item);
    }

    @PreAuthorize("hasAuthority('UPDATE_ORDER')")
    public OrderItemResponse updateOrderItem(Long id, OrderItemUpdateRequest request) {
        var item = forChange(id);
        mapper.updateOrderItem(item, request);
        return save(item);
    }

    @PreAuthorize("hasAuthority('UPDATE_ORDER')")
    public void deleteOrderItem(Long id) {
        var item = forChange(id);
        var order = item.getOrder();
        items.delete(item);
        items.flush();
        refreshTotal(order);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('VIEW_ORDER')")
    public OrderItemResponse getOrderItem(Long id) {
        return mapper.toOrderItemResponse(find(id, stores.getCurrentStore().id()));
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('VIEW_ORDER')")
    public List<OrderItemResponse> getOrderItems() {
        return items.findAllByOrder_StoreId(stores.getCurrentStore().id()).stream()
                .map(mapper::toOrderItemResponse)
                .toList();
    }

    private OrderItemResponse save(OrderItem item) {
        item.recalculateTotal();
        var saved = items.saveAndFlush(item);
        refreshTotal(saved.getOrder());
        return mapper.toOrderItemResponse(saved);
    }

    private void refreshTotal(Order order) {
        order.updateSubtotal(items.subtotal(order.getId()).orElse(BigDecimal.ZERO));
    }

    private OrderItem find(Long id, String storeId) {
        return items.findByOrderItemIdAndOrder_StoreId(id, storeId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_ITEM_NOT_EXISTED));
    }

    private OrderItem forChange(Long id) {
        String storeId = stores.getCurrentStore().id();
        String orderId =
                items.findOrderId(id, storeId).orElseThrow(() -> new AppException(ErrorCode.ORDER_ITEM_NOT_EXISTED));
        lockPending(orderId, storeId);
        return find(id, storeId);
    }

    // Serialize changes to all lines of one order before recomputing its subtotal.
    private Order lockPending(String id, String storeId) {
        var order = orders.findForUpdateByIdAndStoreId(id, storeId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_EXISTED));
        order.requirePending();
        return order;
    }
}
