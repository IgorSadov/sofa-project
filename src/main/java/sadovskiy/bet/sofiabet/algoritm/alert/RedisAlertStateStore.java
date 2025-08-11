package sadovskiy.bet.sofiabet.algoritm.alert;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;
import sadovskiy.bet.sofiabet.algoritm.enums.FirePolicy;
import sadovskiy.bet.sofiabet.algoritm.interfaces.AlertStateStore;

import java.time.Duration;

@Repository
@RequiredArgsConstructor
public class RedisAlertStateStore implements AlertStateStore {
    private final StringRedisTemplate redis;

    private String key(String ruleId, long eventId, String halfKey) {
        // halfKey: "H1" / "H2" / "-" (для ONCE_PER_MATCH используем "-")
        return "sofiabet:alert:" + eventId + ":" + ruleId + ":" + halfKey;
    }

    @Override
    public boolean canFire(String ruleId, long eventId, int minute, String halfKey,
                           FirePolicy policy, int cooldownMin) {

        String k = key(ruleId, eventId, policy == FirePolicy.ONCE_PER_MATCH ? "-" : halfKey);

        switch (policy) {
            case ONCE_PER_MATCH:
                return Boolean.TRUE.equals(redis.opsForValue().setIfAbsent(k, "1", Duration.ofHours(4)));
            case ONCE_PER_HALF:
                return Boolean.TRUE.equals(redis.opsForValue().setIfAbsent(k, "1", Duration.ofHours(2)));
            case MULTIPLE:
                // cooldown ключ
                String cooldownKey = k + ":cd";
                return Boolean.TRUE.equals(redis.opsForValue().setIfAbsent(
                        cooldownKey, "1", Duration.ofMinutes(cooldownMin)));
            default:
                return false;
        }
    }

    @Override
    public void markFired(String ruleId, long eventId, int minute, String halfKey) {
        // Ничего дополнительно не нужно: мы уже setIfAbsent с TTL сделали в canFire()
    }
}
