package tin.dev.com.tss.order.mapper;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import tin.dev.com.tss.order.internal.dto.request.OrderItemCreationRequest;
import tin.dev.com.tss.order.internal.dto.request.OrderItemUpdateRequest;
import tin.dev.com.tss.order.internal.mapper.OrderItemMapper;

class OrderItemMapperTest {
    private final OrderItemMapper mapper = Mappers.getMapper(OrderItemMapper.class);

    @Test
    void quantityUpdatePreservesUnitPriceAndResponseId() {
        var item = mapper.toOrderItem(new OrderItemCreationRequest("o", "p", 2, BigDecimal.TEN));
        assertNull(item.getPrice());
        item.setPrice(BigDecimal.TEN);
        item.setOrderItemId(42L);
        mapper.updateOrderItem(item, new OrderItemUpdateRequest(4));
        var response = mapper.toOrderItemResponse(item);
        assertEquals(42L, response.id());
        assertEquals(4, response.quantity());
        assertEquals(BigDecimal.TEN, response.price());
    }
}
