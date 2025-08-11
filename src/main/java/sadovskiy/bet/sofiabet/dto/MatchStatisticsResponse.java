package sadovskiy.bet.sofiabet.dto;

import lombok.Data;

import java.util.List;

/**
 * Главный объект, соответствующий JSON от SofaScore для статистики матча.
 * Корневой JSON:
 * {
 * "statistics": [ StatisticPeriod, StatisticPeriod, ... ]
 * }
 */
@Data
public class MatchStatisticsResponse {
    private List<StatisticPeriod> statistics;

    /**
     * Один элемент массива statistics — данные по определённому периоду:
     * "ALL" — за весь матч, "1ST" — первый тайм, "2ND" — второй тайм.
     */
    @Data
    public static class StatisticPeriod {
        private String period;                // Например: "ALL", "1ST", "2ND"
        private List<StatisticGroup> groups;  // Группы статистических показателей
    }

    /**
     * Группа статистики по определённой тематике: "Match overview", "Shots", "Passes" и т.п.
     */
    @Data
    public static class StatisticGroup {
        private String groupName;                         // Название группы (например: "Shots")
        private List<StatisticItem> statisticsItems;      // Список конкретных показателей
    }

    /**
     * Конкретный показатель в группе.
     * Может относиться к команде в целом или к отдельным событиям.
     */
    @Data
    public static class StatisticItem {
        private String name;              // Название показателя ("Ball possession", "Expected goals", "Total shots")
        private String home;               // Значение в виде строки для хозяев (например, "59%" или "14")
        private String away;               // Значение в виде строки для гостей
        private Integer compareCode;       // Код сравнения: 1 — лучше у home, 2 — лучше у away, 3 — равенство
        private String statisticsType;     // Тип ("positive", "negative")
        private String valueType;          // "event" или "team"
        private Double homeValue;          // Числовое значение для home (может быть % или количество)
        private Double awayValue;          // Числовое значение для away
        private Integer homeTotal;         // Общее значение для home (например, для 10/23 будет 23)
        private Integer awayTotal;         // Общее значение для away
        private Integer renderType;        // Код для рендера в UI SofaScore
        private String key;                // Машинное имя показателя ("ballPossession", "expectedGoals" и т.д.)
    }
}
