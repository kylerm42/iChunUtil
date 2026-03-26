package me.ichun.mods.ichunutil.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2fStack;

import java.awt.*;
import java.util.Random;

public class RenderHelper
{
    public static void draw(GuiGraphics graphics, Identifier resourceLocation, double posX, double posY, double width, double height, double zLevel)
    {
        draw(graphics, resourceLocation, posX, posY, width, height, zLevel, 0D, 1D, 0D, 1D);
    }

    public static void draw(GuiGraphics graphics, Identifier resourceLocation, double posX, double posY, double width, double height, double zLevel, double u1, double u2, double v1, double v2)
    {
        graphics.blit(resourceLocation, (int)posX, (int)posY, (int)width, (int)height, (float)u1, (float)v1, (float)u2, (float)v2);
    }

    /**
     * @deprecated Use {@link #draw(GuiGraphics, Identifier, double, double, double, double, double)} instead.
     * Kept for callers that pass a stack for compatibility; graphics.pose() is now a Matrix3x2fStack.
     */
    @Deprecated
    public static void draw(Identifier resourceLocation, Matrix3x2fStack stack, double posX, double posY, double width, double height, double zLevel)
    {
        // Cannot draw without GuiGraphics in 1.21.11 — this overload is a no-op placeholder.
        // Callers must be updated to pass GuiGraphics directly.
    }

    @Deprecated
    public static void draw(Identifier resourceLocation, Matrix3x2fStack stack, double posX, double posY, double width, double height, double zLevel, double u1, double u2, double v1, double v2)
    {
        // Cannot draw without GuiGraphics in 1.21.11 — this overload is a no-op placeholder.
        // Callers must be updated to pass GuiGraphics directly.
    }

    public static void drawColour(GuiGraphics graphics, int colour, int alpha, double posX, double posY, double width, double height, double zLevel)
    {
        int r = (colour >> 16 & 0xff);
        int g = (colour >> 8 & 0xff);
        int b = (colour & 0xff);
        drawColour(graphics, r, g, b, alpha, posX, posY, width, height, zLevel);
    }

    public static void drawColour(GuiGraphics graphics, int[] rgb, int alpha, double posX, double posY, double width, double height, double zLevel)
    {
        drawColour(graphics, rgb[0], rgb[1], rgb[2], alpha, posX, posY, width, height, zLevel);
    }

    public static void drawColour(GuiGraphics graphics, int r, int g, int b, int alpha, double posX, double posY, double width, double height, double zLevel)
    {
        if(width <= 0 || height <= 0)
        {
            return;
        }

        int color = (alpha << 24) | (r << 16) | (g << 8) | b;
        graphics.fill((int)posX, (int)posY, (int)(posX + width), (int)(posY + height), color);
    }

    /** @deprecated setShaderColor is removed in 1.21.11; use ARGB tinting in draw calls directly. */
    @Deprecated
    public static void colour(int color)
    {
        // RenderSystem.setShaderColor removed in 1.21.11 — no-op
    }

    /** @deprecated setShaderColor is removed in 1.21.11; use ARGB tinting in draw calls directly. */
    @Deprecated
    public static void colour(int color, float alpha)
    {
        // RenderSystem.setShaderColor removed in 1.21.11 — no-op
    }

    public static int getRandomColourFromString(String s)
    {
        Random rand = new Random();
        rand.setSeed(Math.abs(s.hashCode() * 1000));
        int clr = Math.round(0xffffff * rand.nextFloat());
        float[] hsb = new float[3];
        Color.RGBtoHSB(clr >> 16 & 0xff, clr >> 8 & 0xff, clr & 0xff, hsb);
        hsb[2] = 0.65F + 0.25F * hsb[2];
        clr = Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]);
        return clr;
    }

    public static void startGlScissor(GuiGraphics graphics, int x, int y, int width, int height)//From top left corner, like how Minecraft guis are. Don't forget to call endGlScissor after rendering
    {
        if(width <= 0 || height <= 0)
        {
            return;
        }
        if(x < 0)
        {
            x = 0;
        }
        if(y < 0)
        {
            y = 0;
        }
        graphics.enableScissor(x, y, x + width, y + height);
    }

    public static void endGlScissor(GuiGraphics graphics)
    {
        graphics.disableScissor();
    }

    public static void renderTestScissor(GuiGraphics graphics)
    {
        //Basic scissor test
        Minecraft mc = Minecraft.getInstance();

        RenderHelper.startGlScissor(graphics, mc.getWindow().getGuiScaledWidth() / 2 - 50, mc.getWindow().getGuiScaledHeight() / 2 - 50, 100, 100);

        RenderHelper.drawColour(graphics, 0xffffff, 255, 0, 0, mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight(), 0);

        RenderHelper.endGlScissor(graphics);
    }
}
