package tech.hemantsharma.findmycab.ride;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import tech.hemantsharma.findmycab.cab.CabType;

import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class DemandService {
    private final StringRedisTemplate stringRedisTemplate;

    // Every request from the user to book a ride must be recorded for 5 mins for `demand:CabType:lat:lon`
    public long recordRequest(CabType cabType, Double latitude, Double longitude) {
        String key = key(cabType, latitude, longitude);
        Long count = stringRedisTemplate.opsForValue().increment(key);
        stringRedisTemplate.expire(key, Duration.ofMinutes(5));
        return count == null ? 0 : count;
    }

    // Calculate demand based on all requests made by N no. of users in the last 5 mins for `demand:CabType:lat:lon`
    public long currentDemand(CabType cabType, Double latitude, Double longitude) {
        String value = stringRedisTemplate.opsForValue().get(key(cabType, latitude, longitude));
        return value == null ? 0 : Long.parseLong(value);
    }

    public String key(CabType cabType, Double latitude, Double longitude) {
        long row = (long) Math.floor(latitude / 0.03);
        long col = (long) Math.floor(longitude / 0.03);
        long window = Instant.now().getEpochSecond() / 300;
        return "demand:%s:%d:%d:%d".formatted(cabType.name(), row, col, window);
    }
}
