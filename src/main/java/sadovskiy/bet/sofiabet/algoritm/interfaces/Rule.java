package sadovskiy.bet.sofiabet.algoritm.interfaces;

import sadovskiy.bet.sofiabet.algoritm.alert.Alert;
import sadovskiy.bet.sofiabet.algoritm.enums.FirePolicy;

import java.util.Optional;

public interface Rule {
    String id();

    FirePolicy policy();

    int cooldownMinutes();

    Optional<Alert> evaluate(MetricsProvider mp);
}