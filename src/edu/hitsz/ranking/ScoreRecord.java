package edu.hitsz.ranking;

import java.time.LocalDateTime;

public class ScoreRecord {
    private int rank;              // 仅用于显示
    private String playerName;
    private int score;
    private LocalDateTime recordTime;

    public ScoreRecord(String playerName, int score, LocalDateTime recordTime) {
        this.playerName = playerName;
        this.score = score;
        this.recordTime = recordTime;
    }

    public int getRank() { return rank; }
    public void setRank(int rank) { this.rank = rank; }
    public String getPlayerName() { return playerName; }
    public int getScore() { return score; }
    public LocalDateTime getRecordTime() { return recordTime; }

    @Override
    public String toString() {
        return String.format("%-4d%-15s%-8d%-20s", rank, playerName, score, recordTime);
    }
}