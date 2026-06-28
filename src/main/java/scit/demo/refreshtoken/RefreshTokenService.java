package scit.demo.refreshtoken;


import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import scit.demo.exception.BusinessException;
import scit.demo.jwt.JwtTokenProvider;
import scit.demo.login.entity.User;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtTokenProvider jwtTokenProvider;

    //- Token 발급 DB 저장
    //- refreshToken 조회
    //- refreshToken 삭제
    //- accessToken 재발급 흐름 처리

    @Transactional
    public String issueToken(User user) {
        String accessToken = jwtTokenProvider.createAccessToken(user);
        String refreshTokenValue = jwtTokenProvider.createRefreshToken(user);

        LocalDateTime expiresAt = jwtTokenProvider.getExpiration(refreshTokenValue)
                .toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();

        refreshTokenRepository.findByUser(user)
                .ifPresentOrElse(
                        refreshToken -> refreshToken.update(refreshTokenValue,expiresAt),
                        () -> refreshTokenRepository.save(
                                new RefreshToken(refreshTokenValue,expiresAt,user)
                        )
                );

        return accessToken;
    }

    // refreshToken 조회
    public RefreshToken getByUserId(Long userId) {
        return refreshTokenRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException(RefreshTokenErrorCode.REFRESH_TOKEN_NOT_FOUND));
    }

    // refreshToken 삭제
    @Transactional
    public void deleteByUserId(Long userId) {
        refreshTokenRepository.deleteByUserId(userId);
    }


    @Transactional
    public String reissueAccessToken(String expiredAccessToken) {
        // 이거 취약점임. 안되는거 꾸역꾸역 되게 만들어둔거라 위험.
        // Cookie로 refreshToken 정합성 검사하는게 젤 안전해보이던데
        Long userId = jwtTokenProvider.getUserIdFromExpiredToken(expiredAccessToken);

        RefreshToken savedRefreshToken = getByUserId(userId);

        //refreshToken이 만료되었을때
        if(savedRefreshToken.isExpired()){
            refreshTokenRepository.delete(savedRefreshToken);
            throw new BusinessException(RefreshTokenErrorCode.REFRESH_TOKEN_EXPIRED);
        }

        // refreshToken으로 발급 가능한지 검토 후 return 발급
        try {
            //token 정합성 검사.
            // validateToken에서 parseClaims는 잘못되면 예외를 던지기 때문에 try-catch로 구성
            jwtTokenProvider.validateToken(savedRefreshToken.getToken());

            //jwtprovier 메서드를 사용,
            //타입이 refresh가 아니라면 에러코드
            if (!"REFRESH".equals(jwtTokenProvider.getTokenType(savedRefreshToken.getToken()))) {
                throw new BusinessException(RefreshTokenErrorCode.INVALID_REFRESH_TOKEN);
            }
        } catch (JwtException | IllegalArgumentException e) {
            throw new BusinessException(RefreshTokenErrorCode.INVALID_REFRESH_TOKEN);
        }



        return jwtTokenProvider.createAccessToken(savedRefreshToken.getUser());


    }
}
