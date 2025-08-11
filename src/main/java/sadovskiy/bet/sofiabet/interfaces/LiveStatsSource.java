package sadovskiy.bet.sofiabet.interfaces;

import sadovskiy.bet.sofiabet.dto.LiveEventsResponse;
import sadovskiy.bet.sofiabet.dto.MatchStatisticsResponse;


/**
 * Список всех матчей с их статистикой.
 * Если нет статистики — матч не включается в список.
 * Если нет матча — исключение.
 */
public interface LiveStatsSource {
    String name(); // "sofascore", "apifootball", ...

    /** Список всех лайв событий. Должен НЕ кидать исключения на «нормальные» пустоты. */
    LiveEventsResponse fetchLiveSafe();

    /** Статистика по матчу. На 404/нет-данных — вернуть null, а не кидать. */
    MatchStatisticsResponse fetchMatchStatsSafe(long eventId);

}
