package com.ukhanov.greenbox.model.weapon.dto;

import com.ukhanov.greenbox.model.position.Position;

import java.util.Objects;


public class WeaponGL {
    private final Long id;
    private final String name;
    private final Double damage;
    private final Long shootSpeed;
    private final Integer price;
    private final Double hpCost;
    private final Position position;
    private final Boolean visible;
    private final Double distance;

    public WeaponGL(Long id, String name, Double damage, Long shootSpeed, Integer price, Double hpCost, Position position, Boolean visible, Double distance) {
        this.id = id;
        this.name = name;
        this.damage = damage;
        this.shootSpeed = shootSpeed;
        this.price = price;
        this.hpCost = hpCost;
        this.position = position;
        this.visible = visible;
        this.distance = distance;
    }

    public Long getId() {
        return id;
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

    public Position getPosition() {
        return position;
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
        WeaponGL entity = (WeaponGL) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.name, entity.name) &&
                Objects.equals(this.damage, entity.damage) &&
                Objects.equals(this.shootSpeed, entity.shootSpeed) &&
                Objects.equals(this.price, entity.price) &&
                Objects.equals(this.hpCost, entity.hpCost) &&
                Objects.equals(this.position, entity.position) &&
                Objects.equals(this.visible, entity.visible) &&
                Objects.equals(this.distance, entity.distance);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, damage, shootSpeed, price, hpCost, position, visible, distance);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "name = " + name + ", " +
                "damage = " + damage + ", " +
                "shootSpeed = " + shootSpeed + ", " +
                "price = " + price + ", " +
                "hpCost = " + hpCost + ", " +
                "position = " + position + ", " +
                "visible = " + visible + ", " +
                "distance = " + distance + ")";
    }
}