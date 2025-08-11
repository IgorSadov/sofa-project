package sadovskiy.bet.sofiabet.service;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RedisHealthProbe implements CommandLineRunner {
    private final RedisTemplate<String, Object> redis;

    @Override public void run(String... args) {
        try {
            redis.opsForValue().set("sofiabet:probe", "ok");
            Object v = redis.opsForValue().get("sofiabet:probe");
            log.info("Redis probe: {}", v);
        } catch (Exception e) {
            log.warn("Redis not reachable: {}", e.getMessage());
        }
    }
}