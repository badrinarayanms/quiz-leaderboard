package com.badri.quiz_leaderboard;

import com.badri.quiz_leaderboard.model.Event;
import com.badri.quiz_leaderboard.model.LeaderboardEntry;
import com.badri.quiz_leaderboard.service.ApiService;
import com.badri.quiz_leaderboard.service.LeaderboardService;
import com.badri.quiz_leaderboard.service.SubmissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.List;

@SpringBootApplication
public class QuizLeaderboardApplication implements CommandLineRunner {

	@Autowired
	private ApiService apiService;

	@Autowired
	private LeaderboardService leaderboardService;

	@Autowired
	private SubmissionService submissionService;

	public static void main(String[] args) {
		SpringApplication app = new SpringApplication(QuizLeaderboardApplication.class);
		app.setWebApplicationType(WebApplicationType.NONE); // ✅ THIS
		app.run(args);
	}

	@Override
	public void run(String... args) throws Exception {

		String regNo = "RA2311003020270"; // CHANGE THIS

		List<Event> events = apiService.fetchAllEvents(regNo);

		List<LeaderboardEntry> leaderboard = leaderboardService.generateLeaderboard(events);

		leaderboard.forEach(System.out::println);

		submissionService.submit(regNo, leaderboard);
	}
}