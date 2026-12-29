package com.d208.cs.app.api.config;


import com.d208.cs.app.api.config.jwt.CustomAuthenticationEntryPoint;
import com.d208.cs.app.api.service.jwt.JwtService;
import com.d208.cs.app.api.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class AppConfig {

    private final CustomAuthenticationEntryPoint customAuthenticationEntryPoint;
    private final JwtService jwtService;
    private final MemberService memberService;

    // 로그인하지 않아도 되는 주소. API 문서의 자물쇠 표시에도 쓴다
    public static final String[] ALLOWED_ENDPOINT = {
            "/members/kakao-login",
            "/members/google-login",
            "/test",
            // SWAGGER_ENABLED를 켜지 않으면 404로 응답한다
            "/swagger-ui/**",
            "/v3/api-docs/swagger-config",
            "/v3/api-docs"
    };

    /** SecurityFilterChain : Spring Security 필터 체인에서 가장 첫 번째 필터
     * @param http : filterchain을 거치는 요청 http
     * @return http에 authorizedRequests 설정 추가 후 리런. 특정 url 접근 허용
     * @throws Exception
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // 필터체인 구성
        http.csrf(AbstractHttpConfigurer::disable)
                .exceptionHandling(exception -> exception.authenticationEntryPoint(customAuthenticationEntryPoint))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(ALLOWED_ENDPOINT).permitAll()
                        .anyRequest().authenticated())
                .addFilterBefore(new JwtAuthenticationFilter(jwtService, memberService),
                            UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
