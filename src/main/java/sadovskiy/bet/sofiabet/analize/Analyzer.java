package sadovskiy.bet.sofiabet.analize;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sadovskiy.bet.sofiabet.algoritm.imp.MetricsProviderImpl;
import sadovskiy.bet.sofiabet.algoritm.imp.RuleEngine;
import sadovskiy.bet.sofiabet.algoritm.interfaces.MetricsProvider;
import sadovskiy.bet.sofiabet.dto.MatchSnapshot;
import sadovskiy.bet.sofiabet.repository.SnapshotStore;

import java.util.List;

@Service
@RequiredArgsConstructor
public class Analyzer {
    private final SnapshotStore snapshotStore;
    private final RuleEngine engine;

    public void analyze(long eventId) {
        List<MatchSnapshot> window = snapshotStore.loadLast(eventId, 200); // запас
        if (window == null || window.isEmpty()) return;
        MetricsProvider mp = new MetricsProviderImpl(eventId, window);
        engine.run(mp);
    }

}
