package sadovskiy.bet.sofiabet.algoritm.alert;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class Alert {
    String ruleId;      // e.g. "LATE_PRESSURE"
    long eventId;
    int minute;
    String title;
    String message;
}
