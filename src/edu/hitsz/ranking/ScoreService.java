package edu.hitsz.ranking;


import java.time.LocalDateTime;
import java.util.List;

public class ScoreService {
    private final ScoreDao dao;

    public ScoreService(ScoreDao dao) {
        this.dao = dao;
    }

    /** 记录本局分数 */
    public void saveScore(String playerName, int score) {
        dao.insert(new ScoreRecord(playerName, score, LocalDateTime.now()));
    }

    public List<ScoreRecord> getTopN(int n) {
        List<ScoreRecord> listN = dao.getTopN(n);
        return listN;
    }

    public void deleteByIndex(int index) {
        dao.deleteByIndex(index);
    }

}