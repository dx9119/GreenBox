package com.ukhanov.greenbox.pool.command;

import java.time.Instant;

public class AttackCommand {
    private Instant time;
    private Integer priority;
    private String targetNick;

    public AttackCommand(Instant time, Integer priority, String targetNick) {
        this.time = time;
        this.priority = priority;
        this.targetNick = targetNick;
    }

    @Override
    public String toString() {
        return "AttackCommand{" +
                "time=" + time +
                ", priority=" + priority +
                ", targetNick='" + targetNick + '\'' +
                '}';
    }

    public Instant getTime() {
        return time;
    }

    public void setTime(Instant time) {
        this.time = time;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public String getTargetNick() {
        return targetNick;
    }

    public void setTargetNick(String targetNick) {
        this.targetNick = targetNick;
    }
}
