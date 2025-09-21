package com.code.tama.irc;

import net.minecraft.network.chat.Component;

public class IrcUtil {
    public static Component msg(String text) {
        return Component.literal("§e[IRC] §f" + text);
    }
}
