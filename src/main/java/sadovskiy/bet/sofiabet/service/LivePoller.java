package sadovskiy.bet.sofiabet.service;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.stereotype.Service;
import sadovskiy.bet.sofiabet.dto.MatchStatisticsResponse;
import sadovskiy.bet.sofiabet.repository.SnapshotStore;
import sadovskiy.bet.sofiabet.utils.SnapshotFactory;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * ┌──────────────────────────────────────────────────────────────────────────┐
 * │                            POLL: ОБЩИЙ ПОТОК                             │
 * └──────────────────────────────────────────────────────────────────────────┘
 *
 *   SofaScore (live + statistics: ALL)
 *          │
 *          ▼
 *   poll(): fetchLiveSafe()
 *      ├─ фильтр только "inprogress"
 *      └→ по каждому событию (eventId):
 *          │
 *          ├─ fetchAllStatsByKey(eventId)         // xG, SOT, CK, владение и т.д.
 *          ├─ лог ключевых метрик                 // для контроля в консоли
 *          ├─ SnapshotFactory.from(...)           // собираем MatchSnapshot:
 *          │     • время снятия
 *          │     • (грубая) минута матча
 *          │     • счет
 *          │     • xG, shotsOnGoal, cornerKicks, ballPossession (home/away)
 *          │
 *          └─ snapshotStore.append(eventId, snap, window=40, ttl=2h)
 *                Redis (LIST): "sofiabet:match:{eventId}:snaps"
 *                LPUSH(snap) + LTRIM(0, window-1)  → держим только последние N точек
 *                EXPIRE 2 ч                        → хвост сам очистится после матча
 *
 * ┌──────────────────────────────────────────────────────────────────────────┐
 * │                         ЗАЧЕМ ЭТО ОКНО В REDIS                           │
 * └──────────────────────────────────────────────────────────────────────────┘
 *   • Анализ динамики за последние 10–20 минут (в зависимости от частоты опроса).
 *   • Вычисление фич: ΔSOT, ΔCK, рост владения, xG за окно, “тишина” и т.п.
 *   • Основа для правил (сигналов): LatePressure, UnderQuiet, CornersPressure и др.
 *
 * ┌──────────────────────────────────────────────────────────────────────────┐
 * │                         ЧТО МОЖНО ПОДКРУТИТЬ                             │
 * └──────────────────────────────────────────────────────────────────────────┘
 *   • Частоту опроса (через @Scheduled и конфиг).
 *   • Размер окна (window=40) и TTL.
 *   • Набор ключевых метрик (добавить totalShots, accuratePasses и пр.).
 *
 * Примечание: исключения ловим на уровне отдельного матча, чтобы сбой по одному
 * событию не срывал весь цикл опроса (анти-фейл всего poll()).
 */


@Service
@RequiredArgsConstructor
@Slf4j
@EnableScheduling
public class LivePoller {

    private final SofaScoreAdapter source;

    private final SnapshotStore snapshotStore;

    /**
     * Метод poll() выполняет один цикл опроса SofaScore.
     *
     * 1. Получает все текущие матчи через source.fetchLiveSafe().
     * 2. Отбирает только те матчи, которые идут прямо сейчас ("inprogress").
     * 3. Для каждого такого матча:
     *    - Запрашивает статистику за весь матч (ALL) через fetchAllStatsByKey().
     *    - Логирует ключевые показатели (xG, удары в створ, угловые).
     *    - Формирует "снимок" состояния матча (MatchSnapshot) — счёт, статистика, минута матча.
     *    - Сохраняет этот снимок в Redis в виде "скользящего окна" последних N замеров
     *      (например, 40 точек — это 10–20 минут данных).
     *    - Устанавливает TTL (время жизни данных) — после окончания матча данные сами удалятся.
     *
     * Зачем это нужно:
     * - В Redis хранится история последних замеров для каждого матча.
     * - Это позволяет анализировать динамику (рост активности, падение, “тишину”).
     * - На основе этой истории потом можно строить сигналы для ставок.
     */


    //    @Scheduled(fixedDelayString = "${source.sofascore.poll-interval-sec}000")
    public void poll() {
        var live = source.fetchLiveSafe();
        if (live == null || live.getEvents() == null) return;

        // берём только матчи "в процессе"
        var events = live.getEvents().stream()
                .filter(e -> e.getStatus() != null && "inprogress".equalsIgnoreCase(e.getStatus().getType()))
                .toList();

        log.info("Polling live events: total={}, inprogress={}", live.getEvents().size(), events.size());

        events.forEach(e -> {
            try {
                var byKey = fetchAllStatsByKey(e.getId());

                // 1) лог как было
                var xg = byKey.get("expectedGoals");
                var sot = byKey.get("shotsOnGoal");
                var corners = byKey.get("cornerKicks");

                Double xgH = xg != null ? xg.getHomeValue() : null;
                Double xgA = xg != null ? xg.getAwayValue() : null;
                Double sotH = sot != null ? sot.getHomeValue() : null;
                Double sotA = sot != null ? sot.getAwayValue() : null;
                Double ckH = corners != null ? corners.getHomeValue() : null;
                Double ckA = corners != null ? corners.getAwayValue() : null;

                log.info("[{}] {} vs {} | {}:{} | xG {}-{} | SOT {}-{} | CK {}-{}",
                        e.getTournament() != null ? e.getTournament().getName() : "-",
                        e.getHomeTeam().getName(),
                        e.getAwayTeam().getName(),
                        e.getHomeScore() != null ? e.getHomeScore().getCurrent() : null,
                        e.getAwayScore() != null ? e.getAwayScore().getCurrent() : null,
                        xgH, xgA, sotH, sotA, ckH, ckA
                );

                // 2) делаем снапшот и сохраняем в Redis-окно
                var snap = SnapshotFactory.from(e, byKey);

                // Окно: держим, например, 40 последних точек (~10–20 мин в зависимости от частоты опроса)
                snapshotStore.append(e.getId(), snap, 40, java.time.Duration.ofHours(2));

                // необязательный контрольный лог
                var size = snapshotStore.loadLast(e.getId(), 1000).size();
                log.debug("Saved snapshot for event {} (window size={})", e.getId(), size);

            } catch (Exception exception) {
                log.warn("Error processing event {}: {}", e.getId(), exception.getMessage(), exception);
            }
        });
    }


    public Map<String, MatchStatisticsResponse.StatisticItem> fetchAllStatsByKey(long eventId) {
        MatchStatisticsResponse r = source.fetchMatchStatsSafe(eventId);
        if (r == null || r.getStatistics() == null) return Map.of();

        var all = r.getStatistics().stream()
                .filter(p -> "ALL".equalsIgnoreCase(p.getPeriod()))
                .findFirst().orElse(null);
        if (all == null || all.getGroups() == null) return Map.of();

        return all.getGroups().stream()
                .filter(g -> g.getStatisticsItems() != null)
                .flatMap(g -> g.getStatisticsItems().stream())
                .filter(it -> it.getKey() != null)
                .collect(Collectors.toMap(
                        MatchStatisticsResponse.StatisticItem::getKey,
                        Function.identity(),
                        (a, b) -> a
                ));
    }

}
