package tin.dev.com.tss.identity.internal.service;

import java.util.HashSet;
import java.util.Set;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import tin.dev.com.tss.common.exception.AppException;
import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.common.response.PagedResponse;
import tin.dev.com.tss.identity.api.OwnerAccess;
import tin.dev.com.tss.identity.api.annotation.IsAdmin;
import tin.dev.com.tss.identity.internal.configuration.CurrentUser;
import tin.dev.com.tss.identity.internal.constant.PredefinedRole;
import tin.dev.com.tss.identity.internal.dto.request.RegisterStoreOwnerRequest;
import tin.dev.com.tss.identity.internal.dto.request.UserCreationRequest;
import tin.dev.com.tss.identity.internal.dto.request.UserUpdateRequest;
import tin.dev.com.tss.identity.internal.dto.response.UserListResponse;
import tin.dev.com.tss.identity.internal.dto.response.UserResponse;
import tin.dev.com.tss.identity.internal.entity.Role;
import tin.dev.com.tss.identity.internal.entity.User;
import tin.dev.com.tss.identity.internal.mapper.UserMapper;
import tin.dev.com.tss.identity.internal.repository.RoleRepository;
import tin.dev.com.tss.identity.internal.repository.UserRepository;
import tin.dev.com.tss.store.api.StoreApi;
import tin.dev.com.tss.store.api.dto.CreateStoreRequest;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class UserService {
    UserRepository userRepository;
    UserMapper userMapper;
    StoreApi storeApi;
    RoleRepository roleRepository;
    PasswordEncoder passwordEncoder;
    CurrentUser currentUser;
    ApplicationEventPublisher events;

    // create a new store owner
    @Transactional
    public UserResponse registerNewStoreOwner(RegisterStoreOwnerRequest request) {
        if (userRepository.existsByEmail(request.email())) throw new AppException(ErrorCode.USER_EXISTED);
        if (userRepository.existsByPhoneNumber(request.phoneNumber())) throw new AppException(ErrorCode.USER_EXISTED);
        var storeOwner = userMapper.toStoreOwner(request);

        storeOwner.setUsername(request.email());
        storeOwner.setPassword(passwordEncoder.encode(request.password()));
        storeOwner.activate();

        // assign STORE_OWNER role
        Role storeOwnerRole = roleRepository
                .findById(PredefinedRole.STORE_OWNER_ROLE)
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_EXISTED));

        storeOwner.addRole(storeOwnerRole);

        userRepository.save(storeOwner);

        storeApi.createForOwner(
                storeOwner.getId(),
                new CreateStoreRequest(
                        request.storeName(),
                        request.storeEmail(),
                        request.location(),
                        request.businessHours(),
                        request.storePicture()));
        events.publishEvent(new OwnerAccess(storeOwner.getId()));
        return userMapper.toUserResponse(storeOwner);
    }

    @Transactional
    @IsAdmin
    public UserResponse createUser(UserCreationRequest request) {
        if (userRepository.existsByUsername(request.username())) throw new AppException(ErrorCode.USER_EXISTED);
        User user = userMapper.toUser(request);

        user.setPassword(passwordEncoder.encode(request.password()));

        return userMapper.toUserResponse(userRepository.save(user));
    }

    @Transactional
    @IsAdmin
    public UserResponse updateUser(String userId, UserUpdateRequest request) {
        var user = userRepository.findById(userId).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        userMapper.updateUser(user, request);
        if (request.username() != null) {
            boolean checkUsername = userRepository.existsByUsername(request.username());
            if (checkUsername) throw new AppException(ErrorCode.USER_EXISTED);
            else {
                user.setUsername(request.username());
            }
        }
        if (request.password() != null && !request.password().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.password()));
        }
        if (request.roles() != null) {
            Set<String> roleNames = new HashSet<>(request.roles());
            var roles = roleRepository.findAllById(roleNames);
            if (roles.size() != roleNames.size()) {
                throw new AppException(ErrorCode.ROLE_NOT_EXISTED);
            }
            user.setRoles(new HashSet<>(roles));
        }

        return userMapper.toUserResponse(userRepository.save(user));
    }

    @Transactional
    @IsAdmin
    public void deleteUser(String userId) {
        userRepository.deleteById(userId);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('VIEW_USER')")
    public UserResponse getUser(String userId) {
        var user = userRepository.findById(userId).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        return userMapper.toUserResponse(user);
    }

    @Transactional
    @PreAuthorize("hasAuthority('VIEW_USER')")
    public PagedResponse<UserListResponse> getUsers(int page, int size) {
        Pageable pageable = PageRequest.of(
                page, size, Sort.by("createdAt").descending().and(Sort.by("id").ascending()));
        var pageData = userRepository.findAll(pageable);
        Page<UserListResponse> users = pageData.map(userMapper::toUserListResponse);
        return PagedResponse.from(users);
    }

    @PostAuthorize("returnObject.username == authentication.name")
    public UserResponse getUserById(String id) {
        log.info("In method get user by id");
        return userMapper.toUserResponse(
                userRepository.findById(id).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED)));
    }

    @Transactional(readOnly = true)
    public UserResponse getMyInfo() {
        var username = currentUser.getCurrentUsername();

        User user = userRepository
                .findByEmailOrUsername(username, username)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        return userMapper.toUserResponse(user);
    }
}
