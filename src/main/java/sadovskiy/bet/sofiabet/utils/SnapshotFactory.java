package sadovskiy.bet.sofiabet.utils;

import sadovskiy.bet.sofiabet.dto.LiveEventsResponse;
import sadovskiy.bet.sofiabet.dto.MatchSnapshot;
import sadovskiy.bet.sofiabet.dto.MatchStatisticsResponse;

import java.time.Instant;
import java.util.Map;

public class SnapshotFactory {

    public static MatchSnapshot from(LiveEventsResponse.Event e,
                                     Map<String, MatchStatisticsResponse.StatisticItem> allByKey) {
        Double xgH = getD(allByKey, "expectedGoals", true);
        Double xgA = getD(allByKey, "expectedGoals", false);

        Double sotH = getD(allByKey, "shotsOnGoal", true);
        Double sotA = getD(allByKey, "shotsOnGoal", false);

        Double ckH = getD(allByKey, "cornerKicks", true);
        Double ckA = getD(allByKey, "cornerKicks", false);

        // possession приходит как проценты, homeValue/awayValue (0..100)
        Double possH = getD(allByKey, "ballPossession", true);
        Double possA = getD(allByKey, "ballPossession", false);

        Integer minute = null;
        if (e.getStatusTime() != null && e.getStartTimestamp() != null) {
            long now = Instant.now().getEpochSecond();
            long started = e.getStartTimestamp(); // секунды
            long elapsed = Math.max(0, now - started);
            minute = (int) (elapsed / 60); // грубо, без добавленного
        }

        return MatchSnapshot.builder()
                .eventId(e.getId())
                .capturedAtEpochSec(Instant.now().getEpochSecond())
                .minute(minute)
                .homeScore(e.getHomeScore() != null ? e.getHomeScore().getCurrent() : null)
                .awayScore(e.getAwayScore() != null ? e.getAwayScore().getCurrent() : null)
                .xgHome(xgH).xgAway(xgA)
                .sotHome(sotH).sotAway(sotA)
                .ckHome(ckH).ckAway(ckA)
                .possHome(possH).possAway(possA)
                .build();
    }

    private static Double getD(Map<String, MatchStatisticsResponse.StatisticItem> byKey,
                               String key, boolean home) {
        if (byKey == null) return null;
        var it = byKey.get(key);
        if (it == null) return null;
        return home ? it.getHomeValue() : it.getAwayValue();
    }
}