package sadovskiy.bet.sofiabet.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class MatchSnapshot {
    long eventId;
    long capturedAtEpochSec;   // когда мы сняли срез
    Integer minute;            // текущая минута (грубо)
    Integer homeScore;
    Integer awayScore;

    // базовые метрики из period=ALL
    Double xgHome;     // expectedGoals
    Double xgAway;
    Double sotHome;    // shotsOnGoal
    Double sotAway;
    Double ckHome;     // cornerKicks
    Double ckAway;
    Double possHome;   // ballPossession, %
    Double possAway;
}