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
public class GoalFlurryRule implements Rule {

    private final RulesProperties props;

    @Override public String id() { return "GOAL_FLURRY"; }
    @Override public FirePolicy policy() {
        return FirePolicy.valueOf(props.getRules().getPolicy().getFlurry());
    }
    @Override public int cooldownMinutes() { return props.getRules().getCooldown().getFlurryMin(); }

    @Override
    public Optional<Alert> evaluate(MetricsProvider mp) {
        var a = props.getAnalysis();
        var f = props.getRules().getFlurry();

        if (!mp.isFresh(a.getFreshSeconds())) return Optional.empty();
        if (mp.currentMinute() >= f.getMaxMinute()) return Optional.empty();

        var look = Duration.ofMinutes(a.getLookbackShortMin());
        if (mp.goalsIn(look) >= f.getMinGoalsInShort()) {
            return Optional.of(Alert.builder()
                    .ruleId(id())
                    .eventId(mp.eventId())
                    .minute(mp.currentMinute())
                    .title("Goal Flurry")
                    .message("Серия голов за короткий отрезок — возможен следующий.")
                    .build());
        }
        return Optional.empty();
    }
}
