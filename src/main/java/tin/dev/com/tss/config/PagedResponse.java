package tin.dev.com.tss.config;


import java.util.Collections;
import java.util.List;

public record PagedResponse<T>(
        int currentPage,
        int totalPages,
        int pageSize,
        long totalElements
//        List<T> data = Collections.emptyList()
){
}
