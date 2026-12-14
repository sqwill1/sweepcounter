package com.example.sweepcounter.command;

import com.example.sweepcounter.api.BazaarClient;
import com.example.sweepcounter.gui.SweepScreen;
import com.example.sweepcounter.state.SweepState;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.network.chat.Component;

public final class SweepCommands {
    private SweepCommands() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            var open = ClientCommandManager.literal("sweepcloak")
                    .executes(ctx -> openScreen(ctx.getSource().getClient(), 150))
                    .then(ClientCommandManager.argument("needed_count", IntegerArgumentType.integer(0, 150))
                            .executes(ctx -> openScreen(ctx.getSource().getClient(),
                                    IntegerArgumentType.getInteger(ctx, "needed_count"))));

            var alias = ClientCommandManager.literal("sweepcalc")
                    .executes(ctx -> openScreen(ctx.getSource().getClient(), 150))
                    .then(ClientCommandManager.argument("needed_count", IntegerArgumentType.integer(0, 150))
                            .executes(ctx -> openScreen(ctx.getSource().getClient(),
                                    IntegerArgumentType.getInteger(ctx, "needed_count"))));

            dispatcher.register(open);
            dispatcher.register(alias);
        });
    }

    private static int openScreen(net.minecraft.client.Minecraft client, int needed) {
        SweepState.setNeeded(needed);
        client.execute(() -> client.setScreen(new SweepScreen()));
        return 1;
    }
}
