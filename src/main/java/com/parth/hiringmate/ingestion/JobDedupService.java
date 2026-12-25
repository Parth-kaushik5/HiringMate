package com.parth.hiringmate.ingestion;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobDedupService {

    private static final String KEY_PREFIX = "hiringmate:job:seen:";

    private final StringRedisTemplate redisTemplate;

    @Value("${hiringmate.jobs.dedup-ttl-hours:168}")
    private long ttlHours;

    public boolean isSeen(String source, String externalId) {
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(buildKey(source, externalId)));
        } catch (Exception ex) {
            log.warn("Redis check failed for {}:{}, falling back to DB: {}",
                    source, externalId, ex.getMessage());
            return false;
        }
    }

    public void markSeen(String source, String externalId) {
        try {
            redisTemplate.opsForValue().set(
                    buildKey(source, externalId),
                    "1",
                    Duration.ofHours(ttlHours)
            );
        } catch (Exception ex) {
            log.warn("Redis markSeen failed for {}:{}: {}",
                    source, externalId, ex.getMessage());
        }
    }

    private String buildKey(String source, String externalId) {
        return KEY_PREFIX + source + ":" + externalId;
    }
}