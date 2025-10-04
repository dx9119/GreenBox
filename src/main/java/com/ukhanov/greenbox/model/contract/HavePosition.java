package com.ukhanov.greenbox.model.contract;

import com.ukhanov.greenbox.model.position.Position;

public interface HavePosition {
    Position setPosition(Position position);
    Position getPosition();
}
