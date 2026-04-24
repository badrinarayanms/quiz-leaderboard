package com.badri.quiz_leaderboard.service;


import com.badri.quiz_leaderboard.model.ApiResponse;
import com.badri.quiz_leaderboard.model.Event;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service
public class ApiService {

    private final String BASE_URL = "https://devapigw.vidalhealthtpa.com/srm-quiz-task/quiz/messages?regNo=";

    public List<Event> fetchAllEvents(String regNo) throws InterruptedException {
        RestTemplate restTemplate = new RestTemplate();
        List<Event> allEvents = new ArrayList<>();

        for (int i = 0; i < 10; i++) {

            String url = BASE_URL + regNo + "&poll=" + i;

            ApiResponse response = null;
            int retries = 3;

            while (retries > 0) {
                try {
                    response = restTemplate.getForObject(url, ApiResponse.class);
                    if (response != null) break;
                } catch (Exception e) {
                    retries--;
                    System.out.println("Retrying poll " + i + "...");
                    Thread.sleep(3000);
                }
            }

            if (response != null && response.getEvents() != null) {
                allEvents.addAll(response.getEvents());
            }

            Thread.sleep(5000);
        }

        return allEvents;
    }
}