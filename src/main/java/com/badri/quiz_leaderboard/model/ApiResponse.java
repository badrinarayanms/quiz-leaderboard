package com.badri.quiz_leaderboard.model;

import java.util.List;

public class ApiResponse {
    private String regNo;
    private int pollIndex;
    private List<Event> events;

    public ApiResponse(String regNo, int pollIndex, List<Event> events) {
        this.regNo = regNo;
        this.pollIndex = pollIndex;
        this.events = events;
    }
    public ApiResponse() {

    }

    public String getRegNo() {
        return regNo;
    }

    public void setRegNo(String regNo) {
        this.regNo = regNo;
    }

    public int getPollIndex() {
        return pollIndex;
    }

    public void setPollIndex(int pollIndex) {
        this.pollIndex = pollIndex;
    }

    public List<Event> getEvents() {
        return events;
    }

    public void setEvents(List<Event> events) {
        this.events = events;
    }
}