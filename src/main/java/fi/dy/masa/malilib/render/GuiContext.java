package fi.dy.masa.malilib.render;

import java.lang.Math;
import java.util.*;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.mojang.blaze3d.platform.cursor.CursorType;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.renderer.state.gui.*;
import net.minecraft.client.renderer.state.gui.pip.*;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.*;
import org.apache.commons.lang3.tuple.Pair;
import org.joml.*;

import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import fi.dy.masa.malilib.MaLiLib;
import fi.dy.masa.malilib.config.HudAlignment;
import fi.dy.masa.malilib.render.element.MaLiLibBasicRectGuiElement;
import fi.dy.masa.malilib.render.element.MaLiLibGradientRectGuiElement;
import fi.dy.masa.malilib.render.element.MaLiLibTexturedGuiElement;
import fi.dy.masa.malilib.render.element.MaLiLibTexturedRectGuiElement;
import fi.dy.masa.malilib.render.special.MaLiLibBlockStateGuiElement;
import fi.dy.masa.malilib.util.WorldUtils;

/**
 * Wrapper around GuiGraphics to make the AW calls, and @Accessor Mixins easier to manage from one place.
 * It is meant to manage adding GUI Elements and Binding GUI textures;
 * and to reduce the need to be passing around the MC.getInstance() Object as a param.
 * -
 * When you need a GuiGraphics, you can just use this in its place and move on.
 */
@SuppressWarnings({"unused", "resource"})
public interface GuiContext extends IGuiGraphicsExtractor {
	/**
	 * Create from GuiGraphics
	 */
	static GuiContext fromGuiGraphics(GuiGraphicsExtractor gui)
	{
		return (GuiContext)gui;
	}

	/**
	 * Get as GuiGraphics
	 * @return ()
	 */
	GuiGraphicsExtractor malilib$getGuiGraphics();

	default CursorType pendingCursor() { return malilib$getGuiGraphics().pendingCursor; }
	default @Nullable Runnable deferredTooltip() { return malilib$getGuiGraphics().deferredTooltip; }
	default @Nullable Style hoveredTextStyle() { return malilib$getGuiGraphics().hoveredTextStyle; }
	default @Nullable Style clickableTextStyle() { return malilib$getGuiGraphics().clickableTextStyle; }
	default @Nullable Renderable preeditOverlay() { return malilib$getGuiGraphics().preeditOverlay; }

	default Minecraft malilib$mc()
	{
		return Minecraft.getInstance();
	}

	default Font malilib$fontRenderer()
	{
		return Minecraft.getInstance().font;
	}

	/**
	 * Bind a GUI Texture
	 * @param id ()
	 * @return ()
	 */
	default Pair<GpuTextureView, GpuSampler> malilib$bindTexture(@Nullable Identifier id)
	{
		if (id == null) return null;
		TextureHandle tex = this.malilib$mc().getTextureManager().getTexture(id);

		if (tex != null && tex instanceof TextureResources res)
		{
			if (res.textureView() != null)
			{
				return Pair.of(res.textureView(), res.sampler());
			}
		}

		MaLiLib.LOGGER.error("bindTexture: Texture Result is null for texture [{}]", id.toString());
		return null;
	}

