package tin.dev.com.tss.category.internal.configuration;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tin.dev.com.tss.category.internal.constant.CategoryDefaults;
import tin.dev.com.tss.category.internal.entity.Category;
import tin.dev.com.tss.category.internal.repository.CategoryRepository;

@Component
@Order(3)
@RequiredArgsConstructor
public class CategoryInitializer implements CommandLineRunner {
    private final CategoryRepository categories;
    private final JdbcTemplate jdbc;

    private record Key(String parentId, String name) {
        Key {
            name = name.strip().toLowerCase(Locale.ROOT);
        }
    }

    @Override
    @Transactional
    public void run(String... args) {
        jdbc.execute("LOCK TABLE categories IN SHARE ROW EXCLUSIVE MODE");
        Map<Key, Category> system = new HashMap<>();
        for (Category c : categories.findByOwnerIdIsNull()) {
            system.put(new Key(c.getParentId(), c.getCategoryName()), c);
        }
        for (var seed : CategoryDefaults.ALL) {
            Category root = ensure(system, null, seed.name(), seed.icon());
            for (String child : seed.children()) {
                ensure(system, root.getId(), child, null);
            }
        }
        categories.flush();
    }

    private Category ensure(Map<Key, Category> system, String parent, String name, String icon) {
        return system.computeIfAbsent(
                new Key(parent, name),
                ignored -> categories.save(Category.builder()
                        .ownerId(null)
                        .parentId(parent)
                        .categoryName(name)
                        .icon(icon)
                        .build()));
    }
}
