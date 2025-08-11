package sadovskiy.bet.sofiabet.algoritm.imp;// analysis/MetricsProviderImpl.java

import lombok.RequiredArgsConstructor;
import sadovskiy.bet.sofiabet.algoritm.interfaces.MetricsProvider;
import sadovskiy.bet.sofiabet.dto.MatchSnapshot;

import java.time.Duration;
import java.util.List;

@RequiredArgsConstructor
public class MetricsProviderImpl implements MetricsProvider {

    private final long eventId;
    private final List<MatchSnapshot> snaps; // упорядочены: [новый, ..., старый]

    @Override public long eventId() { return eventId; }

    @Override public int currentMinute() {
        return snaps.isEmpty() ? 0 : snaps.get(0).getMinute() == null ? 0 : snaps.get(0).getMinute();
    }

    @Override public boolean isFresh(int freshSeconds) {
        if (snaps.isEmpty()) return false;
        long nowTs = snaps.get(0).getCapturedAtEpochSec();
        long age = System.currentTimeMillis()/1000 - nowTs;
        return age <= freshSeconds;
    }

    private MatchSnapshot oldestWithin(Duration lookback) {
        if (snaps.isEmpty()) return null;
        long now = snaps.get(0).getCapturedAtEpochSec();
        long from = now - lookback.getSeconds();
        MatchSnapshot candidate = null;
        for (var s : snaps) {
            if (s.getCapturedAtEpochSec() >= from) {
                candidate = s; // идём к более старому в окне
            } else break;
        }
        return candidate; // самый старый в пределах окна
    }

    private double nz(Double d){ return d==null?0:d; }
    private int nzInt(Integer i){ return i==null?0:i; }

    @Override public int incSotSince(Duration lookback) {
        if (snaps.isEmpty()) return 0;
        var latest = snaps.get(0);
        var oldest = oldestWithin(lookback);
        if (oldest == null) return 0;
        int latestSum = (int)Math.round(nz(latest.getSotHome()) + nz(latest.getSotAway()));
        int oldestSum = (int)Math.round(nz(oldest.getSotHome()) + nz(oldest.getSotAway()));
        return Math.max(0, latestSum - oldestSum);
    }

    @Override public int incCornersSince(Duration lookback) {
        if (snaps.isEmpty()) return 0;
        var latest = snaps.get(0);
        var oldest = oldestWithin(lookback);
        if (oldest == null) return 0;
        int latestSum = (int)Math.round(nz(latest.getCkHome()) + nz(latest.getCkAway()));
        int oldestSum = (int)Math.round(nz(oldest.getCkHome()) + nz(oldest.getCkAway()));
        return Math.max(0, latestSum - oldestSum);
    }

    @Override public double incXgSince(Duration lookback) {
        if (snaps.isEmpty()) return 0;
        var latest = snaps.get(0);
        var oldest = oldestWithin(lookback);
        if (oldest == null) return 0;
        double latestSum = nz(latest.getXgHome()) + nz(latest.getXgAway());
        double oldestSum = nz(oldest.getXgHome()) + nz(oldest.getXgAway());
        return Math.max(0, latestSum - oldestSum);
    }

    @Override public double rateSotSince(Duration lookback) {
        if (snaps.isEmpty()) return 0;
        var latest = snaps.get(0);
        var oldest = oldestWithin(lookback);
        if (oldest == null) return 0;
        double minutes = (latest.getCapturedAtEpochSec() - oldest.getCapturedAtEpochSec()) / 60.0;
        if (minutes <= 0.01) return 0;
        return incSotSince(lookback) / minutes;
    }

    @Override public int goalsIn(Duration lookback) {
        if (snaps.size() < 2) return 0;
        long now = snaps.get(0).getCapturedAtEpochSec();
        long from = now - lookback.getSeconds();
        int goals = 0;
        for (int i = 0; i+1 < snaps.size(); i++) {
            var a = snaps.get(i);
            var b = snaps.get(i+1);
            if (a.getCapturedAtEpochSec() < from) break;
            int diff = (nzInt(a.getHomeScore()) - nzInt(b.getHomeScore()))
                    + (nzInt(a.getAwayScore()) - nzInt(b.getAwayScore()));
            goals += Math.abs(diff);
        }
        return goals;
    }

    @Override public boolean hasAnyIn(Duration lookback) {
        return oldestWithin(lookback) != null;
    }
}
