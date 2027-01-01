package tin.dev.com.tss.identity.internal.mapper;

import org.mapstruct.*;

import tin.dev.com.tss.identity.internal.dto.request.RegisterStoreOwnerRequest;
import tin.dev.com.tss.identity.internal.dto.request.UserCreationRequest;
import tin.dev.com.tss.identity.internal.dto.request.UserUpdateRequest;
import tin.dev.com.tss.identity.internal.dto.response.UserListResponse;
import tin.dev.com.tss.identity.internal.dto.response.UserResponse;
import tin.dev.com.tss.identity.internal.entity.User;

@Mapper(componentModel = "spring")
public interface UserMapper {
    User toUser(UserCreationRequest request);

    User toStoreOwner(RegisterStoreOwnerRequest request);

    @Mapping(target = "isActive", source = "active")
    UserResponse toUserResponse(User user);

    @Mapping(target = "isActive", source = "active")
    UserListResponse toUserListResponse(User user);

    @Mapping(target = "password", ignore = true)
    @Mapping(target = "roles", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateUser(@MappingTarget User user, UserUpdateRequest request);
}
