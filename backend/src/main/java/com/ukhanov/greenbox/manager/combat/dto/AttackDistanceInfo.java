package com.ukhanov.greenbox.manager.combat.dto;

public class AttackDistanceInfo {
    private String distanceProblem;

    public AttackDistanceInfo(String distanceProblem) {
        this.distanceProblem = distanceProblem;
    }

    public String getDistanceProblem() {
        return distanceProblem;
    }

    public void setDistanceProblem(String distanceProblem) {
        this.distanceProblem = distanceProblem;
    }

    @Override
    public String toString() {
        return "AttackDistanceInfo{" +
                "distanceProblem='" + distanceProblem + '\'' +
                '}';
    }
}
