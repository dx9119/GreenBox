package com.ukhanov.greenbox.manager.combat.dto;

public class AttackRevoke {
    private String from;
    private String to;
    private RevokeStatus revokeStatus;

    public AttackRevoke(String from, String to, RevokeStatus revokeStatus) {
        this.from = from;
        this.to = to;
        this.revokeStatus = revokeStatus;
    }

    @Override
    public String toString() {
        return "AttackRevoke{" +
                "from='" + from + '\'' +
                ", to='" + to + '\'' +
                ", revokeStatus=" + revokeStatus +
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

    public RevokeStatus getRevokeStatus() {
        return revokeStatus;
    }

    public void setRevokeStatus(RevokeStatus revokeStatus) {
        this.revokeStatus = revokeStatus;
    }
}
