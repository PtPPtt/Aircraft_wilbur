package edu.hitsz.ranking;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class ScoreDaoImplNormal implements ScoreDao {
    private final Path file = Paths.get("scores_normal.txt");

    @Override
    public void insert(ScoreRecord record) {
        try(BufferedReader reader = Files.newBufferedReader(file)) {
            List<ScoreRecord> data = reader.lines().map(this::lineToRecord).collect(Collectors.toList());
            data.add(record);
            List<ScoreRecord> dataSorted = data.stream().sorted(Comparator.comparingInt(ScoreRecord::getScore).reversed())
                    .collect(Collectors.toList());

            List<String> lines = dataSorted.stream().map(dataChunk -> String.format("%s,%d,%s",
                    dataChunk.getPlayerName(),
                    dataChunk.getScore(),
                    dataChunk.getRecordTime())).collect(Collectors.toList());

            Files.write(file, lines, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

        } catch(IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<ScoreRecord> getTopN(int n) {
        if (!Files.exists(file)) return Collections.emptyList();
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            return reader.lines()
                    .map(this::lineToRecord)
                    .limit(n)
                    .collect(Collectors.toList());
        } catch (IOException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    public void deleteByIndex(int index) {
        if(!Files.exists(file)) return;
        try {
            List<String> dataOrigin = Files.readAllLines(file, StandardCharsets.UTF_8);
            if(index < 0 || index >= dataOrigin.size()) {
                throw new IllegalArgumentException("无效索引" + index);
            }
            dataOrigin.remove(index);
            Files.write(file, dataOrigin,StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    private ScoreRecord lineToRecord(String line) {
//        System.out.println(line);
        String[] p = line.split(",");
//        for(String element : p)
//        {
//            System.out.println(element);
//        }
        return new ScoreRecord(p[0], Integer.parseInt(p[1]), LocalDateTime.parse(p[2]));
    }
}