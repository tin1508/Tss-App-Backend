package tin.dev.com.tss.category.internal.mapper;

import org.mapstruct.Mapper;

import tin.dev.com.tss.category.internal.dto.response.CategoryResponse;
import tin.dev.com.tss.category.internal.entity.Category;

@Mapper(componentModel = "spring")
public interface CategoryMapper {
    CategoryResponse toCategoryResponse(Category category);
}
