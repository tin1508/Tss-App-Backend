package tin.dev.com.tss.product.internal.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static tin.dev.com.tss.testing.Checks.assertCode;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import tin.dev.com.tss.category.api.CategoryApi;
import tin.dev.com.tss.common.exception.AppException;
import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.product.internal.dto.request.ProductCreationRequest;
import tin.dev.com.tss.product.internal.dto.request.ProductUpdateRequest;
import tin.dev.com.tss.product.internal.dto.response.ProductResponse;
import tin.dev.com.tss.product.internal.entity.Product;
import tin.dev.com.tss.product.internal.mapper.ProductMapperImpl;
import tin.dev.com.tss.product.internal.repository.CatalogReader;
import tin.dev.com.tss.product.internal.repository.ProductRepository;
import tin.dev.com.tss.store.api.StockApi;
import tin.dev.com.tss.store.api.StoreApi;
import tin.dev.com.tss.store.api.dto.StoreSummary;

class ProductServiceTest {
    private final StoreApi stores = mock(StoreApi.class);
    private final CategoryApi categories = mock(CategoryApi.class);
    private final CatalogReader reader = mock(CatalogReader.class);
    private final StockApi stock = mock(StockApi.class);
    private final ProductRepository products = mock(ProductRepository.class);
    private final ProductMapperImpl mapper = new ProductMapperImpl();
    private final ProductService service = new ProductService(products, categories, stores, stock, mapper, reader);
    private final ProductCreationRequest input = new ProductCreationRequest(
            "T1",
            "Tea",
            "12345678",
            BigDecimal.ONE,
            BigDecimal.TEN,
            BigDecimal.ZERO,
            "box",
            "c",
            null,
            null,
            List.of("small"));
    private final ProductResponse detail = new ProductResponse(
            "p",
            "T1",
            "Tea",
            "12345678",
            BigDecimal.ONE,
            BigDecimal.TEN,
            0,
            "box",
            "c",
            "Drink",
            null,
            null,
            List.of("small"));

    @BeforeEach
    void currentStore() {
        when(stores.getCurrentStore()).thenReturn(new StoreSummary("s", "owner"));
    }

    @Test
    void checksCategoryBeforeReadingCurrentStore() {
        var query = new ProductQuery(0, 10, "", "c", "id", "asc", false);
        service.getProducts(query);
        var calls = inOrder(categories, reader);
        calls.verify(categories).requireAccessible("c", "owner");
        calls.verify(reader).page("s", "owner", query);
    }

    @Test
    void missingProductInCurrentStoreRaisesDomainError() {
        when(reader.detail("s", "owner", "p")).thenReturn(Optional.empty());
        var error = assertThrows(AppException.class, () -> service.getProduct("p"));
        assertEquals(ErrorCode.PRODUCT_NOT_EXISTED, error.getErrorCode());
        verify(reader).detail("s", "owner", "p");
    }

    @Test
    void createsInCurrentStoreThenOpensInventoryBeforeReadingDetail() {
        when(products.saveAndFlush(any(Product.class))).thenAnswer(call -> {
            Product product = call.getArgument(0);
            assertEquals("s", product.getStoreId());
            assertEquals("c", product.getCategoryId());
            assertEquals(List.of("small"), product.getPackaging());
            ReflectionTestUtils.setField(product, "id", "p");
            return product;
        });
        when(reader.detail("s", "owner", "p")).thenReturn(Optional.of(detail));
        assertSame(detail, service.createProduct(input));
        var calls = inOrder(categories, products, stock, reader);
        calls.verify(categories).requireAccessible("c", "owner");
        calls.verify(products).saveAndFlush(any(Product.class));
        calls.verify(stock).open("s", "p", BigDecimal.TEN, 0);
        calls.verify(reader).detail("s", "owner", "p");
    }

    @Test
    void duplicateSkuStopsBeforeOpeningInventory() {
        when(products.existsBySku("T1")).thenReturn(true);
        assertCode(ErrorCode.PRODUCT_SKU_EXISTED, () -> service.createProduct(input));
        verify(products, never()).saveAndFlush(any());
        verifyNoInteractions(stock);
    }

    @Test
    void duplicateBarcodeStopsBeforeSaving() {
        when(products.existsByBarcode("12345678")).thenReturn(true);
        assertCode(ErrorCode.PRODUCT_BARCODE_EXISTED, () -> service.createProduct(input));
        verify(products, never()).saveAndFlush(any());
        verifyNoInteractions(stock);
    }

    @Test
    void inaccessibleCategoryBlocksBothReadAndCreate() {
        doThrow(new AppException(ErrorCode.CATEGORY_NOT_EXISTED))
                .when(categories)
                .requireAccessible("c", "owner");
        var query = new ProductQuery(0, 10, "", "c", "id", "asc", false);
        assertCode(ErrorCode.CATEGORY_NOT_EXISTED, () -> service.getProducts(query));
        assertCode(ErrorCode.CATEGORY_NOT_EXISTED, () -> service.createProduct(input));
        verifyNoInteractions(reader, products, stock);
    }

    @Test
    void updatesPriceWithoutResettingStock() {
        var product = mapper.toProduct(input);
        product.setSellingPrice(BigDecimal.ONE);
        when(products.findByIdAndStoreId("p", "s")).thenReturn(Optional.of(product));
        when(reader.detail("s", "owner", "p")).thenReturn(Optional.of(detail));
        var change = new ProductUpdateRequest(null, null, null, null, null, "10", null);
        assertSame(detail, service.updateProduct("p", change));
        assertEquals(BigDecimal.TEN, product.getSellingPrice());
        verify(stock).update("s", "p", BigDecimal.TEN, null);
    }

    @Test
    void removesInventoryBeforeDeletingProduct() {
        var product = mapper.toProduct(input);
        when(products.findByIdAndStoreId("p", "s")).thenReturn(Optional.of(product));
        service.deleteItem("p");
        var calls = inOrder(stock, products);
        calls.verify(stock).remove("s", "p");
        calls.verify(products).delete(product);
    }

    @Test
    void cannotDeleteProductOutsideStore() {
        assertCode(ErrorCode.PRODUCT_NOT_EXISTED, () -> service.deleteItem("foreign"));
        verify(products).findByIdAndStoreId("foreign", "s");
        verifyNoInteractions(stock);
        verify(products, never()).delete(any());
    }
}
