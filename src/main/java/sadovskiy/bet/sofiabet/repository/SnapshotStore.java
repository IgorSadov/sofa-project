package sadovskiy.bet.sofiabet.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;
import sadovskiy.bet.sofiabet.dto.MatchSnapshot;

import java.time.Duration;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class SnapshotStore {
    private final RedisTemplate<String, Object> redis;

    private String key(long eventId) {
        return "sofiabet:match:%d:snaps".formatted(eventId);
    }

    // кладём и подрезаем до maxItems, ставим TTL
    public void append(long eventId, MatchSnapshot snap, int maxItems, Duration ttl) {
        String k = key(eventId);
        redis.opsForList().leftPush(k, snap);
        redis.opsForList().trim(k, 0, maxItems - 1);
        redis.expire(k, ttl);
    }

    // читаем последние K (от новых к старым)
    @SuppressWarnings("unchecked")
    public List<MatchSnapshot> loadLast(long eventId, int lastItems) {
        var raw = redis.opsForList().range(key(eventId), 0, lastItems - 1);
        return (List<MatchSnapshot>)(List<?>) raw; // используем наш Jackson-сериализатор
    }
}