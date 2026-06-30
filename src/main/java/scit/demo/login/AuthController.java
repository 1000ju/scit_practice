package scit.demo.login;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import scit.demo.exception.BusinessException;
import scit.demo.login.dto.request.LoginRequest;
import scit.demo.login.dto.request.SignupRequest;
import scit.demo.login.dto.response.LoginResponse;
import scit.demo.login.dto.response.ReissueResponse;
import scit.demo.login.dto.response.SignupResponse;
import scit.demo.login.entity.User;

import static scit.demo._config.SwaggerConfig.SECURITY_SCHEME_NAME;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "인증", description = "회원가입, 로그인 및 JWT 관리 API")
public class AuthController {
    private final AuthService authService;

    @Operation(
            summary = "회원가입",
            description = "이메일과 비밀번호로 새로운 사용자를 생성합니다."
    )
    @PostMapping("/signup")
    public SignupResponse signup(@Valid @RequestBody SignupRequest request) {
        User user = authService.signUp(
                request.email(),
                request.password(),
                request.name()
        );

        return new SignupResponse(user.getName());
    }




    @Operation(
            summary = "로그인",
            description = "로그인에 성공하면 Access Token을 반환합니다."
    )
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        String accessToken = authService.login(request.email(), request.password());

        LoginResponse response = new LoginResponse(accessToken, request.email());
        return response;
    }



    @Operation(
            summary = "로그아웃",
            description = "인증된 사용자의 Refresh Token을 삭제합니다."
    )
    @PostMapping("/logout")
    public void logout(Authentication authentication) {

        authService.logout(authentication.getName());
    }



    @Operation(
            summary = "Access Token 재발급",
            description = "Access Token을 이용해 새로운 Access Token을 발급합니다. 임의로 header에서 뽑아서 사용중.  cookie-refreshToken구조로 변경하면 임의로 추출할 필요가 없음. filter에서 막혀서 api가 안될 수도 있음"
    )
    //@SecurityRequirement(name = SECURITY_SCHEME_NAME)
    @PostMapping("/reissue")
    public ReissueResponse reissue(
            @Parameter(hidden = true)
            @RequestHeader("Authorization")
            String authorization
    ) {

        String expiredAccessToken = extractBearerToken(authorization);

        ReissueResponse newAccessToken = new ReissueResponse(authService.reissueToken(expiredAccessToken));
        return newAccessToken;
    }

    private String extractBearerToken(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new BusinessException(AuthErrorCode.INVALID_TOKEN);
        }

        return authorization.substring(7);
    }
}
