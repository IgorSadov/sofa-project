package sadovskiy.bet.sofiabet.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import sadovskiy.bet.sofiabet.dto.LiveEventsResponse;
import sadovskiy.bet.sofiabet.dto.MatchStatisticsResponse;
import sadovskiy.bet.sofiabet.interfaces.LiveStatsSource;


@Service
@RequiredArgsConstructor
@Slf4j
public class ApiFootballAdapter implements LiveStatsSource {

    private final WebClient webClient;

    @Value("${source.apifootball.enabled:false}")
    private boolean enabled;

    @Value("${source.apifootball.base-url:}")
    private String baseUrl;

    @Value("${source.apifootball.key:}")
    private String apiKey;

    @Override
    public String name() {
        return "apiFootball";
    }

    @Override
    public LiveEventsResponse fetchLiveSafe() {
        if (!enabled) return new LiveEventsResponse();
        // TODO: вызвать их эндпоинт, замаппить в LiveEventsResponse
        return new LiveEventsResponse();
    }

    @Override
    public MatchStatisticsResponse fetchMatchStatsSafe(long eventId) {
        if (!enabled) return null;
        // TODO: вызвать их эндпоинт, замаппить в MatchStatisticsResponse
        return null;
    }
}
