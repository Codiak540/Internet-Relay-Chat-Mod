package com.code.tama.irc;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = IrcMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class IrcCommands {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterClientCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(Commands.literal("irc")
                // /irc server <host> <port>
                .then(Commands.literal("server")
                        .then(Commands.argument("host", StringArgumentType.string())
                                .then(Commands.argument("port", IntegerArgumentType.integer(1, 65535))
                                        .executes(ctx -> {
                                            String host = StringArgumentType.getString(ctx, "host");
                                            int port = IntegerArgumentType.getInteger(ctx, "port");
                                            IrcManager.connect(host, port);
                                            assert Minecraft.getInstance().player != null;
                                            Minecraft.getInstance().player.sendSystemMessage(
                                                    IrcUtil.msg("Connecting to " + host + ":" + port));
                                            return 1;
                                        }))))
                // /irc nick <nick>
                .then(Commands.literal("nick")
                        .then(Commands.argument("nick", StringArgumentType.string())
                                .executes(ctx -> {
                                    String newNick = StringArgumentType.getString(ctx, "nick");
                                    IrcManager.changeNick(newNick);
                                    assert Minecraft.getInstance().player != null;
                                    Minecraft.getInstance().player.sendSystemMessage(
                                            IrcUtil.msg("Changing nick to " + newNick));
                                    return 1;
                                })))
                // /irc join <#channel>
                .then(Commands.literal("join")
                        .then(Commands.argument("channel", StringArgumentType.string())
                                .executes(ctx -> {
                                    String channel = StringArgumentType.getString(ctx, "channel");
                                    IrcManager.joinChannel(channel);
                                    assert Minecraft.getInstance().player != null;
                                    Minecraft.getInstance().player.sendSystemMessage(
                                            IrcUtil.msg("Joining channel " + channel));
                                    return 1;
                                })))
                // /irc send <message>
                .then(Commands.literal("send")
                        .then(Commands.argument("message", StringArgumentType.greedyString())
                                .executes(ctx -> {
                                    String message = StringArgumentType.getString(ctx, "message");
                                    IrcManager.sendMessage(message);
                                    return 1;
                                })))
                // /irc quit
                .then(Commands.literal("quit")
                        .executes(ctx -> {
                            IrcManager.disconnect();
                            assert Minecraft.getInstance().player != null;
                            Minecraft.getInstance().player.sendSystemMessage(
                                    IrcUtil.msg("Disconnected from IRC"));
                            return 1;
                        }))
        );
    }
}
