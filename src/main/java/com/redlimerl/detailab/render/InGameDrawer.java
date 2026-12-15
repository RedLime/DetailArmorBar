package com.redlimerl.detailab.render;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

import java.awt.*;

@SuppressWarnings({"SuspiciousNameCombination", "SameParameterValue"})
public class InGameDrawer {

    public static void drawTexture(Identifier identifier, GuiGraphicsExtractor context, int x, int y, int u, int v, Color color, boolean mirror) {
        drawTexture(identifier, context, x, y, u, v, 128, 128, color, mirror);
    }

    public static void drawTexture(Identifier identifier, GuiGraphicsExtractor context, int x, int y, int u, int v, int width, int height, Color color, boolean mirror) {
        drawTexture(identifier, context, x, y, (float) u, (float) v, 9, 9, width, height, color, mirror);
    }

    public static void drawTexture(Identifier identifier, GuiGraphicsExtractor context, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight, Color color, boolean mirror) {
        // The alpha is divided by 100 and clamped, as the old shader color was.
        int argb = ARGB.colorFromFloat(Math.min(1f, color.getAlpha() / 100f), color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f);
        drawTexture(identifier, context, x, y, width, height, u, v, width, height, textureWidth, textureHeight, mirror, argb);
    }

    public static void drawTexture(Identifier identifier, GuiGraphicsExtractor context, int x, int y, int width, int height, float u, float v, int regionWidth, int regionHeight, int textureWidth, int textureHeight, boolean mirror) {
        drawTexture(identifier, context, x, y, width, height, u, v, regionWidth, regionHeight, textureWidth, textureHeight, mirror, -1);
    }

    private static void drawTexture(Identifier identifier, GuiGraphicsExtractor context, int x, int y, int width, int height, float u, float v, int regionWidth, int regionHeight, int textureWidth, int textureHeight, boolean mirror, int color) {
        if (mirror) {
            // A negative region width flips the texture horizontally.
            context.blit(GuiPipeline.TEXTURED, identifier, x, y, u + regionWidth, v, width, height, -regionWidth, regionHeight, textureWidth, textureHeight, color);
        } else {
            context.blit(GuiPipeline.TEXTURED, identifier, x, y, u, v, width, height, regionWidth, regionHeight, textureWidth, textureHeight, color);
        }
    }
}
