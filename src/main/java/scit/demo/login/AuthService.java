package scit.demo.login;


import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import scit.demo.exception.BusinessException;
import scit.demo.jwt.JwtTokenProvider;
import scit.demo.login.entity.User;
import scit.demo.login.entity.UserRole;
import scit.demo.refreshtoken.RefreshTokenService;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;
    private final JwtTokenProvider jwtTokenProvider;

    //회원가입
    @Transactional
    public User signUp(String email, String password, String name){
        if (userRepository.existsByEmail(email)) {
            throw new BusinessException(AuthErrorCode.DUPLICATED_EMAIL);
        }

        String encodedPassword = passwordEncoder.encode(password);

        User user = new User(
                encodedPassword,
                email,
                name,
                UserRole.USER
        );

        return userRepository.save(user);
    }
    //로그인 - 유저 확인 후 토큰 발급, 저장
    @Transactional
    public String login(String email, String password){
        User user = userRepository.findByEmail(email).orElseThrow(() -> new BusinessException(AuthErrorCode.USER_NOT_FOUND));

        if(!passwordEncoder.matches(password, user.getPassword())){
            throw new BusinessException(AuthErrorCode.INVALID_PASSWORD);
        }

        // accessToken 반환
        return refreshTokenService.issueToken(user);
    }

    //로그아웃 - refreshToken 지우기
    @Transactional
    public void logout(String email){
        //해당 유저가 존재하는지 검토
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(AuthErrorCode.USER_NOT_FOUND));

        refreshTokenService.deleteByUserId(user.getId());
    }

    //토큰 재발급
    @Transactional
    public String reissueToken(String token){
        String newAccessToken = refreshTokenService.reissueAccessToken(token);

        return  newAccessToken;
    }
}
