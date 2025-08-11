package sadovskiy.bet.sofiabet.algoritm.imp;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import sadovskiy.bet.sofiabet.algoritm.enums.FirePolicy;
import sadovskiy.bet.sofiabet.algoritm.interfaces.AlertStateStore;
import sadovskiy.bet.sofiabet.algoritm.interfaces.MetricsProvider;
import sadovskiy.bet.sofiabet.algoritm.interfaces.Rule;


import java.util.List;

@Component
@RequiredArgsConstructor
public class RuleEngine {
    private final List<Rule> rules;
    private final AlertStateStore state;

    public void run(MetricsProvider mp) {
        for (Rule r : rules) {
            var alertOpt = r.evaluate(mp);
            if (alertOpt.isEmpty()) continue;

            var alert = alertOpt.get();
            int minute = mp.currentMinute();
            String halfKey = (minute <= 45 ? "H1" : "H2");
            FirePolicy policy = r.policy();

            if (state.canFire(r.id(), alert.getEventId(), minute, halfKey, policy, r.cooldownMinutes())) {
                // тут можно отправлять в лог/шину/телеграм (пока просто лог)
                System.out.printf("ALERT [%s] %s%n", r.id(), alert.getMessage());
                state.markFired(r.id(), alert.getEventId(), minute, halfKey);
            }
        }
    }
}
