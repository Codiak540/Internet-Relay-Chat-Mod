package com.code.tama.irc;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.GameRenderer;

public class RenderHelper {
    public static void drawFrame(PoseStack poseStack, float width, float height) {
        RenderSystem.setShader(GameRenderer::getPositionShader);
        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        poseStack.translate(-width / 2, -height / 2, 0);
        var matrix = poseStack.last().pose();

        builder.vertex(matrix, 0, 0, 0).endVertex();
        builder.vertex(matrix, 0, height, 0).endVertex();
        builder.vertex(matrix, width, height, 0).endVertex();
        builder.vertex(matrix, width, 0, 0).endVertex();

        Tesselator.getInstance().end();
    }
}
