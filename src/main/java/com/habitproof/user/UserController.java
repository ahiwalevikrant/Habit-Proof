package com.habitproof.user;

import com.habitproof.common.ApiResponse;
import com.habitproof.common.CurrentUserProvider;
import com.habitproof.user.dto.UserProfileResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final CurrentUserProvider currentUserProvider;

    @GetMapping("/me")
    public ApiResponse<UserProfileResponse> getCurrentUser() {
        UserEntity user = currentUserProvider.getCurrentUser();
        UserProfileResponse profile = UserProfileResponse.builder()
                .id(user.getPublicId())
                .name(user.getName())
                .email(user.getEmail())
                .faceEnrolled(user.isFaceEnrolled())
                .status(user.getStatus().name())
                .build();
        return ApiResponse.success(profile);
    }
}
