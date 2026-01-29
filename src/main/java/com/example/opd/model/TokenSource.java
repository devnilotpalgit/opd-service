package com.example.opd.model;

public enum TokenSource {
    ONLINE(10),
    WALK_IN(10),
    FOLLOW_UP(30),
    PAID_PRIORITY(50),
    EMERGENCY(100);

    private final int priorityScore;

    TokenSource(int priorityScore) {
        this.priorityScore = priorityScore;
    }

    public int getPriorityScore() {
        return priorityScore;
    }
}
