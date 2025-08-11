package sadovskiy.bet.sofiabet.algoritm.prop;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "sofiabet")
public class RulesProperties {

    private Analysis analysis = new Analysis();
    private Rules rules = new Rules();

    @Data public static class Analysis {
        private int lookbackShortMin = 5;
        private int lookbackLongMin = 10;
        private int freshSeconds = 90;
    }

    @Data public static class Rules {
        private Spike spike = new Spike();
        private Sustained sustained = new Sustained();
        private Late late = new Late();
        private Flurry flurry = new Flurry();
        private Policy policy = new Policy();
        private Cooldown cooldown = new Cooldown();

        @Data public static class Spike {
            private double minRateSotPerMin = 1.2;
            private int    minSotAbsolute = 3;
            private int    confirmCornersMin = 2;
            private double confirmXgMin = 0.35;
        }
        @Data public static class Sustained {
            private double minRateSotPerMin = 0.8;
            private int    minSotAbsolute = 5;
            private int    confirmCornersMin = 2;
            private double confirmXgMin = 0.35;
        }
        @Data public static class Late {
            private int  minMinute = 80;
            private boolean allowDrawOnly = true;
        }
        @Data public static class Flurry {
            private int maxMinute = 80;
            private int minGoalsInShort = 2;
        }
        @Data public static class Policy {
            private String late = "ONCE_PER_HALF";
            private String spike = "MULTIPLE";
            private String sustained = "MULTIPLE";
            private String flurry = "MULTIPLE";
        }
        @Data public static class Cooldown {
            private int lateMin = 8;
            private int spikeMin = 5;
            private int sustainedMin = 7;
            private int flurryMin = 10;
        }
    }
}
