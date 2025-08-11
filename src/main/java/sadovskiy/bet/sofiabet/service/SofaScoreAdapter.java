package sadovskiy.bet.sofiabet.service;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import sadovskiy.bet.sofiabet.dto.LiveEventsResponse;
import sadovskiy.bet.sofiabet.dto.MatchStatisticsResponse;
import sadovskiy.bet.sofiabet.interfaces.LiveStatsSource;

@Service
@RequiredArgsConstructor
@Slf4j
public class SofaScoreAdapter implements LiveStatsSource  {

    private final WebClient webClient;

    @Value("${source.sofascore.base-url}")
    private String baseUrl;

    @Override
    public String name() {
        return "sofaScore";
    }

    @Retryable(maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2))
    @Override
    public LiveEventsResponse fetchLiveSafe() {
        String url = baseUrl + "/sport/football/events/live";
        log.info("Fetching live events from SofaScore: {}", url);
        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(LiveEventsResponse.class)
                .block();
    }

    // SofaScoreAdapter.java
    @Retryable(
            maxAttempts = 3,
            backoff = @Backoff(delay = 1000, multiplier = 2),
            include = { java.io.IOException.class, org.springframework.web.reactive.function.client.WebClientRequestException.class }, // сеть
            exclude = { org.springframework.web.reactive.function.client.WebClientResponseException.NotFound.class } // 404 не ретраим
    )
    @Override
    public MatchStatisticsResponse fetchMatchStatsSafe(long eventId) {
        String url = baseUrl + "/event/" + eventId + "/statistics";
        log.info("Fetching match stats from SofaScore: {}", url);

        return webClient.get()
                .uri(url)
                .exchangeToMono(resp -> {
                    if (resp.statusCode().is2xxSuccessful()) {
                        return resp.bodyToMono(MatchStatisticsResponse.class);
                    }
                    if (resp.statusCode().value() == 404) {
                        // Статистики нет — вернём null и спокойно пропустим матч
                        log.debug("No stats (404) for event {}", eventId);
                        return reactor.core.publisher.Mono.empty();
                    }
                    // Остальное — как ошибка
                    return resp.createException().flatMap(reactor.core.publisher.Mono::error);
                })
                .block();
    }

//    @Override
//    public String name() {
//        return null;
//    }
//
//    @Override
//    public LiveEventsResponse fetchLiveSafe() {
//        return null;
//    }

//    @Override
//    public MatchStatisticsResponse fetchMatchStatsSafe(long eventId) {
//        return null;
//    }

}
