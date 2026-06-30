package scit.demo._config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 브라우저 프론트엔드가 다른 origin에서 API를 호출할 수 있도록 허용합니다.
    // 예: React localhost:3000, Vite localhost:5173 -> Spring Boot localhost:8080
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // 실제 프론트엔드가 실행되는 주소만 허용합니다.
        configuration.setAllowedOrigins(List.of(
                "http://localhost:3000",
                "http://localhost:5173"
        ));

        // 프론트에서 사용하는 HTTP 메서드와 preflight 요청을 허용합니다.
        configuration.setAllowedMethods(List.of(
                "GET",
                "POST",
                "PATCH",
                "DELETE",
                "OPTIONS"
        ));

        // JWT 인증과 JSON 요청에 필요한 헤더입니다.
        configuration.setAllowedHeaders(List.of(
                "Authorization",
                "Content-Type"
        ));

        // 프론트에서 응답 헤더의 Authorization 값을 읽어야 할 때 필요합니다.
        configuration.setExposedHeaders(List.of(
                "Authorization"
        ));

        // 현재는 JWT를 Authorization 헤더로 주고받기 때문에 쿠키 인증을 사용하지 않습니다.
        configuration.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        return http
                // Security 필터 체인에서 위 CORS 설정을 사용합니다.
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .logout(logout -> logout.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .exceptionHandling(exception ->
                        exception.authenticationEntryPoint(
                                jwtAuthenticationEntryPoint
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        // 브라우저가 실제 요청 전 보내는 CORS preflight 요청입니다.
                        .requestMatchers(HttpMethod.OPTIONS, "/**")
                        .permitAll()

                        // 인증 없이 접근 가능
                        .requestMatchers(
                                "/api/auth/signup",
                                "/api/auth/login",
                                "/api/auth/reissue",
                                "/v3/api-docs/**",
                                "/v3/api-docs.yaml",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()

                        // 아래 상세 API들은 "/api/events/**" 보다 먼저 검사되어야 합니다.
                        // 그렇지 않으면 신청자 목록, 피드백, 대시보드가 공개 조회 API로 처리될 수 있습니다.
                        .requestMatchers(HttpMethod.POST, "/api/events/*/applications").hasRole("USER")
                        .requestMatchers(HttpMethod.GET, "/api/events/*/applications").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.POST, "/api/events/*/feedbacks").hasRole("USER")
                        .requestMatchers(HttpMethod.GET, "/api/events/*/feedbacks").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/dashboard").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/events/*/dashboard").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.PATCH, "/api/applications/*/approve").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/applications/*/reject").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/applications/*/attendance").hasRole("ADMIN")

                        // 공개 행사 조회 API입니다.
                        // 위의 관리자용 /api/events/*/... 규칙보다 뒤에 있어야 합니다.
                        .requestMatchers(HttpMethod.GET, "/api/events/**").permitAll()

                        // 행사 생성 / 수정 / 삭제는 관리자만 가능합니다.
                        .requestMatchers(HttpMethod.POST, "/api/events").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/events/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/events/**").hasRole("ADMIN")

                        // 기타 관리자 API
                        .requestMatchers("/admin/**")
                        .hasRole("ADMIN")

                        // 위에서 지정하지 않은 요청은 로그인 필요
                        .anyRequest()
                        .authenticated()
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                )

                .build();
    }
}
