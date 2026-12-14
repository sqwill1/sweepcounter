package com.example.sweepcounter;

import com.example.sweepcounter.command.SweepCommands;
import net.fabricmc.api.ClientModInitializer;

public final class SweepCounterClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SweepCommands.register();
    }
}
