package tin.dev.com.tss.common.response;

import java.util.List;

import org.springframework.data.domain.Page;

public record PagedResponse<T>(
        int currentPage, int totalPages, int pageSize, long totalElements, boolean last, List<T> data) {
    public static <T> PagedResponse<T> from(Page<T> page) {
        return new PagedResponse<>(
                page.getNumber(),
                page.getTotalPages(),
                page.getSize(),
                page.getTotalElements(),
                page.isLast(),
                page.getContent());
    }
}
