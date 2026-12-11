package com.ukhanov.greenbox.manager.combat.dto;

public class AttackCost {
    private String from;
    private String to;
    private Double cost;

    public AttackCost(String from, String to, Double cost) {
        this.from = from;
        this.to = to;
        this.cost = cost;
    }

    @Override
    public String toString() {
        return "AttackCost{" +
                "from='" + from + '\'' +
                ", to='" + to + '\'' +
                ", cost=" + cost +
                '}';
    }

    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to = to;
    }

    public Double getCost() {
        return cost;
    }

    public void setCost(Double cost) {
        this.cost = cost;
    }
}
