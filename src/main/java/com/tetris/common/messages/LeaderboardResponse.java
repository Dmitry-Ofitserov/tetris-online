package com.tetris.common.messages;

import java.util.List;

public class LeaderboardResponse {
    private String type = "leaderboard_response";
    private List<LeaderboardEntry> entries;

    public LeaderboardResponse() {}
    public LeaderboardResponse(List<LeaderboardEntry> entries) {
        this.entries = entries;
    }

    public String getType() { return type; }
    public List<LeaderboardEntry> getEntries() { return entries; }

    public static class LeaderboardEntry {
        private String username;
        private int score;
        private String date;

        public LeaderboardEntry() {}
        public LeaderboardEntry(String username, int score, String date) {
            this.username = username;
            this.score = score;
            this.date = date;
        }

        public String getUsername() { return username; }
        public int getScore() { return score; }
        public String getDate() { return date; }
    }
}