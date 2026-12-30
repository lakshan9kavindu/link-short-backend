package dev.kavindu.link_short.dto;

import dev.kavindu.link_short.entity.User;

public record RegisterResponse(
        Long id,
        String email,
        String name,
        boolean isVerified
) {

    public static RegisterResponse from(User user) {
        return new RegisterResponse(
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.isVerified()
        );
    }

}
