package tin.dev.com.tss.order.internal.dto.request;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderCreationRequest(LocalDateTime orderDate, BigDecimal totalAmount, String paymentMethod) {}
