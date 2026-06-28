package scit.demo.login.dto.response;

import scit.demo.login.entity.User;

public record SignupResponse(String name) {
    public static SignupResponse from(User user) {
        return new SignupResponse(user.getName());
    }
}
