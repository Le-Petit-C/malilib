package fi.dy.masa.malilib.mixin.gui;

import fi.dy.masa.malilib.render.IGuiGraphicsExtractor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import fi.dy.masa.malilib.event.RenderEventHandler;
import fi.dy.masa.malilib.render.GuiContext;

@Mixin(value = GuiGraphicsExtractor.class)
public abstract class MixinGuiGraphicsExtractor implements GuiContext
{
    @Inject(method = "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V", at = @At(value = "TAIL"))
    private void malilib_onRenderTooltip(Font font, ItemStack itemStack, int xo, int yo, CallbackInfo ci)
    {
        ((RenderEventHandler) RenderEventHandler.getInstance()).onRenderTooltipLast(GuiContext.fromGuiGraphics((GuiGraphicsExtractor) (Object) this), itemStack, xo, yo);
    }

    public @Override GuiGraphicsExtractor malilib$getGuiGraphics() {
        return (GuiGraphicsExtractor)(Object)this;
    }

    /**
     * Let Compiler help us check if any method not exist yet
     */
    @SuppressWarnings("unused")
    static class GuiGraphicsExtractorValidator extends GuiGraphicsExtractor implements IGuiGraphicsExtractor {
        public GuiGraphicsExtractorValidator(Minecraft minecraft, GuiRenderState guiRenderState, int mouseX, int mouseY) {
            super(minecraft, guiRenderState, mouseX, mouseY);
        }
    }
}
