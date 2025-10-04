package com.ukhanov.greenbox.model.weapon.dto;

import java.util.Objects;

/**
 * DTO for {@link com.example.alef.model.weapon.model.Weapon}
 */
public class WeaponInfo {
    private final String name;
    private final Double damage;
    private final Long shootSpeed;
    private final Integer price;
    private final Double hpCost;
    private final Boolean visible;
    private final Double distance;

    public WeaponInfo(String name, Double damage, Long shootSpeed, Integer price, Double hpCost, Boolean visible, Double distance) {
        this.name = name;
        this.damage = damage;
        this.shootSpeed = shootSpeed;
        this.price = price;
        this.hpCost = hpCost;
        this.visible = visible;
        this.distance = distance;
    }

    public String getName() {
        return name;
    }

    public Double getDamage() {
        return damage;
    }

    public Long getShootSpeed() {
        return shootSpeed;
    }

    public Integer getPrice() {
        return price;
    }

    public Double getHpCost() {
        return hpCost;
    }

    public Boolean getVisible() {
        return visible;
    }

    public Double getDistance() {
        return distance;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WeaponInfo entity = (WeaponInfo) o;
        return Objects.equals(this.name, entity.name) &&
                Objects.equals(this.damage, entity.damage) &&
                Objects.equals(this.shootSpeed, entity.shootSpeed) &&
                Objects.equals(this.price, entity.price) &&
                Objects.equals(this.hpCost, entity.hpCost) &&
                Objects.equals(this.visible, entity.visible) &&
                Objects.equals(this.distance, entity.distance);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, damage, shootSpeed, price, hpCost, visible, distance);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "name = " + name + ", " +
                "damage = " + damage + ", " +
                "shootSpeed = " + shootSpeed + ", " +
                "price = " + price + ", " +
                "hpCost = " + hpCost + ", " +
                "visible = " + visible + ", " +
                "distance = " + distance + ")";
    }
}