package me.ichun.mods.ichunutil.client.gui.bns.window;

import me.ichun.mods.ichunutil.client.gui.bns.Workspace;
import me.ichun.mods.ichunutil.client.gui.bns.constraint.Constraint;
import me.ichun.mods.ichunutil.client.gui.bns.window.view.View;
import me.ichun.mods.ichunutil.client.render.RenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

import java.util.function.Consumer;

public class WindowGreyout<M extends Workspace<M>> extends Window<M, View<?>>
{
    public Window<M,?> attachedWindow;
    public Consumer<WindowGreyout<M>> closeConsumer; //only triggered when clicked on rather than the parent closing
    public boolean disableClickOut;

    public WindowGreyout(M parent, Window<M,?> attached)
    {
        super(parent);
        this.attachedWindow = attached;
        size(parent.getWidth(), parent.getHeight());
        setConstraint(Constraint.matchParent(this, parent, 0));

        borderSize = () -> 0;
        titleSize = () -> 0;

        disableBringToFront();
        disableDocking();
        disableDockStacking();
        disableUndocking();
        disableDrag();
        disableDragResize();
        disableTitle();
        isNotUnique();
    }

    public WindowGreyout<M> setCloseConsumer(Consumer<WindowGreyout<M>> closeConsumer)
    {
        this.closeConsumer = closeConsumer;
        return this;
    }

    public WindowGreyout<M> disableClickOut()
    {
        this.disableClickOut = true;
        return this;
    }

    @Override
    public void init()
    {
        constraint.apply();
    }

    @Override
    public void resize(Minecraft mc, int width, int height)
    {
        constraint.apply();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick)
    {
        RenderHelper.drawColour(graphics, 0, 0, 0, 150, getLeft(), getTop(), width, height, 0);
        if(!parent.children().contains(attachedWindow))
        {
            parent.removeWindow(this);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean wasFocused)
    {
        if(!disableClickOut && isMouseOver(event.x(), event.y()))
        {
            parent.removeWindow(attachedWindow);
            parent.removeWindow(this);
            if(closeConsumer != null)
            {
                closeConsumer.accept(this);
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean keyPressed(KeyEvent event)
    {
        return false;
    }

    @Override
    public boolean keyReleased(net.minecraft.client.input.KeyEvent event)
    {
        return false;
    }
}
