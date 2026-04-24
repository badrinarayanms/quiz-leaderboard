package com.badri.quiz_leaderboard.service;

import com.badri.quiz_leaderboard.model.LeaderboardEntry;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SubmissionService {

    private final String SUBMIT_URL =
            "https://devapigw.vidalhealthtpa.com/srm-quiz-task/quiz/submit";

    public void submit(String regNo, List<LeaderboardEntry> leaderboard) {

        RestTemplate restTemplate = new RestTemplate();

        Map<String, Object> body = new HashMap<>();
        body.put("regNo", regNo);
        body.put("leaderboard", leaderboard); // ✅ send directly

        try {
            String response = restTemplate.postForObject(SUBMIT_URL, body, String.class);
            System.out.println("Submission Response: " + response);
        } catch (Exception e) {
            System.out.println("Submission failed: " + e.getMessage());
        }
    }
}