package com.d208.cs.app.api.service.limit;

import com.d208.cs.common.exception.ServiceException;
import com.d208.cs.common.repository.redis.RedisDao;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.time.Duration;

/** 비용이 드는 외부 API를 한 회원이 정해진 시간 동안 호출할 수 있는 횟수를 제한한다. */
@Component
@RequiredArgsConstructor
public class RateLimiter {
    private final RedisDao redisDao;

    public void check(String name, int memberId, int limit, Duration window) {
        long count = redisDao.increment("rate-limit:%s:%d".formatted(name, memberId), window);
        if (count > limit) {
            throw new ServiceException(HttpStatus.TOO_MANY_REQUESTS, "요청이 너무 많습니다. 잠시 후 다시 시도해 주세요");
        }
    }
}
