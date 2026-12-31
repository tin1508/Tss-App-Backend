package tin.dev.com.tss.product.internal.mapper;

import org.mapstruct.*;
import tin.dev.com.tss.product.internal.dto.request.ProductCreationRequest;
import tin.dev.com.tss.product.internal.entity.Product;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "storeId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Product toProduct(ProductCreationRequest request);
}