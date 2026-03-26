package me.ichun.mods.ichunutil.client.gui.bns.window.view.element;

import com.mojang.blaze3d.platform.InputConstants;
import me.ichun.mods.ichunutil.client.gui.bns.Fragment;
import me.ichun.mods.ichunutil.client.gui.bns.TextureDefinition;
import me.ichun.mods.ichunutil.client.render.RenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

@SuppressWarnings("unchecked")
public class ElementScrollBar extends Element<Fragment<?>>
{
    public enum Orientation
    {
        VERTICAL,
        HORIZONTAL
    }

    public final Orientation orientation;
    private float scrollBarSize;
    public Consumer<ElementScrollBar> callback;
    public float scrollProg;
    public boolean resizing;

    public MousePos pos;

    public ElementScrollBar(@NotNull Fragment<?> parent, Orientation orientation, float scrollBarSize)
    {
        super(parent);
        this.orientation = orientation;
        this.scrollBarSize = scrollBarSize;
    }

    public ElementScrollBar setCallback(Consumer<ElementScrollBar> callback)
    {
        this.callback = callback;
        return this;
    }

    public void setScrollBarSize(float f)
    {
        f = Math.min(f, 1.01F);

        float oldSize = scrollBarSize;

        scrollBarSize = f;
        float size = (orientation == Orientation.VERTICAL ? height : width) * f;
        if(size < 4) // less than 4 pixels
        {
            scrollBarSize = 4F / getDistance();
        }

        updateSize(oldSize);
    }

    public float getScrollbarSize()
    {
        return scrollBarSize;
    }

    public void setScrollProg(float f)
    {
        float scroll = Mth.clamp(f, 0F, 1F);
        if(scroll != scrollProg)
        {
            scrollProg = scroll;
            if(callback != null)
            {
                callback.accept(this);
            }
        }
    }

