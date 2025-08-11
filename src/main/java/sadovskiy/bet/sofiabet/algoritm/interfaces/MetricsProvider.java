package sadovskiy.bet.sofiabet.algoritm.interfaces;
import java.time.Duration;
public interface MetricsProvider {
    long eventId();
    int currentMinute();
    boolean isFresh(int freshSeconds);

    // прибавки (накопительные счётчики) между самым старым снапом в окне и текущим
    int    incSotSince(Duration lookback);
    int    incCornersSince(Duration lookback);
    double incXgSince(Duration lookback);

    // темп (нормировка на минуты)
    double rateSotSince(Duration lookback);

    // серия/сумма голов в коротком окне (если нужно)
    int goalsIn(Duration lookback);

    // вспомогательные
    boolean hasAnyIn(Duration lookback);
}
