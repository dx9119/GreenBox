package com.ukhanov.greenbox.pool;

import com.ukhanov.greenbox.pool.command.AttackCommand;
import com.ukhanov.greenbox.pool.command.MoveCommand;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CommandPoolInitBeen {

    @Bean
    public CommandPool<MoveCommand> movementCommandPool() {
        return new CommandPool<>();
    }

    @Bean
    public CommandPool<AttackCommand> attackCommandPool() {
        return new CommandPool<>();
    }
}