    private void updateSize(float oldSize)
    {
        if(scrollBarSize > 1F)
        {
            switch(orientation)
            {
                case VERTICAL:
                {
                    width = 0;
                    break;
                }
                case HORIZONTAL:
                {
                    height = 0;
                    break;
                }
            }
            setScrollProg(0F);
        }
        else
        {
            setScrollProg(scrollProg / oldSize * scrollBarSize); //oldScrollProg / oldSize = newScrollProg / newSize
        }

        if(!resizing && (oldSize <= 1F && scrollBarSize > 1F || scrollBarSize <= 1F && oldSize > 1F))
        {
            resizing = true;
            constraint.apply();

            parent.resize(getWorkspace().getMinecraft(), parent.getParentWidth(), parent.getParentHeight());
            resizing = false;
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick)
    {
        if(width <= 0 || height <= 0)
        {
            return;
        }
        int scrollBar = Math.max(8, (int)(getDistance() * scrollBarSize)); // the size of the scroll bar over the entire
        int space = getDistance() - scrollBar; //how much space we have.
        int preSpace = (int)(space * scrollProg);

        if(renderMinecraftStyle() > 0)
        {
            TextureDefinition texdefScroller = TEXDEF_SCROLLER;

            if(orientation == Orientation.VERTICAL)
            {
                //draw scroll bar slot
                int i = height - 6;
                int x = getTop() + 3;
                while(i > 0)
                {
                    int dist = Math.min(i, 106);
                    graphics.blit(resourceTabItems(), getLeft(), x, 14, dist, 174f / 256f, 20f / 256f, 188f / 256f, 126f / 256f); //draw body
                    i -= dist;
                    x += dist;
                }

                graphics.blit(resourceTabItems(), getLeft(), getTop()       , 14, 3, 174f / 256f, 17f / 256f, 188f / 256f, 20f / 256f); //draw top
                graphics.blit(resourceTabItems(), getLeft(), getBottom() - 3, 14, 3, 174f / 256f, 126f / 256f, 188f / 256f, 129f / 256f); //draw bottom

                //draw scroll bar
                i = scrollBar - 7 - 2;
                x = getTop() + preSpace + 4 + 1;
                while(i > 0)
                {
                    int dist = Math.min(i, 8);
                    graphics.blit(resourceScroller(), getLeft() + 1, x, 12, dist, (float)(texdefScroller.x1() / texdefScroller.width()), (float)(4D / texdefScroller.height()), (float)(texdefScroller.x2() / texdefScroller.width()), (float)((4 + dist) / texdefScroller.height())); //draw body
                    i -= dist;
                    x += dist;
                }

                graphics.blit(resourceScroller(), getLeft() + 1, getTop() + preSpace + 1, 12, 4, (float)(texdefScroller.x1() / texdefScroller.width()), 0f, (float)(texdefScroller.x2() / texdefScroller.width()), (float)(4D / texdefScroller.height())); //draw top of scroll
                graphics.blit(resourceScroller(), getLeft() + 1, getTop() + preSpace + scrollBar - 3 - 1, 12, 3, (float)(texdefScroller.x1() / texdefScroller.width()), (float)(12D / texdefScroller.height()), (float)(texdefScroller.x2() / texdefScroller.width()), (float)(15D / texdefScroller.height())); //draw bottom of scroll
            }
            else
            {
                //draw scroll bar slot
                int i = width - 6;
                int x = getLeft() + 3;
                while(i > 0)
                {
                    int dist = Math.min(i, 106);
                    graphics.blit(resourceTabItems(), x, getTop(), dist, 14, 174f / 256f, 20f / 256f, 188f / 256f, 126f / 256f); //draw body
                    i -= dist;
                    x += dist;
                }

                graphics.blit(resourceTabItems(), getLeft(), getTop(), 3, 14, 174f / 256f, 17f / 256f, 188f / 256f, 20f / 256f); //draw top
                graphics.blit(resourceTabItems(), getRight() - 3, getTop(), 3, 14, 174f / 256f, 126f / 256f, 188f / 256f, 129f / 256f); //draw bottom

                //draw scroll bar
                i = scrollBar - 7 - 2;
                x = getLeft() + preSpace + 4 + 1;
                while(i > 0)
                {
                    int dist = Math.min(i, 8);
                    graphics.blit(resourceScroller(), x, getTop() + 1, dist, 12, (float)(texdefScroller.x1() / texdefScroller.width()), (float)(4D / texdefScroller.height()), (float)(texdefScroller.x2() / texdefScroller.width()), (float)((4 + dist) / texdefScroller.height())); //draw body
                    i -= dist;
                    x += dist;
                }

                graphics.blit(resourceScroller(), getLeft() + preSpace + 1, getTop() + 1, 4, 12, (float)(texdefScroller.x1() / texdefScroller.width()), 0f, (float)(texdefScroller.x2() / texdefScroller.width()), (float)(4D / texdefScroller.height())); //draw top of scroll
                graphics.blit(resourceScroller(), getLeft() + preSpace + scrollBar - 3 - 1, getTop() + 1, 3, 12, (float)(texdefScroller.x1() / texdefScroller.width()), (float)(12D / texdefScroller.height()), (float)(texdefScroller.x2() / texdefScroller.width()), (float)(15D / texdefScroller.height())); //draw bottom of scroll
            }
        }
        else
        {
            //draw bg
            fill(graphics, getTheme().elementScrollBarBackground, 0);
            if(orientation == Orientation.VERTICAL)
            {
                //draw track
                RenderHelper.drawColour(graphics, getTheme().elementScrollBarBorder, 255, getLeft() + 6, getTop() + 4, 2, height - 8, 0);

                //draw bar
                RenderHelper.drawColour(graphics, getTheme().elementScrollBarBorder, 255, getLeft(), getTop() + preSpace, 14, scrollBar, 0);
                RenderHelper.drawColour(graphics, getTheme().elementScrollBar, 255, getLeft() + 1, getTop() + preSpace + 1, 12, scrollBar - 2, 0);
            }
            else
            {
                //draw track
                RenderHelper.drawColour(graphics, getTheme().elementScrollBarBorder, 255, getLeft() + 4, getTop() + 6, width - 8, 2, 0);

                //draw bar
                RenderHelper.drawColour(graphics, getTheme().elementScrollBarBorder, 255, getLeft() + preSpace, getTop(), scrollBar, 14, 0);
                RenderHelper.drawColour(graphics, getTheme().elementScrollBar, 255, getLeft() + preSpace + 1, getTop() + 1, scrollBar - 2, 12, 0);
            }
        }
    }

    public int getDistance()
    {
        return orientation == Orientation.VERTICAL ? height : width;
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean wasFocused)
    {
        if(isMouseOver(event.x(), event.y()))
        {
            pos = new MousePos((int)event.x(), (int)event.y());
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent event, double distX, double distY)
    {
        if(pos != null)
        {
            int moved;
            if(orientation == Orientation.VERTICAL)
            {
                moved = (int)event.y() - pos.y;
            }
            else
            {
                moved = (int)event.x() - pos.x;
            }

            if(moved != 0)
            {
                setScrollProg(scrollProg + (moved / (getDistance() * (1.0F - scrollBarSize))));
            }

            pos.x = (int)event.x();
            pos.y = (int)event.y();
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY)
    {
        if(isMouseOver(mouseX, mouseY) && scrollBarSize < 1F)
        {
            boolean shiftDown = InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), InputConstants.KEY_LSHIFT) || InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), InputConstants.KEY_RSHIFT);
            boolean ctrlDown = InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), InputConstants.KEY_LCONTROL) || InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), InputConstants.KEY_RCONTROL);
            if(shiftDown)
            {
                setScrollProg((float)scrollY * -100F);
            }
            else if(ctrlDown)
            {
                setScrollProg(scrollProg + (float)(scrollY * -(1 / 100D)));
            }
            else
            {
                secondHandScroll(scrollY);
            }
            return true;
        }
        return false;
    }

    public void secondHandScroll(double dist)
    {
        setScrollProg(scrollProg + (float)(dist * -(1 / 10D)));
    }

    @Override
    public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent event)
    {
        pos = null;
        super.mouseReleased(event); // unsets dragging;
        parent.setFocused(null); //we're a one time click, stop focusing on us
        return getFocused() != null && getFocused().mouseReleased(event);
    }

    @Override
    public ComponentPath nextFocusPath(FocusNavigationEvent event) //we can't change focus on this
    {
        return null;
    }

    @Override
    public int getMinWidth()
    {
        return orientation == Orientation.VERTICAL && scrollBarSize < 1F ? 14 : 0;
    }

    @Override
    public int getMinHeight()
    {
        return orientation == Orientation.HORIZONTAL && scrollBarSize < 1F ? 14 : 0;
    }

    @Override
    public int getMaxWidth()
    {
        return orientation == Orientation.VERTICAL && scrollBarSize < 1F ? 14 : orientation == Orientation.HORIZONTAL ? 10000 : 0;
    }

    @Override
    public int getMaxHeight()
    {
        return orientation == Orientation.HORIZONTAL && scrollBarSize < 1F ? 14 : orientation == Orientation.VERTICAL ? 10000 : 0;
    }

}

