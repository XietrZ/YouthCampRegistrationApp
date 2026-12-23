package com.youthcamp.registration.model;

public record SportsStatistics(
        int maleCount,
        int femaleCount,
        int basketballYes,
        int basketballNo,
        int volleyballYes,
        int volleyballNo,
        int chessYes,
        int chessNo,
        int chessMaleYes,
        int chessFemaleYes
) {
    public int basketballAnswered() {
        return basketballYes + basketballNo;
    }

    public int volleyballAnswered() {
        return volleyballYes + volleyballNo;
    }

    public int chessAnswered() {
        return chessYes + chessNo;
    }
}
