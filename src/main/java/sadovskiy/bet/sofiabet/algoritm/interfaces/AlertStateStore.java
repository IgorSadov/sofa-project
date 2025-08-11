package sadovskiy.bet.sofiabet.algoritm.interfaces;

import sadovskiy.bet.sofiabet.algoritm.enums.FirePolicy;

public interface AlertStateStore {
    boolean canFire(String ruleId, long eventId, int minute, String halfKey, FirePolicy policy, int cooldownMin);
    void markFired(String ruleId, long eventId, int minute, String halfKey);
}
