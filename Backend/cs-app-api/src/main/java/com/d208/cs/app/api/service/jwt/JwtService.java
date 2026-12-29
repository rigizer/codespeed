package com.d208.cs.app.api.service.jwt;

import com.d208.cs.app.api.dto.DataResponseDTO;
import com.d208.cs.app.api.dto.auth.Subject;
import com.d208.cs.app.api.dto.auth.LoginResponseDTO;
import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.repository.redis.RedisDao;
import com.d208.cs.common.util.member.MemberUtils;
import tools.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.time.Duration;
import java.util.Base64;
import java.util.Date;
import java.util.Objects;


@Component
@RequiredArgsConstructor
@Slf4j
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
                .subject(subjectString)
                .issuedAt(date)
                .expiration(new Date(date.getTime() + tokenLive))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    public Subject extractSubjectFromAtk(String atk) {
        // Jwt 파서에 key 설정 후 토큰 파싱 후 Claim 객체 가져옴
        String subjectStr = Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(atk).getPayload()
                .getSubject();
        return objectMapper.readValue(subjectStr, Subject.class);
    }

    public DataResponseDTO<?> reissueAtk(Member member) {
        String rtkInRedis = redisDao.getValues(MemberUtils.getRedisKeyForMember(member));
        LoginResponseDTO tokenResDto;
        if (Objects.isNull(rtkInRedis)){
            tokenResDto = LoginResponseDTO.builder().isExist(true).build();
            return DataResponseDTO.builder()
                    .data(tokenResDto)
                    .status(HttpStatus.UNAUTHORIZED.value())
                    .message("refresh token이 만료되었습니다.")
                    .statusName(HttpStatus.UNAUTHORIZED.name())
                    .build();
        }

        Subject atkSubject = Subject.atk(member);
        String atk = createToken(atkSubject, atkLive);
        tokenResDto = LoginResponseDTO.builder().accessToken(atk).isExist(true).build();
        return DataResponseDTO.builder()
                .data(tokenResDto)
                .status(HttpStatus.OK.value())
                .message("access token이 재발급 되었습니다.")
                .statusName(HttpStatus.OK.name())
                .build();
    }

    public Long getExpiration(String atk) {
        try {
            Jws<Claims> claimsJws = Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(atk);
            Date expiration = claimsJws.getPayload().getExpiration();
            return expiration.getTime() - new Date().getTime();
        } catch (SignatureException e) {
            // 서명 검증 실패
            // 예외 처리 또는 오류 메시지 출력
            log.warn("{} - accessToken : {}", e.getMessage(), atk);
            return null; // 또는 적절한 오류 처리 방식을 선택하여 반환
        } catch (NullPointerException e) {
            log.warn("{} - accessToken : {}", e.getMessage(), atk);
            return null;
        } catch (Exception e) {
            // 예외 처리 또는 오류 메시지 출력
            log.warn("{} - accessToken : {}", e.getMessage(), atk);
            return null; // 또는 적절한 오류 처리 방식을 선택하여 반환
        }
    }
}
