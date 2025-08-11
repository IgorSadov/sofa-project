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
public class SpikePressureRule implements Rule {

    private final RulesProperties props;

    @Override public String id() { return "SPIKE_PRESSURE"; }
    @Override public FirePolicy policy() {
        return FirePolicy.valueOf(props.getRules().getPolicy().getSpike());
    }
    @Override public int cooldownMinutes() { return props.getRules().getCooldown().getSpikeMin(); }

    @Override
    public Optional<Alert> evaluate(MetricsProvider mp) {
        var a = props.getAnalysis();
        var r = props.getRules().getSpike();

        if (!mp.isFresh(a.getFreshSeconds())) return Optional.empty();
        var look = Duration.ofMinutes(a.getLookbackShortMin());
        if (!mp.hasAnyIn(look)) return Optional.empty();

        double rate = mp.rateSotSince(look);
        int incSot = mp.incSotSince(look);
        int incCorners = mp.incCornersSince(look);
        double incXg = mp.incXgSince(look);

        boolean spike =
                (rate >= r.getMinRateSotPerMin() || incSot >= r.getMinSotAbsolute()) &&
                        (incCorners >= r.getConfirmCornersMin() || incXg >= r.getConfirmXgMin());

        if (!spike) return Optional.empty();

        return Optional.of(Alert.builder()
                .ruleId(id())
                .eventId(mp.eventId())
                .minute(mp.currentMinute())
                .title("Spike Pressure")
                .message("Всплеск моментов за короткий отрезок. Возможен быстрый гол.")
                .build());
    }
}
