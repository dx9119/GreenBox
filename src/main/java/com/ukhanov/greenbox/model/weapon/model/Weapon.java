package com.ukhanov.greenbox.model.weapon.model;

import com.ukhanov.greenbox.model.position.Position;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
public class Weapon {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;
    private String name;
    private Double damage;
    private Long shootSpeed;
    private Integer price;
    private Double hpCost;
    private Position position;
    private Boolean visible = false;
    private Double distance = 10.0;

    @Override
    public String toString() {
        return "Weapon{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", damage=" + damage +
                ", shootSpeed=" + shootSpeed +
                ", price=" + price +
                ", hpCost=" + hpCost +
                ", position=" + position +
                ", visible=" + visible +
                ", distance=" + distance +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Weapon weapon = (Weapon) o;
        return Objects.equals(id, weapon.id) && Objects.equals(name, weapon.name) && Objects.equals(damage, weapon.damage) && Objects.equals(shootSpeed, weapon.shootSpeed) && Objects.equals(price, weapon.price) && Objects.equals(hpCost, weapon.hpCost) && Objects.equals(position, weapon.position) && Objects.equals(visible, weapon.visible) && Objects.equals(distance, weapon.distance);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, damage, shootSpeed, price, hpCost, position, visible, distance);
    }

    public Double getDistance() {
        return distance;
    }

    public void setDistance(Double distance) {
        this.distance = distance;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getDamage() {
        return damage;
    }

    public void setDamage(Double damage) {
        this.damage = damage;
    }

    public Long getShootSpeed() {
        return shootSpeed;
    }

    public void setShootSpeed(Long shootSpeed) {
        this.shootSpeed = shootSpeed;
    }

    public Integer getPrice() {
        return price;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

    public Double getHpCost() {
        return hpCost;
    }

    public void setHpCost(Double hpCost) {
        this.hpCost = hpCost;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public Boolean getVisible() {
        return visible;
    }

    public void setVisible(Boolean visible) {
        this.visible = visible;
    }
}
