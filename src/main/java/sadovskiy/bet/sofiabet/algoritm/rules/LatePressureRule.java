package sadovskiy.bet.sofiabet.algoritm.rules;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import sadovskiy.bet.sofiabet.algoritm.alert.Alert;
import sadovskiy.bet.sofiabet.algoritm.enums.FirePolicy;
import sadovskiy.bet.sofiabet.algoritm.interfaces.MetricsProvider;
import sadovskiy.bet.sofiabet.algoritm.interfaces.Rule;
import sadovskiy.bet.sofiabet.algoritm.prop.RulesProperties;

import java.time.Duration;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class LatePressureRule implements Rule {

    private final RulesProperties props;

    @Override public String id() { return "LATE_PRESSURE"; }
    @Override public FirePolicy policy() {
        return FirePolicy.valueOf(props.getRules().getPolicy().getLate());
    }
    @Override public int cooldownMinutes() { return props.getRules().getCooldown().getLateMin(); }

    @Override
    public Optional<Alert> evaluate(MetricsProvider mp) {
        var a = props.getAnalysis();
        var rS = props.getRules().getSustained();
        var rLate = props.getRules().getLate();

        if (!mp.isFresh(a.getFreshSeconds())) return Optional.empty();
        int minute = mp.currentMinute();
        if (minute < rLate.getMinMinute()) return Optional.empty();

        // (опционально) только при ничьей
        // если у тебя есть доступ к счёту: тут проверка "allowDrawOnly"
        // пропущу; можно прокинуть score в MetricsProvider при желании.

        // считаем устойчивое давление на длинном окне
        var look = Duration.ofMinutes(a.getLookbackLongMin());
        if (!mp.hasAnyIn(look)) return Optional.empty();

        int incSot = mp.incSotSince(look);
        double rate = mp.rateSotSince(look);
        int incCorners = mp.incCornersSince(look);
        double incXg = mp.incXgSince(look);

        boolean sustained =
                (rate >= rS.getMinRateSotPerMin() || incSot >= rS.getMinSotAbsolute()) &&
                        (incCorners >= rS.getConfirmCornersMin() || incXg >= rS.getConfirmXgMin());

        if (!sustained) return Optional.empty();

        return Optional.of(Alert.builder()
                .ruleId(id())
                .eventId(mp.eventId())
                .minute(minute)
                .title("Late Pressure")
                .message("Концовка: устойчивое давление (SOT/мин, угловые/xG). Возможен гол.")
                .build());
    }
}
