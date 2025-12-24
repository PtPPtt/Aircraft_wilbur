package edu.hitsz.ranking;

import java.util.List;

public interface ScoreDao {
    void insert(ScoreRecord record);
    List<ScoreRecord> getTopN(int n);
    void deleteByIndex(int index);
}
