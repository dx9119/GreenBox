package com.ukhanov.greenbox.manager.event;


public class PlayerPvpResult {
    private String winner;
    private String losser;
    private String message;

    public PlayerPvpResult(String from, String to, String message) {
        this.winner = from;
        this.losser = to;
        this.message = message;
    }

    @Override
    public String toString() {
        return "PlayerWin{" +
                "winner='" + winner + '\'' +
                ", losser='" + losser + '\'' +
                ", message=" + message +
                '}';
    }

    public String getWinner() {
        return winner;
    }

    public void setWinner(String winner) {
        this.winner = winner;
    }

    public String getLosser() {
        return losser;
    }

    public void setLosser(String losser) {
        this.losser = losser;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
