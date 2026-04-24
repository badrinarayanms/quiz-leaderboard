package com.badri.quiz_leaderboard.service;

import com.badri.quiz_leaderboard.model.Event;
import com.badri.quiz_leaderboard.model.LeaderboardEntry;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class LeaderboardService {

    public List<LeaderboardEntry> generateLeaderboard(List<Event> events) {

        Set<String> seen = new HashSet<>();
        Map<String, Integer> scoreMap = new HashMap<>();

        for (Event event : events) {
            String key = event.getRoundId() + "_" + event.getParticipant();

            if (seen.contains(key)) continue;

            seen.add(key);

            scoreMap.put(
                    event.getParticipant(),
                    scoreMap.getOrDefault(event.getParticipant(), 0) + event.getScore()
            );
        }

        List<LeaderboardEntry> leaderboard = new ArrayList<>();

        for (Map.Entry<String, Integer> entry : scoreMap.entrySet()) {
            leaderboard.add(new LeaderboardEntry(entry.getKey(), entry.getValue()));
        }

        leaderboard.sort((a, b) -> b.getTotalScore() - a.getTotalScore());

        return leaderboard;
    }
}