	/**
	 * Render Item Tooltips Immediately without a focused screen.
	 * @param stack ()
	 * @return ()
	 */
	default List<Component> malilib$itemTooltips(ItemStack stack)
	{
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || mc.player == null) return List.of();
		Item.TooltipContext ctx = Item.TooltipContext.of(WorldUtils.getBestWorld(mc));
		TooltipDisplay displayComp = stack.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT);
		List<Component> list = new ArrayList<>();

		list.add(stack.getStyledHoverName());
		stack.addDetailsToTooltip(ctx, displayComp, mc.player, mc.options.advancedItemTooltips ? TooltipFlag.ADVANCED : TooltipFlag.NORMAL, list::add);

		return list;
	}

	/**
	 * Send 'up()' to GuiRenderState()
	 */
	default void malilib$elementUp()
	{
		malilib$getGuiGraphics().guiRenderState.up();
	}

	/**
	 * Add a Basic GUI Element
	 * @param element ()
	 */
	default void malilib$addSimpleElement(GuiElementRenderState element)
	{
		malilib$getGuiGraphics().guiRenderState.addGuiElement(element);
	}

	/**
	 * Add a Special GUI Element
	 * @param specialElement ()
	 */
	default void malilib$addSpecialElement(PictureInPictureRenderState specialElement)
	{
		malilib$getGuiGraphics().guiRenderState.addPicturesInPictureState(specialElement);
	}

	/**
	 * Add an Item GUI Element
	 * @param itemElement ()
	 */
	default void malilib$addItemElement(GuiItemRenderState itemElement)
	{
		malilib$getGuiGraphics().guiRenderState.addItem(itemElement);
	}

	/**
	 * Add a Text GUI Element
	 * @param textElement ()
	 */
	default void malilib$addTextElement(GuiTextRenderState textElement)
	{
		malilib$getGuiGraphics().guiRenderState.addText(textElement);
	}

	/**
	 * Add a 'prepared' Text Element
	 * @param element ()
	 */
	default void malilib$addPreparedTextElement(GuiElementRenderState element)
	{
		malilib$getGuiGraphics().guiRenderState.addGlyphToCurrentLayer(element);
	}

	/**
	 * Add a Textured Quad GUI Element
	 * @param element ()
	 */
	default void malilib$addSimpleElementToCurrentLayer(BlitRenderState element)
	{
		malilib$getGuiGraphics().guiRenderState.addBlitToCurrentLayer(element);
	}

	/**
	 * Push the Scissor Stack
	 * @param rect ()
	 */
	default void malilib$pushScissor(@Nonnull ScreenRectangle rect)
	{
		malilib$getGuiGraphics().scissorStack.push(rect);
	}

	/**
	 * Return if (X, Y) is contained in a Scissor Stack
	 * @param x ()
	 * @param y ()
	 * @return ()
	 */
	default boolean malilib$containsScissor(int x, int y)
	{
		return malilib$getGuiGraphics().scissorStack.containsPoint(x, y);
	}

	/**
	 * Peek the last Scissor Stack
	 * @return ()
	 */
	default ScreenRectangle malilib$peekLastScissor()
	{
		return malilib$getGuiGraphics().scissorStack.peek();
	}

	/**
	 * Pop the last Scissor Stack
	 */
	default void malilib$popScissor()
	{
		malilib$getGuiGraphics().scissorStack.pop();
	}

	/**
	 * Get a Texture Setup from the Texture/Sampler Pair
	 *
	 * @param pair ()
	 * @return ()
	 */
	default TextureSetup malilib$setupTexture(Pair<GpuTextureView, GpuSampler> pair)
	{
		return TextureSetup.singleTexture(pair.getLeft(), pair.getRight());
	}

	/**
	 * Get a Texture Setup from a texture id, or
	 * return an empty instance if the texture bind fails.
	 *
	 * @param texture ()
	 * @return ()
	 */
	default TextureSetup malilib$setupTextureOrEmpty(@Nullable Identifier texture)
	{
		Pair<GpuTextureView, GpuSampler> pair = this.malilib$bindTexture(texture);
		if (pair == null) return TextureSetup.noTexture();
		return malilib$setupTexture(pair);
	}

	default void malilib$drawOutlinedBox(int x, int y, int width, int height, int colorBg, int colorBorder)
	{
		// Draw the background
		malilib$drawRect(x, y, width, height, colorBg);

		// Draw the fgBorder
		malilib$drawOutline(x - 1, y - 1, width + 2, height + 2, colorBorder);
	}

	default void malilib$drawOutlinedBox(int x, int y, int width, int height, float scale, int colorBg, int colorBorder)
	{
		// Draw the background
		malilib$drawRect(x, y, width, height, colorBg, scale);

		// Draw the fgBorder
		malilib$drawOutline(x - 1, y - 1, width + 2, height + 2, scale, colorBorder);
	}

	default void malilib$drawOutline(int x, int y, int width, int height, int colorBorder)
	{
		malilib$drawOutline(x, y, width, height, 1, colorBorder);
	}

	default void malilib$drawOutline(int x, int y, int width, int height, float scale, int colorBorder)
	{
		malilib$drawOutline(x, y, width, height, scale, 1, colorBorder);
	}

	@SuppressWarnings("SuspiciousNameCombination")
    default void malilib$drawOutline(int x, int y, int width, int height, int borderWidth, int colorBorder)
	{
		malilib$drawRect(x, y, borderWidth, height, colorBorder); // left edge
		malilib$drawRect(x + width - borderWidth, y, borderWidth, height, colorBorder); // right edge
		malilib$drawRect(x + borderWidth, y, width - 2 * borderWidth, borderWidth, colorBorder); // top edge
		malilib$drawRect(x + borderWidth, y + height - borderWidth, width - 2 * borderWidth, borderWidth, colorBorder); // bottom edge
	}

	@SuppressWarnings("SuspiciousNameCombination")
	default void malilib$drawOutline(int x, int y, int width, int height, float scale, int borderWidth, int colorBorder)
	{
		malilib$drawRect(x, y, borderWidth, height, colorBorder, scale); // left edge
		malilib$drawRect(x + width - borderWidth, y, borderWidth, height, colorBorder, scale); // right edge
		malilib$drawRect(x + borderWidth, y, width - 2 * borderWidth, borderWidth, colorBorder, scale); // top edge
		malilib$drawRect(x + borderWidth, y + height - borderWidth, width - 2 * borderWidth, borderWidth, colorBorder, scale); // bottom edge
	}
	
	default void malilib$drawRect(int x, int y, int width, int height, int color)
	{
		malilib$drawRect(x, y, width, height, color, 1.0f);
	}
	
	default void malilib$drawRect(int x, int y, int width, int height, int color, float scale)
	{
		this.malilib$addSimpleElement(new MaLiLibBasicRectGuiElement(
				GuiPipeline.DEFAULT,
				TextureSetup.noTexture(),
				new Matrix3x2f(this.pose()),
				x, y,
				width, height,
				scale, color,
				this.malilib$peekLastScissor())
		);
	}

	default void malilib$drawTexturedRect(Identifier texture, int x, int y, int u, int v, int width, int height)
	{
		malilib$drawTexturedRect(texture, x, y, u, v, width, height, -1);
	}

	default void malilib$drawTexturedRect(Identifier texture, int x, int y, int u, int v, int width, int height, int argb)
	{
		float pixelWidth = 0.00390625F;
		Pair<GpuTextureView, GpuSampler> pair = this.malilib$bindTexture(texture);

		if (pair == null)
		{
			MaLiLib.LOGGER.error("drawTexturedRect(): GpuTextureView for '{}' is null!", texture.toString());
			return;
		}

		this.malilib$addSimpleElement(new MaLiLibTexturedGuiElement(
				GuiPipeline.TEXTURED,
				this.malilib$setupTexture(pair),
				new Matrix3x2f(this.pose()),
				x, y, x + width, y + height,
				u * pixelWidth, (u + width) * pixelWidth,
				v * pixelWidth, (v + height) * pixelWidth,
				argb,
				this.malilib$peekLastScissor())
		);
	}

	/**
	 * New GuiGraphics-based DrawTexturedBatched
	 */
	default void malilib$drawTexturedRectBatched(@Nonnull Pair<GpuTextureView, GpuSampler> pair, int x, int y, int u, int v, int width, int height)
	{
		malilib$drawTexturedRectBatched(pair, x, y, u, v, width, height, -1);
	}

	/**
	 * New GuiGraphics-based DrawTexturedBatched
	 */
	default void malilib$drawTexturedRectBatched(@Nonnull Pair<GpuTextureView, GpuSampler> pair, int x, int y, int u, int v, int width, int height, int argb)
	{
		this.malilib$addSimpleElement(new MaLiLibTexturedRectGuiElement(
				GuiPipeline.TEXTURED,
				this.malilib$setupTexture(pair),
				new Matrix3x2f(this.pose()),
				x, y, u, v,
				width, height, argb,
				this.malilib$peekLastScissor())
		);
	}

	/**
	 * Draw a 'Hover Text' Bubble object, similar to Vanilla.
	 */
	default void malilib$drawHoverText(int x, int y, List<String> textLines)
	{
		RenderUtils.drawHoverText(this, x, y, textLines);
	}

	/**
	 * Draw a 'Hover Text' Bubble object, similar to Vanilla.
	 */
	default void malilib$drawHoverText(int x, int y, Component text)
	{
		RenderUtils.drawHoverText(this, x, y, text);
	}

	/**
	 * Draw a 'Hover Text' Bubble object, similar to Vanilla.
	 */
	default void malilib$drawHoverTextAtMouse(List<String> textLines)
	{
		RenderUtils.drawHoverText(this, this.mouseX(), this.mouseY(), textLines);
	}

	/**
	 * Draw a 'Hover Text' Bubble object, similar to Vanilla.
	 */
	default void malilib$drawHoverTextAtMouse(Component text)
	{
		RenderUtils.drawHoverText(this, this.mouseX(), this.mouseY(), text);
	}

	/**
	 * Draw a Gradient Rect Element
	 */
	default void malilib$drawGradientRectBatched(float left, float top, float right, float bottom, int startColor, int endColor)
	{
		this.malilib$addSimpleElement(new MaLiLibGradientRectGuiElement(
				GuiPipeline.DEFAULT,
				TextureSetup.noTexture(),
				new Matrix3x2f(this.pose()),
				left, top, right, bottom,
				startColor, endColor,
				this.malilib$peekLastScissor())
		);
	}

	/**
	 * Render a Centered String (GUI)
	 */
	default void malilib$drawCenteredString(int x, int y, int color, String text)
	{
		this.centeredText(malilib$mc().font, text, x, y, color);
	}

	/**
	 * Render a Horizontal Line (GUI)
	 */
	default void malilib$drawHorizontalLine(int x, int y, int width, int color)
	{
		malilib$drawRect(x, y, width, 1, color);
	}

	/**
	 * Render a Vertical Line (GUI)
	 */
	default void malilib$drawVerticalLine(int x, int y, int height, int color)
	{
		malilib$drawRect(x, y, 1, height, color);
	}

	/**
	 * Render a Texture Atlas Sprite (GUI)
	 */
	default void malilib$renderSprite(Identifier atlas, Identifier texture, int x, int y, int width, int height)
	{
		if (texture != null)
		{
			TextureAtlasSprite sprite = malilib$mc().getAtlasManager().getAtlasOrThrow(atlas).getSprite(texture);

            this.blitSprite(GuiPipeline.TEXTURED, sprite, x, y, width, height, -1);
        }
	}

	/**
	 * Render Text (GUI)
	 */
	default void malilib$renderText(int x, int y, int color, String text)
	{
		String[] parts = text.split("\\\\n");
		Font textRenderer = malilib$mc().font;

		for (String line : parts)
		{
			this.text(textRenderer, line, x, y, color, true);
			y += textRenderer.lineHeight + 1;
		}
	}

	/**
	 * Render Text (GUI)
	 */
	default void malilib$renderText(int x, int y, int color, Component text)
	{
		this.text(malilib$mc().font, text, x, y, color, true);
	}

	/**
	 * Render Text (GUI)
	 */
	default void malilib$renderText(int x, int y, int color, List<String> lines)
	{
		if (lines.isEmpty() == false)
		{
			Font textRenderer = malilib$mc().font;

			for (String line : lines)
			{
				this.text(textRenderer, line, x, y, color, false);
				y += textRenderer.lineHeight + 2;
			}
		}
	}

	/**
	 * Render Scaled Text with a background (GUI)
	 */
	default int malilib$renderText(int xOff, int yOff, double scale,
	                               int textColor, int bgColor, HudAlignment alignment,
	                               boolean useBackground, boolean useShadow,
	                               List<String> lines)
	{
		return RenderUtils.renderText(this, xOff, yOff, scale,
				textColor, bgColor, alignment, useBackground,
				useShadow, lines);
	}

	/**
	 * Render Scaled Text with a background (GUI)
	 */
	default int malilib$renderText(
								 int xOff, int yOff, double scale,
								 int textColor, int bgColor, HudAlignment alignment,
								 boolean useBackground, boolean useShadow, boolean useStatusShift,
								 List<String> lines)
	{
		return RenderUtils.renderText(this, xOff, yOff, scale,
				textColor, bgColor, alignment, useBackground,
				useShadow, useStatusShift, lines);
	}

	/**
	 * Render Scaled Text with a background (GUI)
	 */
	default int malilib$renderText(int xOff, int yOff, double scale,
	                               int textColor, int bgColor, HudAlignment alignment,
	                               boolean useBackground, boolean useShadow,
	                               Component text)
	{
		return RenderUtils.renderText(this, xOff, yOff, scale,
				textColor, bgColor, alignment,
				useBackground, useShadow, true,
				text);
	}

	/**
	 * Render Scaled Text with a background (GUI)
	 */
	default int malilib$renderText(int xOff, int yOff, double scale,
	                               int textColor, int bgColor, HudAlignment alignment,
	                               boolean useBackground, boolean useShadow, boolean useStatusShift,
	                               Component text)
	{
		return RenderUtils.renderText(this, xOff, yOff, scale,
				textColor, bgColor, alignment,
				useBackground, useShadow, useStatusShift,
				text);
	}

	default void malilib$renderModel(int x, int y, BlockState state)
	{
		malilib$renderModel(x, y, 16, state, 0.75F, 0.50F);
		// scale: 0.625f ?
	}

	default void malilib$renderModel(int x, int y, BlockState state, float scale)
	{
		malilib$renderModel(x, y, 16, state, scale, 0.0F);
		// scale: 0.625f ?
	}

	default void malilib$renderModel(int x, int y, int size, BlockState state, float scale, float yOffset)
	{
		malilib$renderModel(x, y, size, state, scale, yOffset, 30 * (float) (Math.PI / 180), 225 * (float) (Math.PI / 180), 0);
	}

	default void malilib$renderModel(int x, int y, int size, BlockState state, float scale, float yOffset, float angleX, float angleY, float angleZ)
	{
		if (state.getBlock() == Blocks.AIR)
		{
			return;
		}

		this.malilib$addSpecialElement(
				new MaLiLibBlockStateGuiElement(
						state,
//						new Vector3f((float) (x + 8.0), (float) (y + 8.0), (float) (z + 100.0)),
						new Quaternionf().rotationXYZ(angleX, angleY, angleZ),
						x, y,
						size,
						scale,
						yOffset,
						this.malilib$peekLastScissor()
				)
		);
	}

	/**
	 * ==========================================================================================>>>
	 * WRAPPERS FOR PORTABILITY
	 * ==========================================================================================>>>
	 */

	default int malilib$lineHeight()
	{
		return this.malilib$fontRenderer().lineHeight;
	}

	default int malilib$getStringWidth(final String str)
	{
		return this.malilib$fontRenderer().width(str);
	}

	default int malilib$getStringWidth(final Component text)
	{
		return this.malilib$fontRenderer().width(text);
	}

	default int malilib$getStringWidth(final FormattedCharSequence text)
	{
		return this.malilib$fontRenderer().width(text);
	}

	default void malilib$drawString(@Nullable final String str, final int x, final int y, final int color)
	{
		this.text(this.malilib$fontRenderer(), str, x, y, color, true);
	}

	default void malilib$drawString(@Nullable final String str, final int x, final int y, final int color, final boolean shadow)
	{
		this.text(this.malilib$fontRenderer(), str, x, y, color, shadow);
	}

	default void malilib$drawString(final FormattedCharSequence str, final int x, final int y, final int color)
	{
		this.text(this.malilib$fontRenderer(), str, x, y, color, true);
	}

	default void malilib$drawString(final FormattedCharSequence str, final int x, final int y, final int color, final boolean shadow)
	{
		this.text(this.malilib$fontRenderer(), str, x, y, color, shadow);
	}

	default void malilib$drawString(final Component str, final int x, final int y, final int color)
	{
		this.text(this.malilib$fontRenderer(), str, x, y, color, true);
	}

	default void malilib$drawString(final Component str, final int x, final int y, final int color, final boolean shadow)
	{
		this.text(this.malilib$fontRenderer(), str, x, y, color, shadow);
	}

	default void malilib$drawString(final Font font, @Nullable final String str, final int x, final int y, final int color)
	{
		this.text(font, str, x, y, color, true);
	}

	default void malilib$drawString(final Font font, @Nullable final String str, final int x, final int y, final int color, final boolean shadow)
	{
		this.text(font, str, x, y, color, shadow);
	}

	default void malilib$drawString(final Font font, final FormattedCharSequence str, final int x, final int y, final int color)
	{
		this.text(font, str, x, y, color, true);
	}

	default void malilib$drawString(final Font font, final FormattedCharSequence str, final int x, final int y, final int color, final boolean shadow)
	{
		this.text(font, str, x, y, color, shadow);
	}

	default void malilib$drawString(final Font font, final Component str, final int x, final int y, final int color)
	{
		this.text(font, str, x, y, color, true);
	}

	default void malilib$drawString(final Font font, final Component str, final int x, final int y, final int color, final boolean shadow)
	{
		this.text(font, str, x, y, color, shadow);
	}

	default void malilib$drawStringWithShadow(final String str, final int x, final int y, final int color)
	{
		this.text(this.malilib$fontRenderer(), str, x, y, color, true);
	}

	default void malilib$drawStringWithShadow(final Component text, final int x, final int y, final int color)
	{
		this.text(this.malilib$fontRenderer(), text, x, y, color, true);
	}

	default void malilib$drawStringWithShadow(final FormattedCharSequence text, final int x, final int y, final int color)
	{
		this.text(this.malilib$fontRenderer(), text, x, y, color, true);
	}

	default void malilib$drawStringWithShadow(final Font font, final String str, final int x, final int y, final int color)
	{
		this.text(font, str, x, y, color, true);
	}

	default void malilib$drawStringWithShadow(final Font font, final Component text, final int x, final int y, final int color)
	{
		this.text(font, text, x, y, color, true);
	}

	default void malilib$drawStringWithShadow(final Font font, final FormattedCharSequence text, final int x, final int y, final int color)
	{
		this.text(font, text, x, y, color, true);
	}

	default void malilib$drawCenteredString(final String str, final int x, final int y, final int color)
	{
		this.centeredText(this.malilib$fontRenderer(), str, x, y, color);
	}

	default void malilib$drawCenteredString(final Component text, final int x, final int y, final int color)
	{
		this.centeredText(this.malilib$fontRenderer(), text, x, y, color);
	}

	default void malilib$drawCenteredString(final FormattedCharSequence text, final int x, final int y, final int color)
	{
		this.centeredText(this.malilib$fontRenderer(), text, x, y, color);
	}

	default void malilib$drawCenteredString(final Font font, final String str, final int x, final int y, final int color)
	{
		this.centeredText(font, str, x, y, color);
	}

	default void malilib$drawCenteredString(final Font font, final Component text, final int x, final int y, final int color)
	{
		this.centeredText(font, text, x, y, color);
	}

	default void malilib$drawCenteredString(final Font font, final FormattedCharSequence text, final int x, final int y, final int color)
	{
		this.centeredText(font, text, x, y, color);
	}

	default void malilib$renderItem(final ItemStack stack, final int x, final int y)
	{
		this.item(stack, x, y);
	}

	default void malilib$renderItemDecorations(final ItemStack stack, final int x, final int y)
	{
		this.itemDecorations(this.malilib$fontRenderer(), stack, x, y);
	}

	default void malilib$renderItemDecorations(final Font font, final ItemStack stack, final int x, final int y)
	{
		this.itemDecorations(font, stack, x, y);
	}

	default void malilib$renderTooltip(final Component text, final int xo, final int yo)
	{
		this.setTooltipForNextFrame(this.malilib$fontRenderer(), text, xo, yo, null);
	}

	default void malilib$renderTooltip(final Component text, final int xo, final int yo, @Nullable final Identifier style)
	{
		this.setTooltipForNextFrame(this.malilib$fontRenderer(), text, xo, yo, style);
	}

	default void malilib$renderTooltip(final List<Component> lines, final int xo, final int yo)
	{
		this.setComponentTooltipForNextFrame(this.malilib$fontRenderer(), lines, xo, yo, null);
	}

	default void malilib$renderTooltip(final List<Component> lines, final int xo, final int yo, @Nullable final Identifier style)
	{
		this.setComponentTooltipForNextFrame(this.malilib$fontRenderer(), lines, xo, yo, style);
	}

	default void malilib$renderTooltip(final List<ClientTooltipComponent> lines, final int xo, final int yo, final ClientTooltipPositioner positioner, @Nullable final Identifier style)
	{
		this.tooltip(this.malilib$fontRenderer(), lines, xo, yo, positioner, style, 0);
	}

	default void malilib$renderTooltip(final List<ClientTooltipComponent> lines, final int xo, final int yo, final ClientTooltipPositioner positioner, @Nullable final Identifier style, int extraSpace)
	{
		this.tooltip(this.malilib$fontRenderer(), lines, xo, yo, positioner, style, extraSpace);
	}

	default void malilib$renderTooltip(final Font font, final Component text, final int xo, final int yo)
	{
		this.setTooltipForNextFrame(font, text, xo, yo, null);
	}

	default void malilib$renderTooltip(final Font font, final Component text, final int xo, final int yo, @Nullable final Identifier style)
	{
		this.setTooltipForNextFrame(font, text, xo, yo, style);
	}

	default void malilib$renderTooltip(final Font font, final List<Component> lines, final int xo, final int yo)
	{
		this.setComponentTooltipForNextFrame(font, lines, xo, yo, null);
	}

	default void malilib$renderTooltip(final Font font, final List<Component> lines, final int xo, final int yo, @Nullable final Identifier style)
	{
		this.setComponentTooltipForNextFrame(font, lines, xo, yo, style);
	}

	default void malilib$renderTooltip(final Font font, final List<ClientTooltipComponent> lines, final int xo, final int yo, final ClientTooltipPositioner positioner, @Nullable final Identifier style)
	{
		this.tooltip(font, lines, xo, yo, positioner, style, 0);
	}

	default void malilib$renderTooltip(final Font font, final List<ClientTooltipComponent> lines, final int xo, final int yo, final ClientTooltipPositioner positioner, @Nullable final Identifier style, int extraSpace)
	{
		this.tooltip(font, lines, xo, yo, positioner, style, extraSpace);
	}
}
