package tin.dev.com.tss.product.internal.mapper;

import org.mapstruct.*;

import tin.dev.com.tss.product.internal.dto.request.ProductCreationRequest;
import tin.dev.com.tss.product.internal.entity.Product;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    @Mapping(target = "storeId", ignore = true)
    Product toProduct(ProductCreationRequest request);
}
