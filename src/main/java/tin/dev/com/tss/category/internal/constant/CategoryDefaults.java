package tin.dev.com.tss.category.internal.constant;

import java.util.List;

public record CategoryDefaults(String icon, String name, List<String> children) {
    public static final List<CategoryDefaults> ALL = List.of(
            new CategoryDefaults(
                    "🥤",
                    "Đồ uống",
                    List.of("Nước đóng chai", "Nước ngọt", "Nước tăng lực", "Cà phê", "Trà", "Nước ép trái cây")),
            new CategoryDefaults("🥛", "Sữa và trứng", List.of()),
            new CategoryDefaults("🍪", "Bánh kẹo và đồ ăn vặt", List.of()),
            new CategoryDefaults("🍜", "Thực phẩm ăn liền", List.of()),
            new CategoryDefaults("🍚", "Gạo và ngũ cốc", List.of()),
            new CategoryDefaults("🧂", "Gia vị và nguyên liệu nấu ăn", List.of()),
            new CategoryDefaults("🧴", "Chăm sóc cá nhân", List.of()),
            new CategoryDefaults("🧹", "Đồ gia dụng", List.of()));
}
