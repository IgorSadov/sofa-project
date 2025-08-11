package sadovskiy.bet.sofiabet.dto;

import lombok.Data;

import java.util.List;

@Data
public class LiveEventsResponse {
    private List<Event> events;

    @Data
    public static class Event {
        private long id;
        private Tournament tournament;
        private Season season;
        private Status status;
        private Team homeTeam;
        private Team awayTeam;
        private Score homeScore;
        private Score awayScore;
        private Time time;
        private String slug;

        private Long startTimestamp;   // секунды unix
        private StatusTime statusTime; // объект времени статуса
    }

    @Data
    public static class StatusTime {
        private String prefix;   // бывает ""
        private int initial;     // 0
        private int max;         // 2700
        private long timestamp;  // unix seconds
        private int extra;       // 540 и т.п.
    }

    @Data
    public static class Tournament {
        private String name;
        private String slug;
        private Category category;
    }

    @Data
    public static class Category {
        private String name;
        private String slug;
        private Country country;
    }

    @Data
    public static class Country {
        private String alpha2;
        private String alpha3;
        private String name;
        private String slug;
    }

    @Data
    public static class Season {
        private String name;
        private String year;
    }

    @Data
    public static class Status {
        private int code;
        private String description;
        private String type;
    }

    @Data
    public static class Team {
        private long id;
        private String name;
        private String shortName;
        private Country country;
    }

    @Data
    public static class Score {
        private Integer current;
        private Integer display;
        private Integer period1;
        private Integer normaltime;
    }

    @Data
    public static class Time {
        private int initial;
        private int max;
        private int extra;
        private long currentPeriodStartTimestamp;
    }
}
