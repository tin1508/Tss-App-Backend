package tin.dev.com.tss.identity.mapper;

import org.mapstruct.*;

import tin.dev.com.tss.identity.dto.request.RegisterStoreOwnerRequest;
import tin.dev.com.tss.identity.dto.request.UserCreationRequest;
import tin.dev.com.tss.identity.dto.request.UserUpdateRequest;
import tin.dev.com.tss.identity.dto.response.UserResponse;
import tin.dev.com.tss.identity.entity.User;

@Mapper(componentModel = "spring")
public interface UserMapper {
    User toUser(UserCreationRequest request);

    User toStoreOwner(RegisterStoreOwnerRequest request);

    UserResponse toUserResponse(User user);

    @Mapping(target = "roles", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateUser(@MappingTarget User user, UserUpdateRequest request);
}
