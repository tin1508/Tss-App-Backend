package tin.dev.com.tss.product.service;

import java.util.List;

import org.springframework.stereotype.Service;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import tin.dev.com.tss.product.dto.response.ProductResponse;
import tin.dev.com.tss.product.dto.request.ProductUpdateRequest;
import tin.dev.com.tss.product.dto.request.ProductCreationRequest;
import tin.dev.com.tss.common.exception.AppException;
import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.product.mapper.ProductMapper;
import tin.dev.com.tss.product.repository.ProductRepository;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ProductService {
    ProductRepository itemRepository;
    ProductMapper productMapper;

    public ProductResponse createItem(ProductCreationRequest request) {
        if (itemRepository.existsBySku(request.getSku())) throw new AppException(ErrorCode.ITEM_SKU_EXISTED);
        if (itemRepository.existsByBarcode(request.getBarcode()))
            throw new AppException(ErrorCode.ITEM_BARCODE_EXISTED);
        var item = productMapper.toItem(request);

        return productMapper.toItemResponse(itemRepository.save(item));
    }

    public ProductResponse updateItem(String itemId, ProductUpdateRequest request) {
        var item = itemRepository.findById(itemId).orElseThrow(() -> new AppException(ErrorCode.ITEM_NOT_EXISTED));
        productMapper.updateItem(item, request);
        return productMapper.toItemResponse(itemRepository.save(item));
    }

    public void deleteItem(String itemId) {
        itemRepository.deleteById(itemId);
    }

    public ProductResponse getItem(String itemId) {
        var item = itemRepository.findById(itemId).orElseThrow(() -> new AppException(ErrorCode.ITEM_NOT_EXISTED));
        return productMapper.toItemResponse(item);
    }

    public List<ProductResponse> getItems() {
        return itemRepository.findAll().stream().map(productMapper::toItemResponse).toList();
    }
}
