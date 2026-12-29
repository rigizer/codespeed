package com.d208.cs.app.api.config;

import com.d208.cs.app.api.config.jwt.BearerToken;
import com.d208.cs.app.api.dto.auth.Subject;
import com.d208.cs.app.api.service.MemberService;
import com.d208.cs.app.api.service.jwt.JwtService;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.core.JacksonException;

import java.io.IOException;

/** 토큰이 유효하면 인증 정보를 설정한다. 유효하지 않으면 그대로 넘겨 인증이 필요한 주소에서 401로 응답하게 한다. */
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private static final String REISSUE_PATH = "/members/reissue";

    private final JwtService jwtService;
    private final MemberService memberService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String token = BearerToken.from(request);
        if (token != null) {
            try {
                authenticate(request, token);
            } catch (ExpiredJwtException e) {
                request.setAttribute("exception", "만료된 토큰입니다.");
            } catch (JwtException | IllegalArgumentException | JacksonException | UsernameNotFoundException e) {
                request.setAttribute("exception", "유효하지 않은 토큰입니다.");
            }
        }
        filterChain.doFilter(request, response);
    }

    private void authenticate(HttpServletRequest request, String token) {
        Subject subject = jwtService.extractSubjectFromAtk(token);

        // refresh token은 재발급에만, access token은 그 밖의 주소에만 쓸 수 있다
        boolean isReissue = request.getRequestURI().equals(request.getContextPath() + REISSUE_PATH);
        if (isReissue != "RTK".equals(subject.getType())) {
            throw new JwtException("토큰 종류가 맞지 않습니다.");
        }
        // 로그아웃하거나 탈퇴할 때 차단한 토큰
        if (jwtService.isBlocked(token)) {
            throw new JwtException("차단된 토큰입니다.");
        }

        UserDetails userDetails = memberService.loadUserByUsername(subject.getEmail(), subject.getProvider());
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(userDetails, "", userDetails.getAuthorities()));
    }
}
