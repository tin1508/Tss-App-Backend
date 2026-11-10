package tin.dev.com.tss.product.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import tin.dev.com.tss.product.dto.response.ProductResponse;
import tin.dev.com.tss.product.dto.request.ProductCreationRequest;
import tin.dev.com.tss.product.dto.request.ProductUpdateRequest;
import tin.dev.com.tss.product.entity.Product;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    Product toItem(ProductCreationRequest request);

    ProductResponse toItemResponse(Product product);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateItem(@MappingTarget Product product, ProductUpdateRequest request);
}
