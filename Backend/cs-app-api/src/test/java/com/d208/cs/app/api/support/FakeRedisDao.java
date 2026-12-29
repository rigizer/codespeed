package com.d208.cs.app.api.support;

import com.d208.cs.common.repository.redis.RedisDao;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/** Redis 서버 없이 테스트하기 위한 메모리 구현. 만료 시간은 처리하지 않는다. */
public class FakeRedisDao extends RedisDao {
    private final Map<String, String> store = new ConcurrentHashMap<>();

    public FakeRedisDao() {
        super(null);
    }

    public void clear() {
        store.clear();
    }

    @Override
    public void setValues(String key, String data) {
        store.put(key, data);
    }

    @Override
    public void setValues(String key, String data, Duration duration) {
        store.put(key, data);
    }

    @Override
    public void setValues(String key, String data, Long expiration, TimeUnit timeUnit) {
        store.put(key, data);
    }

    @Override
    public String getValues(String key) {
        return store.get(key);
    }

    @Override
    public long increment(String key, Duration duration) {
        return Long.parseLong(store.merge(key, "1", (count, one) -> String.valueOf(Long.parseLong(count) + 1)));
    }

    @Override
    public void deleteValues(String key) {
        store.remove(key);
    }
}
