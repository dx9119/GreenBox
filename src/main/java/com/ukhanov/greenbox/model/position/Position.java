package com.ukhanov.greenbox.model.position;

import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class Position {
    Integer x;
    Integer y;
    Integer z;

    public Position() {
    }

    public Position(Integer x, Integer y, Integer z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Integer getX() {
        return x;
    }

    public synchronized void setX(Integer x) {
        this.x = x;
    }

    public Integer getY() {
        return y;
    }

    public synchronized void setY(Integer y) {
        this.y = y;
    }

    public Integer getZ() {
        return z;
    }

    public synchronized void setZ(Integer z) {
        this.z = z;
    }

    public double distanceTo(Position other) {
        if (other == null) {
            throw new IllegalArgumentException("Позиция не может быть null");
        }
        if (this.x == null || this.y == null || this.z == null ||
                other.x == null || other.y == null || other.z == null) {
            return Double.NaN;
        }
        double dx = this.x - other.x;
        double dy = this.y - other.y;
        double dz = this.z - other.z;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Position that)) return false;
        return Objects.equals(x, that.x) &&
                Objects.equals(y, that.y) &&
                Objects.equals(z, that.z);
    }


    @Override
    public int hashCode() {
        return Objects.hash(x, y, z);
    }

    @Override
    public String toString() {
        return "Position{" +
                "x=" + x +
                ", y=" + y +
                ", z=" + z +
                '}';
    }
}
