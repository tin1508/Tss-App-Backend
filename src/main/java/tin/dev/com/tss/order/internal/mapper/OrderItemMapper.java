package tin.dev.com.tss.order.internal.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import tin.dev.com.tss.order.internal.dto.request.OrderItemCreationRequest;
import tin.dev.com.tss.order.internal.dto.request.OrderItemUpdateRequest;
import tin.dev.com.tss.order.internal.dto.response.OrderItemResponse;
import tin.dev.com.tss.order.internal.entity.OrderItem;

@Mapper(componentModel = "spring")
public interface OrderItemMapper {
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "quantity", source = "quantity")
    OrderItem toOrderItem(OrderItemCreationRequest request);

    @Mapping(source = "orderItemId", target = "id")
    @Mapping(source = "order.id", target = "orderId")
    OrderItemResponse toOrderItemResponse(OrderItem orderItem);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateOrderItem(@MappingTarget OrderItem orderItem, OrderItemUpdateRequest request);
}
