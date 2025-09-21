/* (C) TAMA Studios 2025 */
package com.code.tama.irc;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.slf4j.Logger;

import java.util.Arrays;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

@Mod(IrcMod.MODID)
public class IrcMod {
    public static final String IRC_TAG = "IRC_TAG-";
    public static final String ALR_FORMATTED = IRC_TAG + "AFORM_0x1";
    public static final String MODID = "ircmod";
    public static final Logger LOGGER = LogUtils.getLogger();
    private static int MaxLength;
    private static int CachedMSGLength;
    // Thread-safe queue for IRC lines/messages
    private static Queue<String> IRC_MESSAGES = new ConcurrentLinkedQueue<>();

    public IrcMod() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    /**
     * Called by IrcManager when it receives an IRC line.
     */
    public static void enqueueLine(String line) {
        IRC_MESSAGES.add(line);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !IRC_MESSAGES.isEmpty()) {

//            for(String line : IRC_MESSAGES) {
//                Minecraft.getInstance().execute(() -> {
//                    if (Minecraft.getInstance().player != null) {
//                        Minecraft.getInstance().player.displayClientMessage(
//                                Component.literal(parseIrcLine(line)), false);
//                        IRC_MESSAGES.remove(line);
//                    }
//                });
//            }
        }
    }

    @SubscribeEvent
    public void onPlayerJoin(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof Player) {
            enqueueLine("##::::'##::'######::::'####:'########:::'######::");
            enqueueLine("###::'###:'##... ##:::: ##:: ##.... ##:'##... ##:");
            enqueueLine("####'####: ##:::..::::: ##:: ##:::: ##: ##:::..::");
            enqueueLine("## ### ##: ##:::::::::: ##:: ########:: ##:::::::");
            enqueueLine("##. #: ##: ##:::::::::: ##:: ##.. ##::: ##:::::::");
            enqueueLine("##:.:: ##: ##::: ##:::: ##:: ##::. ##:: ##::: ##:");
            enqueueLine("##:::: ##:. ######::::'####: ##:::. ##:. ######::");
            enqueueLine("..:::::..:::......::::::::::::....::..:::::..:::......:::");
            enqueueLine("IRC Mod by TAMA Studios - use \"/irc\" for commands");
        }
    }

    private void UpdateLength() {
        if (CachedMSGLength != IRC_MESSAGES.toArray().length) {
            Queue<String> copy = new ConcurrentLinkedQueue<>();
            CachedMSGLength = IRC_MESSAGES.toArray().length;
            MaxLength = 0;
            for (String line : Arrays.stream(IRC_MESSAGES.toArray()).toList().toArray(new String[0])) {
                int len = Minecraft.getInstance().font.width(Component.literal(parseIrcLine(line)));
                if (len > MaxLength) MaxLength = len;

                if (parseIrcLine(line).contains("\n")) {
                    String[] split = parseIrcLine(line).split("\n");
                    copy.addAll(Arrays.asList(split));
                } else {
                    copy.add(line);
                }
            }

            IRC_MESSAGES = copy;
            if (MaxLength > 200) MaxLength = 200;
        }
    }

    @SubscribeEvent
    public void RenderGameOverlayEvent(RenderGuiEvent event) {
        UpdateLength();
        PoseStack stack = event.getGuiGraphics().pose();
        MultiBufferSource.BufferSource bufferSource = event.getGuiGraphics().bufferSource();
        stack.pushPose();
        stack.translate(MaxLength, 100, 0);
        stack.scale(MaxLength * 2, 200, 200);
        RenderSystem.setShaderColor(0, 0, 0, 0);
        RenderHelper.drawFrame(stack, 1, 1);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        stack.popPose();
        stack.pushPose();
        stack.translate(5, Minecraft.getInstance().getWindow().getGuiScaledHeight() - 35, 0);
        stack.scale(0.5f, 0.5f, 0.5f);
        stack.translate(0, -(IRC_MESSAGES.toArray().length + 1) * 10, 0);
        for (int i = 0; i < Arrays.stream(IRC_MESSAGES.toArray()).toList().toArray().length; i++) {
            String line = parseIrcLine(Arrays.stream(IRC_MESSAGES.toArray()).toList().get(i).toString());
            stack.pushPose();
            stack.translate(0, i * 10, 0);
            Minecraft.getInstance()
                    .font
                    .drawInBatch(
                            line,
                            0,
                            0,
                            0x000000,
                            false,
                            stack.last().pose(),
                            bufferSource,
                            Font.DisplayMode.NORMAL,
                            0,
                            0xF000F0);
            stack.popPose();
        }
        stack.popPose();
    }

    /**
     * Parse an IRC line into a Minecraft-friendly string.
     */
    @NonNull
    private String parseIrcLine(String line) {
        if (line == null || line.isEmpty()) return "";
        line = line.replace("[IRC RAW]", "");
        if (line.length() > MaxLength) line = line.substring(0, MaxLength) + "\n" + line.substring(MaxLength);
        try {
            if (line.contains(IrcMod.IRC_TAG)) {
                if (line.contains(IrcMod.ALR_FORMATTED)) return line.replace(IrcMod.ALR_FORMATTED, "");
            }

            if (line.startsWith("PING ")) {
                // Simple ping-pong handling
                return "";//"§e[IRC] Server ping";
            }

            String[] parts = line.split(" ", 4);
            if (parts.length >= 4 && parts[1].equals("PRIVMSG")) {
                String nick = parts[0].substring(1, parts[0].indexOf("!"));
                String target = parts[2];
                String msg = parts[3].substring(1);

                return "§a<" + nick + "@" + target + "> §f" + msg;
            }

            // Fallback: show raw IRC line
            return "§7[IRC RAW] " + line;

        } catch (Exception e) {
            LOGGER.error("Failed to parse IRC line: {}", line, e);
            return "";
        }
    }
}
