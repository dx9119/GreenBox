package com.ukhanov.greenbox.pool.command;

import com.ukhanov.greenbox.model.position.PositionTargetDto;

import java.time.Instant;

public class MoveCommand {
    private Instant time;
    private Integer priority;
    private PositionTargetDto targetPos;

    public MoveCommand(Instant time, Integer priority, PositionTargetDto targetPos) {
        this.time = time;
        this.priority = priority;
        this.targetPos = targetPos;
    }

    @Override
    public String toString() {
        return "MoveCommand{" +
                "time=" + time +
                ", priority=" + priority +
                ", targetPos=" + targetPos +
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

    public PositionTargetDto getTargetPos() {
        return targetPos;
    }

    public void setTargetPos(PositionTargetDto targetPos) {
        this.targetPos = targetPos;
    }
}
