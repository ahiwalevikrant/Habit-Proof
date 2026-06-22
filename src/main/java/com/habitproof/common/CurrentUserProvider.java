package com.habitproof.common;

import com.habitproof.user.UserEntity;
import com.habitproof.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Helper that resolves the currently authenticated UserEntity from the SecurityContext.
 * Inject this into any service that needs the current user.
 */
@Component
@RequiredArgsConstructor
public class CurrentUserProvider {

    private final UserRepository userRepository;

    /**
     * Returns the UserEntity for the currently authenticated user.
     * Throws AppException.unauthorized() if context is empty.
     */
    public UserEntity getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> AppException.unauthorized(
                        ErrorCode.USER_NOT_FOUND, "Authenticated user not found"));
    }

    /**
     * Returns the email (principal name) of the current user without a DB lookup.
     */
    public String getCurrentEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
