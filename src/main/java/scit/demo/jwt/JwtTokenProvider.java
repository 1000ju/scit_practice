package scit.demo.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import scit.demo.login.entity.User;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtTokenProvider {

    private final SecretKey secretKey;
    private final long accessExpiration;
    private final long refreshExpiration;

    //생성자
    public JwtTokenProvider(
            @Value("${spring.jwt.secret}") String secret,
            @Value("${spring.jwt.access-expiration}") long accessExpiration,
            @Value("${spring.jwt.refresh-expiration}") long refreshExpiration
    ) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessExpiration = accessExpiration;
        this.refreshExpiration = refreshExpiration;
    }

    //accessToken 생성자
    public String createAccessToken(User user) {
        return createToken(user, accessExpiration, "ACCESS");
    }
    //refreshToken 생성자
    public String createRefreshToken(User user) {
        return createToken(user, refreshExpiration, "REFRESH");
    }

    //토큰 생성 메서드 -> 식별자(id) 데이터(email,role, type)
    private String createToken(User user, long expirationMillis, String tokenType) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + expirationMillis);

        return Jwts.builder()
                .subject(String.valueOf(user.getId()))
                .claim("email", user.getEmail())
                .claim("role", user.getRole().name())
                .claim("type", tokenType)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }

    //토큰 검증
    public boolean validateToken(String token) {
        parseClaims(token);
        return true;
    }

    public Long getUserId(String token) {
        return Long.valueOf(parseClaims(token).getSubject());
    }
    public String getEmail(String token) {return parseClaims(token).get("email", String.class);}
    public String getRole(String token) {return parseClaims(token).get("role", String.class);}
    public String getTokenType(String token) {return parseClaims(token).get("type", String.class);}
    public Date getExpiration(String token) {return parseClaims(token).getExpiration();}


    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey) //토큰 유효성 검사 (형식, 서명, 기간, 값)
                .build()
                .parseSignedClaims(token)
                .getPayload();
                // JWT 안에 들어있는 정보를 Claims 객체로 꺼냅니다.
                // id, email, role, token-type, expiration
    }


    //기한 만료인 토큰에 한해서 userid를 복구 -> 취약점 존재
    public Long getUserIdFromExpiredToken(String token) {
        try {
            Claims claims = parseClaims(token);

            validateAccessTokenType(claims);

            return Long.valueOf(claims.getSubject());
        } catch (ExpiredJwtException e) {
            Claims claims = e.getClaims();

            validateAccessTokenType(claims);

            return Long.valueOf(claims.getSubject());
        }
    }

    private void validateAccessTokenType(Claims claims) {
        String tokenType = claims.get("type", String.class);

        if (!"ACCESS".equals(tokenType)) {
            throw new IllegalArgumentException("Access Token이 아닙니다.");
        }
    }

}