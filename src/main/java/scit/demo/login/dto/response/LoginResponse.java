package scit.demo.login.dto.response;

import scit.demo.login.entity.User;

public record LoginResponse(
        String accessToken,
        String email
) {
    public static LoginResponse of(String accessToken,  User user) {
        return new LoginResponse(accessToken, user.getEmail());
    }
}
