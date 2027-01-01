package tin.dev.com.tss.order.internal.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import tin.dev.com.tss.order.internal.dto.request.OrderCreationRequest;
import tin.dev.com.tss.order.internal.dto.request.OrderUpdateRequest;
import tin.dev.com.tss.order.internal.dto.response.OrderResponse;
import tin.dev.com.tss.order.internal.entity.Order;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    @Mapping(target = "totalAmount", ignore = true)
    Order toOrder(OrderCreationRequest request);

    OrderResponse toOrderResponse(Order order);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "totalAmount", ignore = true)
    void updateOrder(@MappingTarget Order order, OrderUpdateRequest request);
}
