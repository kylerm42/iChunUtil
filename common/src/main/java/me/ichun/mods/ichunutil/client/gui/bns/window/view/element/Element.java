package me.ichun.mods.ichunutil.client.gui.bns.window.view.element;

import me.ichun.mods.ichunutil.client.gui.bns.Fragment;
import me.ichun.mods.ichunutil.client.gui.bns.TextureDefinition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

@SuppressWarnings("unchecked")
public abstract class Element<P extends Fragment<?>> extends Fragment<P>
{
    public final static List<Element<?>> INFERTILE = Collections.emptyList();

    public String tooltip;

    public Element(@NotNull P parent)
    {
        super(parent);
    }

    public <T extends Element<?>> T setTooltip(String s)
    {
        tooltip = s;
        return (T)this;
    }

    @Override
    @Nullable
    public String tooltip(double mouseX, double mouseY)
    {
        return tooltip;
    }

    @Override
    public void init()
    {
        constraint.apply();
    }

    @Override
    public List<? extends Fragment<?>> children()
    {
        return INFERTILE;
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean wasFocused)
    {
        return isMouseOver(event.x(), event.y());
    }

    /**
     * This is here to bypass our mouseClicked and use Fragment's
     */
    public boolean defaultMouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean wasFocused)
    {
        return super.mouseClicked(event, wasFocused);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick){}

    @Override
    public void resize(Minecraft mc, int width, int height)
    {
        constraint.apply();
    }

    @Override
    public ComponentPath nextFocusPath(FocusNavigationEvent event)
    {
        if(parent.getFocused() == this)
        {
            return super.nextFocusPath(event);
        }
        return null; //we're not focused anyway, so, nah
    }

    public void renderMinecraftStyleButton(GuiGraphics graphics, int posX, int posY, int width, int height, ButtonState state) // BUTTONS NEED TO BE LARGER THAN 3x3
    {
        Identifier rl = resourceButton(state);

        TextureDefinition texButton = TEXDEF_BUTTON;
        if(height == 20 && width > 15)
        {
            //gg easy life
            int i = width - 28;
            int x = posX + 14;
            while(i > 0)
            {
                int dist = Math.min(i, 172);
                graphics.blit(rl, x, posY, dist, 20, (float)(14D / texButton.width()), 0f, (float)((14 + dist) / texButton.width()), (float)(20 / texButton.height())); //draw body
                i -= dist;
                x += dist;
            }

            graphics.blit(rl, posX, posY, 14, 20, 0f, 0f, (float)(14D / texButton.width()), (float)(20 / texButton.height())); //draw leftblock
            graphics.blit(rl, posX + width - 14, posY, 14, 20, (float)(186D / texButton.width()), 0f, (float)(200D / texButton.width()), (float)(20 / texButton.height())); //draw rightblock
        }
        else if(height < 20 && width < 200) //default button length
        {
            graphics.blit(rl, posX, posY + height - (height - 3), (width - 3), (height - 3), 0f, (float)((20 - (height - 3))/texButton.height()), (float)((width - 3)/texButton.width()), (float)(20/texButton.height())); //draw bottomLeft
            graphics.blit(rl, posX, posY, (width - 3), (height - 3), 0f, 0f, (float)((width - 3)/texButton.width()), (float)((height - 3)/texButton.height())); //draw topLeft
            graphics.blit(rl, posX + width - (width - 3), posY, (width - 3), (height - 3), (float)((200D - (width - 3))/texButton.width()), 0f, (float)(200D/texButton.width()), (float)((height - 3)/texButton.height())); //draw topRight
            graphics.blit(rl, posX + width - (width - 3), posY + height - (height - 3), (width - 3), (height - 3), (float)((200 - (width - 3))/texButton.width()), (float)((20 - (height - 3))/texButton.height()), (float)(200D/texButton.width()), (float)(20/texButton.height())); //draw bottomRight
        }
        else //big bois
        {
            cropAndStitch(graphics, rl, posX, posY, width, height, texButton);
        }
    }

    public static void cropAndStitch(GuiGraphics graphics, Identifier resourceLocation, int posX, int posY, int width, int height, TextureDefinition def)
    {
        cropAndStitch(graphics, resourceLocation, posX, posY, width, height, def.cornerSize(), def.x1(), def.y1(), def.x2() - def.x1(), def.y2() - def.y1(), def.width(), def.height());
    }

    public static void cropAndStitch(GuiGraphics graphics, Identifier resourceLocation, int posX, int posY, int width, int height, int borderSize, double u, double v, int uLength, int vLength, double texWidth, double texHeight)
    {
        //draw internal fill
        int ii = width - (borderSize * 2);
        int xx = posX + borderSize;
        while(ii > 0)
        {
            int jj = height - (borderSize * 2);
            int yy = posY + borderSize;
            int distx = Math.min(ii, uLength - (borderSize * 2));
            while(jj > 0)
            {
                int disty = Math.min(jj, vLength - (borderSize * 2));
                graphics.blit(resourceLocation, xx, yy, distx, disty, (float)((u + borderSize)/texWidth), (float)((v + borderSize)/texHeight), (float)(((u + borderSize) + distx)/texWidth), (float)(((v + borderSize) + disty)/texHeight)); //draw body
                jj -= disty;
                yy += disty;
            }
            ii -= distx;
            xx += distx;
        }

        //Render top + bottom border
        int i = width - (borderSize * 2);
        int x = posX + borderSize;
        while(i > 0)
        {
            int dist = Math.min(i, uLength - (borderSize * 2));
            graphics.blit(resourceLocation, x, posY, dist, borderSize, (float)((u + borderSize)/texWidth), (float)(v/texHeight), (float)(((u + borderSize) + dist)/texWidth), (float)((v + borderSize)/texHeight)); //draw top bar
            graphics.blit(resourceLocation, x, posY + height - borderSize, dist, borderSize, (float)((u + borderSize)/texWidth), (float)((v + vLength - borderSize)/texHeight), (float)(((u + borderSize) + dist)/texWidth), (float)((v + vLength)/texHeight)); //draw bottom bar
            i -= dist;
            x += dist;
        }

        //Render left + right border
        i = height - (borderSize * 2);
        x = posY + borderSize;
        while(i > 0)
        {
            int dist = Math.min(i, vLength - (borderSize * 2));
            graphics.blit(resourceLocation, posX, x, borderSize, dist, (float)(u/texWidth), (float)((v + borderSize)/texHeight), (float)((u + borderSize)/texWidth), (float)(((v + borderSize) + dist)/texHeight)); //draw left bar
            graphics.blit(resourceLocation, posX + width - borderSize, x, borderSize, dist, (float)((u + uLength - borderSize)/texWidth), (float)((v + borderSize)/texHeight), (float)((u + uLength)/texWidth), (float)(((v + borderSize) + dist)/texHeight)); //draw right bar
            i -= dist;
            x += dist;
        }

        //Render corners
        graphics.blit(resourceLocation, posX, posY + height - borderSize, borderSize, borderSize, (float)(u/texWidth), (float)((v + vLength - borderSize)/texHeight), (float)((u + borderSize)/texWidth), (float)((v + vLength)/texHeight)); //draw bottomLeft
        graphics.blit(resourceLocation, posX, posY, borderSize, borderSize, (float)(u/texWidth), (float)(v/texHeight), (float)((u + borderSize)/texWidth), (float)((v + borderSize)/texHeight)); //draw topLeft
        graphics.blit(resourceLocation, posX + width - borderSize, posY, borderSize, borderSize, (float)((u + uLength - borderSize)/texWidth), (float)(v/texHeight), (float)((u + uLength)/texWidth), (float)((v + borderSize)/texHeight)); //draw topRight
        graphics.blit(resourceLocation, posX + width - borderSize, posY + height - borderSize, borderSize, borderSize, (float)((u + uLength - borderSize)/texWidth), (float)((v + vLength - borderSize)/texHeight), (float)((u + uLength)/texWidth), (float)((v + vLength)/texHeight)); //draw bottomRight
    }

    public enum ButtonState
    {
        IDLE,
        HOVER,
        CLICK
    }

    public static class MousePos
    {
        public int x;
        public int y;

        public MousePos(int x, int y)
        {
            this.x = x;
            this.y = y;
        }
    }
}
