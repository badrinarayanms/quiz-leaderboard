# 🏆 Quiz Leaderboard System

A Spring Boot application built for the **Bajaj Finserv Health × SRM Internship Assignment**. It polls a validator API across 10 rounds, intelligently deduplicates event data, computes per-participant scores, and submits a ranked leaderboard — all in a single automated run.

---

## 📌 Problem Statement

A quiz show system distributes participant scores across 10 API polls. Due to the nature of distributed systems, the **same event data may appear in multiple polls**. The challenge is to:

- Collect all data across 10 polls (with a mandatory 5-second delay between each)
- **Deduplicate** events using a composite key of `roundId + participant`
- **Aggregate** scores accurately per participant
- **Submit** a correct, sorted leaderboard exactly once

---

## 🏗️ Project Structure

```
quiz-leaderboard/
├── src/
│   └── main/
│       └── java/com/badri/quiz_leaderboard/
│           ├── QuizLeaderboardApplication.java   # Entry point (CommandLineRunner)
│           ├── model/
│           │   ├── ApiResponse.java              # Maps GET /quiz/messages response
│           │   ├── Event.java                    # Represents a single quiz event
│           │   └── LeaderboardEntry.java         # Represents a leaderboard row
│           └── service/
│               ├── ApiService.java               # Polls the validator API (10x)
│               ├── LeaderboardService.java       # Deduplication + score aggregation
│               └── SubmissionService.java        # POSTs final leaderboard
├── pom.xml
└── src/main/resources/application.properties
```

---

## ⚙️ Tech Stack

| Technology        | Version  | Purpose                         |
|-------------------|----------|---------------------------------|
| Java              | 17       | Core language                   |
| Spring Boot       | 4.0.6    | Application framework           |
| Spring Web MVC    | -        | `RestTemplate` for HTTP calls   |
| Maven             | Wrapper  | Build & dependency management   |

---

## 🔄 Application Flow

```
Start
  │
  ▼
Poll GET /quiz/messages?regNo=<regNo>&poll=0
  │  (wait 5 seconds)
Poll GET /quiz/messages?regNo=<regNo>&poll=1
  │  (wait 5 seconds)
  ...repeat for poll=2 through poll=9
  │
  ▼
Deduplicate events  →  key: "roundId_participant"
  │
  ▼
Aggregate scores per participant
  │
  ▼
Sort leaderboard by totalScore (descending)
  │
  ▼
POST /quiz/submit  →  { regNo, leaderboard }
  │
  ▼
Print submission response
```

---

## 🧠 Deduplication Logic

In distributed systems, the same event may be delivered more than once. Naively summing all events would inflate scores.

**Strategy:** A `HashSet<String>` tracks seen `roundId_participant` composite keys. Any event whose key already exists is silently skipped.

```java
// LeaderboardService.java
String key = event.getRoundId() + "_" + event.getParticipant();

if (seen.contains(key)) continue;  // duplicate — skip

seen.add(key);
scoreMap.merge(event.getParticipant(), event.getScore(), Integer::sum);
```

**Example:**
```
Poll 0  → { roundId: "R1", participant: "Alice", score: 10 }  ✅ accepted
Poll 3  → { roundId: "R1", participant: "Alice", score: 10 }  ❌ duplicate, ignored
Poll 5  → { roundId: "R2", participant: "Alice", score: 15 }  ✅ accepted (different round)

Final Alice score = 25  ✔️
```

---

## 🚀 Getting Started

### Prerequisites

- **Java 17** or higher
- **Maven 3.8+** (or use the included `mvnw` wrapper)
- Internet access (to reach the validator API)

### Clone the Repository

```bash
git clone https://github.com/your-username/quiz-leaderboard.git
cd quiz-leaderboard
```

### Configure Your Registration Number

Open `QuizLeaderboardApplication.java` and update the `regNo` field:

```java
String regNo = "RA2311003020270"; // Replace with your actual register number
```

### Build the Project

```bash
./mvnw clean package -DskipTests
# Windows:
mvnw.cmd clean package -DskipTests
```

### Run the Application

```bash
./mvnw spring-boot:run
# OR
java -jar target/quiz-leaderboard-0.0.1-SNAPSHOT.jar
```

> ⏱️ **Note:** The full run takes approximately **50 seconds** due to the mandatory 5-second delay between each of the 10 polls.

---

## 📡 API Reference

**Base URL:** `https://devapigw.vidalhealthtpa.com/srm-quiz-task`

### GET `/quiz/messages`

Fetches quiz events for a specific poll index.

| Param   | Type   | Description                  |
|---------|--------|------------------------------|
| `regNo` | String | Your registration number     |
| `poll`  | int    | Poll index, `0` through `9`  |

**Sample Response:**
```json
{
  "regNo": "RA2311003020270",
  "setId": "SET_1",
  "pollIndex": 0,
  "events": [
    { "roundId": "R1", "participant": "Alice", "score": 10 },
    { "roundId": "R1", "participant": "Bob",   "score": 20 }
  ]
}
```

### POST `/quiz/submit`

Submits the final leaderboard.

**Request Body:**
```json
{
  "regNo": "RA2311003020270",
  "leaderboard": [
    { "participant": "Bob",   "totalScore": 120 },
    { "participant": "Alice", "totalScore": 100 }
  ]
}
```

**Success Response:**
```json
{
  "isCorrect": true,
  "isIdempotent": true,
  "submittedTotal": 220,
  "expectedTotal": 220,
  "message": "Correct!"
}
```

---

## 🛡️ Error Handling & Retry Logic

`ApiService` includes a **3-attempt retry** per poll with a 3-second backoff before giving up on that index:

```java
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
```

---

## 📋 Sample Console Output

```
Participant: Bob,   Score: 120
Participant: Alice, Score: 100
Participant: Carol, Score: 85
Submission Response: {"isCorrect":true,"isIdempotent":true,"submittedTotal":305,"expectedTotal":305,"message":"Correct!"}
```

---

## ✅ Assignment Checklist

- [x] 10 polls executed (`poll=0` to `poll=9`)
- [x] 5-second mandatory delay between polls
- [x] Duplicate events handled via composite key (`roundId_participant`)
- [x] Scores correctly aggregated per participant
- [x] Leaderboard sorted by `totalScore` descending
- [x] Leaderboard submitted exactly once
- [x] Retry logic for transient API failures

---

## 👤 Author

**Register Number:** RA2311003020270  
**Institution:** SRM Institute of Science and Technology  
**Assignment:** Bajaj Finserv Health — Java Qualifier | April 2026
