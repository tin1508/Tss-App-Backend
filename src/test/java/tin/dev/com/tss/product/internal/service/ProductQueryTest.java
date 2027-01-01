package tin.dev.com.tss.product.internal.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ProductQueryTest {
    @ParameterizedTest
    @CsvSource({
        "id,asc,p.id asc",
        "productName,asc,'lower(p.productName) asc, p.id asc'",
        "sellingPrice,asc,'p.sellingPrice asc, p.id asc'",
        "stockQuantity,desc,p.id asc"
    })
    void usesStableDatabaseOrdering(String sort, String direction, String expected) {
        var query = new ProductQuery(0, 10, " tea ", "", sort, direction, false);
        assertEquals("tea", query.keyword());
        assertEquals(expected, query.ordering());
    }

    @Test
    void rejectsOffsetOverflowBeforeQuerying() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ProductQuery(Integer.MAX_VALUE, 10, "", "", "id", "asc", false));
    }
}
