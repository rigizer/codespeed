package com.d208.cs.app.api.service.jwt;

import com.d208.cs.app.api.dto.DataResponseDTO;
import com.d208.cs.app.api.dto.auth.Subject;
import com.d208.cs.app.api.dto.auth.LoginResponseDTO;
import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.repository.redis.RedisDao;
import com.d208.cs.common.util.member.MemberUtils;
import tools.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.time.Duration;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.TimeUnit;


@Component
@RequiredArgsConstructor
public class JwtService {
    private static final int MIN_KEY_LENGTH = 32;

    private final ObjectMapper objectMapper;
    private final RedisDao redisDao;

    @Value("${spring.jwt.key}")
    private String key;
    @Value("${spring.jwt.live.atk}")
    private Long atkLive;
    @Value("${spring.jwt.live.rtk}")
    private Long rtkLive;

    private SecretKey signingKey;

    @PostConstruct // 스프링 빈이 생성된 후 자동으로 초기화 메서드 실행
    protected void init() {
        int keyLength = key.getBytes().length;
        if (keyLength < MIN_KEY_LENGTH) {
            throw new IllegalStateException("JWT_KEY가 %d바이트로 너무 짧습니다. 32바이트 이상의 무작위 값으로 설정하세요. (예: openssl rand -hex 32)".formatted(keyLength));
        }

        // 키값을 암호화하여 저장
        key = Base64.getEncoder().encodeToString(key.getBytes());
        signingKey = Keys.hmacShaKeyFor(key.getBytes());
    }

    public LoginResponseDTO createTokenByLogin(Member member, boolean isExist) {
        // access token 생성
        String atk = createToken(Subject.atk(member), atkLive);
        String rtk = createToken(Subject.rtk(member), rtkLive);
        // Redis에 refresh token 관리

        redisDao.setValues(MemberUtils.getRedisKeyForMember(member), rtk, Duration.ofMillis(rtkLive));
        return LoginResponseDTO.builder()
                .accessToken(atk)
                .refreshToken(rtk)
                .isExist(isExist)
                .isLeft(member.isLeave())
                .build();
    }
    // 토큰은 발행 유저 정보, 발행 시간, 유효 시간, 그리고 해싱 알고리즘과 키를 설정
    private String createToken(Subject subject, Long tokenLive) {
        String subjectString = objectMapper.writeValueAsString(subject);
        Date date = new Date();
        return Jwts.builder()
                .id(UUID.randomUUID().toString()) // 같은 초에 다시 로그인해도 차단된 이전 토큰과 달라야 한다
                .subject(subjectString)
                .issuedAt(date)
                .expiration(new Date(date.getTime() + tokenLive))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    public Subject extractSubjectFromAtk(String atk) {
        // Jwt 파서에 key 설정 후 토큰 파싱 후 Claim 객체 가져옴
        return objectMapper.readValue(parse(atk).getSubject(), Subject.class);
    }

    /** 요청에 쓰인 refresh token이 저장된 값과 같을 때만 access token을 다시 발급한다. 앱이 access token만 저장하므로 refresh token은 바꾸지 않는다. */
    public DataResponseDTO<LoginResponseDTO> reissueAtk(Member member, String rtk) {
        String rtkInRedis = redisDao.getValues(MemberUtils.getRedisKeyForMember(member));
        LoginResponseDTO tokenResDto;
        if (rtkInRedis == null || !rtkInRedis.equals(rtk)) {
            tokenResDto = LoginResponseDTO.builder().isExist(true).build();
            return DataResponseDTO.<LoginResponseDTO>builder()
                    .data(tokenResDto)
                    .status(HttpStatus.UNAUTHORIZED.value())
                    .message("refresh token이 만료되었습니다.")
                    .statusName(HttpStatus.UNAUTHORIZED.name())
                    .build();
        }

        Subject atkSubject = Subject.atk(member);
        String atk = createToken(atkSubject, atkLive);
        tokenResDto = LoginResponseDTO.builder().accessToken(atk).isExist(true).build();
        return DataResponseDTO.<LoginResponseDTO>builder()
                .data(tokenResDto)
                .status(HttpStatus.OK.value())
                .message("access token이 재발급 되었습니다.")
                .statusName(HttpStatus.OK.name())
                .build();
    }

    /** 토큰의 남은 시간만큼 사용을 차단한다. 만료되었거나 이 서버가 발급하지 않은 토큰은 이미 쓸 수 없으므로 무시한다. */
    public void block(String token) {
        Claims claims;
        try {
            claims = parse(token);
        } catch (JwtException | IllegalArgumentException e) {
            return;
        }
        long remaining = claims.getExpiration().getTime() - System.currentTimeMillis();
        if (remaining > 0) {
            redisDao.setValues(blockKey(claims, token), "logout", remaining, TimeUnit.MILLISECONDS);
        }
    }

    public boolean isBlocked(String token) {
        return redisDao.getValues(blockKey(parse(token), token)) != null;
    }

    // 같은 토큰도 서명의 마지막 글자를 다르게 적을 수 있으므로 문자열이 아닌 ID로 구분한다. ID가 없는 토큰은 이전 버전이 발급한 것이다.
    private static String blockKey(Claims claims, String token) {
        return claims.getId() == null ? token : "blocked:" + claims.getId();
    }

    private Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public void deleteRefreshToken(Member member) {
        redisDao.deleteValues(MemberUtils.getRedisKeyForMember(member));
    }
}
