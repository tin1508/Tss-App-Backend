package tin.dev.com.tss.order.internal.dto.request;

import java.util.List;

public record SlipCreationRequest(
        String storeId, Integer days, String mode, String detail, String deviceName, List<ItemSlipRequest> items) {}
