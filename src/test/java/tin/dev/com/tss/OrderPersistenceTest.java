package tin.dev.com.tss;

import static org.junit.jupiter.api.Assertions.*;
import static tin.dev.com.tss.testing.Checks.assertCode;

import java.math.BigDecimal;
import java.util.List;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import tin.dev.com.tss.category.internal.configuration.CategoryInitializer;
import tin.dev.com.tss.category.internal.dto.request.CategoryCreationRequest;
import tin.dev.com.tss.category.internal.service.CategoryService;
import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.identity.internal.dto.request.RegisterStoreOwnerRequest;
import tin.dev.com.tss.identity.internal.service.UserService;
import tin.dev.com.tss.order.internal.dto.request.OrderCreationRequest;
import tin.dev.com.tss.order.internal.dto.request.OrderItemCreationRequest;
import tin.dev.com.tss.order.internal.dto.request.OrderItemUpdateRequest;
import tin.dev.com.tss.order.internal.dto.request.OrderUpdateRequest;
import tin.dev.com.tss.order.internal.entity.Order;
import tin.dev.com.tss.order.internal.enums.OrderStatus;
import tin.dev.com.tss.order.internal.service.OrderItemService;
import tin.dev.com.tss.order.internal.service.OrderService;
import tin.dev.com.tss.product.internal.dto.request.ProductCreationRequest;
import tin.dev.com.tss.product.internal.service.ProductService;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OrderPersistenceTest {
    @MockitoBean
    CategoryInitializer categoryInitializer;

    @Autowired
    EntityManager em;

    @Autowired
    UserService users;

    @Autowired
    CategoryService categories;

    @Autowired
    ProductService products;

    @Autowired
    OrderService orders;

    @Autowired
    OrderItemService items;

    private String register(String email, String phone) {
        var user = users.registerNewStoreOwner(new RegisterStoreOwnerRequest(
                email, "Owner", phone, "sample123", null, "Shop", null, "Hue", null, null));
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken(
                        email,
                        null,
                        AuthorityUtils.createAuthorityList(
                                "CREATE_CATEGORY",
                                "CREATE_PRODUCT",
                                "UPDATE_INVENTORY",
                                "CREATE_ORDER",
                                "VIEW_ORDER",
                                "UPDATE_ORDER")));
        return user.id();
    }

    private String createProduct() {
        var category = categories.createCategory(new CategoryCreationRequest("Drinks", null, null));
        return products.createProduct(new ProductCreationRequest(
                        "T1",
                        "Tea",
                        null,
                        BigDecimal.ONE,
                        new BigDecimal("12.25"),
                        BigDecimal.TEN,
                        "box",
                        category.id(),
                        null,
                        null,
                        List.of()))
                .id();
    }

    private void flushAndClear() {
        em.flush();
        em.clear();
    }

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void persistsLinksAndRecomputesOrderAfterEachChange() {
        var owner = register("first@example.test", "0900000001");
        var product = createProduct();
        var order = orders.createOrder(new OrderCreationRequest(null, BigDecimal.TEN, "cash"));
        var item = items.createOrderItem(new OrderItemCreationRequest(order.id(), product, 3, null));
        flushAndClear();

        var stored = items.getOrderItem(item.id());
        assertEquals(order.id(), stored.orderId());
        assertEquals(product, stored.productId());
        assertEquals("Tea", stored.productName());
        assertEquals(new BigDecimal("12.25"), stored.price());
        assertEquals(new BigDecimal("36.75"), stored.totalPrice());
        var parent = em.find(Order.class, order.id());
        assertEquals(owner, parent.getCashierId());
        assertNotNull(parent.getStoreId());
        assertEquals(stored.totalPrice(), parent.getTotalAmount());

        items.updateOrderItem(item.id(), new OrderItemUpdateRequest(2));
        flushAndClear();
        assertEquals(new BigDecimal("24.50"), orders.getOrder(order.id()).totalAmount());
        items.deleteOrderItem(item.id());
        flushAndClear();
        assertTrue(items.getOrderItems().isEmpty());
        assertEquals(0, BigDecimal.ZERO.compareTo(orders.getOrder(order.id()).totalAmount()));
    }

    @Test
    void multipleLinesRemainConsistentAfterDeleteAndCheckout() {
        register("first@example.test", "0900000001");
        var product = createProduct();
        var order = orders.createOrder(new OrderCreationRequest(null, null, "cash"));
        var first = items.createOrderItem(new OrderItemCreationRequest(order.id(), product, 1, null));
        items.createOrderItem(new OrderItemCreationRequest(order.id(), product, 2, new BigDecimal("12.250")));
        flushAndClear();
        assertEquals(new BigDecimal("36.75"), orders.getOrder(order.id()).totalAmount());

        items.deleteOrderItem(first.id());
        flushAndClear();
        var paid =
                orders.updateOrder(order.id(), new OrderUpdateRequest(null, BigDecimal.ZERO, null, OrderStatus.PAID));
        assertEquals(new BigDecimal("24.50"), paid.totalAmount());
        flushAndClear();
        assertCode(
                ErrorCode.ORDER_CLOSED,
                () -> items.createOrderItem(new OrderItemCreationRequest(order.id(), product, 1, null)));
    }

    @Test
    void secondStoreCannotReadOrModifyFirstStoresItems() {
        register("first@example.test", "0900000001");
        var product = createProduct();
        var order = orders.createOrder(new OrderCreationRequest(null, null, "cash"));
        var line = items.createOrderItem(new OrderItemCreationRequest(order.id(), product, 1, null));
        flushAndClear();
        register("second@example.test", "0900000002");
        assertTrue(orders.getOrders().isEmpty());
        assertTrue(items.getOrderItems().isEmpty());
        assertCode(ErrorCode.ORDER_ITEM_NOT_EXISTED, () -> items.deleteOrderItem(line.id()));
    }

    @Test
    void rejectsProductFromAnotherStore() {
        register("first@example.test", "0900000001");
        var product = createProduct();
        register("second@example.test", "0900000002");
        var order = orders.createOrder(new OrderCreationRequest(null, null, "cash"));
        flushAndClear();
        var input = new OrderItemCreationRequest(order.id(), product, 1, null);
        assertCode(ErrorCode.PRODUCT_NOT_EXISTED, () -> items.createOrderItem(input));
        assertTrue(items.getOrderItems().isEmpty());
    }
}
