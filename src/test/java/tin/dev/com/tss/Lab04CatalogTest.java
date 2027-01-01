package tin.dev.com.tss;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import tin.dev.com.tss.category.internal.configuration.CategoryInitializer;
import tin.dev.com.tss.identity.internal.dto.request.AuthenticationRequest;
import tin.dev.com.tss.identity.internal.dto.request.RegisterStoreOwnerRequest;
import tin.dev.com.tss.identity.internal.service.AuthenticationService;
import tin.dev.com.tss.identity.internal.service.UserService;
import tin.dev.com.tss.product.internal.repository.CatalogReader;
import tin.dev.com.tss.product.internal.service.ProductQuery;
import tin.dev.com.tss.store.api.StoreApi;

@SpringBootTest(properties = "tss.lab04.seed=true")
@ActiveProfiles("test")
@Transactional
class Lab04CatalogTest {
    @MockitoBean
    CategoryInitializer categoryInitializer;

    @Autowired
    UserService users;

    @Autowired
    AuthenticationService auth;

    @Autowired
    StoreApi stores;

    @Autowired
    CatalogReader reader;

    @Autowired
    tin.dev.com.tss.product.internal.service.Lab04Catalog catalog;

    @Test
    void existingEmptyStoreGetsProductsWithoutPasswordLogin() {
        String owner = "existing-owner";
        stores.createForOwner(
                owner, new tin.dev.com.tss.store.api.dto.CreateStoreRequest("Old shop", null, "Hue", null, null));
        var store = stores.lockForOwner(owner).orElseThrow();
        var query = new ProductQuery(0, 10, "", "", "id", "asc", false);
        assertEquals(0, reader.page(store.id(), owner, query).totalElements());
        catalog.backfillEmptyStores();
        var first = reader.page(store.id(), owner, query);
        assertEquals(50, first.totalElements());
        assertEquals(10, first.data().size());
        catalog.backfillEmptyStores();
        assertEquals(first, reader.page(store.id(), owner, query));
    }

    private String register(String email, String phone) {
        return users.registerNewStoreOwner(new RegisterStoreOwnerRequest(
                        email, "Owner", phone, "sample123", null, "Shop", null, "Hue", null, null))
                .id();
    }

    @Test
    void twoShopsGetSeparateStockAndRepeatLoginKeepsExistingProducts() {
        String email = "lab-a@example.test";
        var a = stores.lockForOwner(register(email, "0900000061")).orElseThrow();
        var b = stores.lockForOwner(register("lab-b@example.test", "0900000062"))
                .orElseThrow();
        var q = new ProductQuery(0, 10, "", "", "sellingPrice", "asc", false);
        var first = reader.page(a.id(), a.ownerId(), q);
        var second = reader.page(b.id(), b.ownerId(), q);
        assertEquals(50, first.totalElements());
        assertEquals(50, second.totalElements());
        assertEquals(1, first.data().getFirst().stockQuantity());
        assertNotEquals(first.data().getFirst().sku(), second.data().getFirst().sku());
        var drinks = new ProductQuery(0, 10, "", first.data().getFirst().categoryId(), "sellingPrice", "asc", false);
        assertEquals(14, reader.page(a.id(), a.ownerId(), drinks).totalElements());
        auth.authenticate(new AuthenticationRequest(email, "sample123"));
        assertEquals(first, reader.page(a.id(), a.ownerId(), q));
    }
}
