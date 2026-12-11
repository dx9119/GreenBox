package com.ukhanov.greenbox.model.position;

import jakarta.validation.constraints.NotNull;

import java.util.Objects;


public class PositionTargetDto {
    private final Integer x;
    private final Integer y;
    @NotNull
    private final Integer z;

    public PositionTargetDto(Integer x, Integer y, Integer z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Integer getX() {
        return x;
    }

    public Integer getY() {
        return y;
    }

    public Integer getZ() {
        return z;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PositionTargetDto entity = (PositionTargetDto) o;
        return Objects.equals(this.x, entity.x) &&
                Objects.equals(this.y, entity.y) &&
                Objects.equals(this.z, entity.z);
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y, z);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "x = " + x + ", " +
                "y = " + y + ", " +
                "z = " + z + ")";
    }
}