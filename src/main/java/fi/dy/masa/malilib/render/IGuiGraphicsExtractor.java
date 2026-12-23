package fi.dy.masa.malilib.render;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.platform.cursor.CursorType;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.object.banner.BannerFlagModel;
import net.minecraft.client.model.object.book.BookModel;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.profiling.ResultField;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import org.joml.Matrix3x2fStack;
import org.joml.Quaternionfc;
import org.joml.Vector3fc;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Interface to extract all Minecraft GuiGraphicsExtractor public methods
 */
public interface IGuiGraphicsExtractor {
	DeltaTracker deltaTracker();

	int mouseX();

	int mouseY();

	void extractWithoutMouse(final Runnable extraction);

	float partialTicks();

	void requestCursor(final CursorType cursorType);

	void applyCursor(final Window window);

	int guiWidth();

	int guiHeight();

	Matrix3x2fStack pose();

	void nextStratum();

	void blurBeforeThisStratum();

	void enableScissor(final int x0, final int y0, final int x1, final int y1);

	void disableScissor();

	boolean containsPointInScissor(final int x, final int y);

	void horizontalLine(int x0, int x1, final int y, final int col);

	void verticalLine(final int x, int y0, int y1, final int col);

	void fill(final int x0, final int y0, final int x1, final int y1, final int col);

	void fill(final GuiPipeline pipeline, int x0, int y0, int x1, int y1, final int col);

	void fillGradient(final int x0, final int y0, final int x1, final int y1, final int col1, final int col2);

	void fill(final GuiPipeline guiPipeline, final TextureSetup textureSetup, final int x0, final int y0, final int x1, final int y1);

	void outline(final int x, final int y, final int width, final int height, final int color);

	void textHighlight(final int x0, final int y0, final int x1, final int y1, final boolean invertText);

	void text(final Font font, final @org.jspecify.annotations.Nullable String str, final int x, final int y, final int color);

	;

	void text(final Font font, final @org.jspecify.annotations.Nullable String str, final int x, final int y, final int color, final boolean dropShadow);

	void text(final Font font, final FormattedCharSequence str, final int x, final int y, final int color);

	void text(final Font font, final FormattedCharSequence str, final int x, final int y, final int color, final boolean dropShadow);

	void text(final Font font, final Component str, final int x, final int y, final int color);

	void text(final Font font, final Component str, final int x, final int y, final int color, final boolean dropShadow);

	void centeredText(final Font font, final String str, final int x, final int y, final int color);

	void centeredText(final Font font, final Component text, final int x, final int y, final int color);

	void centeredText(final Font font, final FormattedCharSequence text, final int x, final int y, final int color);

	int textWithWordWrap(final Font font, final FormattedText string, final int x, final int y, final int width, final int col);

	int textWithWordWrap(final Font font, final FormattedText string, final int x, int y, final int width, final int col, final boolean dropShadow);

	void textWithBackdrop(final Font font, final Component str, final int textX, final int textY, final int textWidth, final int textColor);

	void blit(final GuiPipeline guiPipeline, final Identifier texture, final int x, final int y, final float u, final float v, final int width, final int height, final int textureWidth, final int textureHeight, final int color);

	void blit(final GuiPipeline guiPipeline, final Identifier texture, final int x, final int y, final float u, final float v, final int width, final int height, final int textureWidth, final int textureHeight);

	void blit(final GuiPipeline guiPipeline, final Identifier texture, final int x, final int y, final float u, final float v, final int width, final int height, final int srcWidth, final int srcHeight, final int textureWidth, final int textureHeight);

	void blit(final GuiPipeline guiPipeline, final Identifier texture, final int x, final int y, final float u, final float v, final int width, final int height, final int srcWidth, final int srcHeight, final int textureWidth, final int textureHeight, final int color);

	void blit(final Identifier location, final int x0, final int y0, final int x1, final int y1, final float u0, final float u1, final float v0, final float v1);

	void blit(final GpuTextureView textureView, final GpuSampler sampler, final int x0, final int y0, final int x1, final int y1, final float u0, final float u1, final float v0, final float v1);

	void blitSprite(final GuiPipeline guiPipeline, final Identifier location, final int x, final int y, final int width, final int height);

	void blitSprite(final GuiPipeline guiPipeline, final Identifier location, final int x, final int y, final int width, final int height, final float alpha);

	void blitSprite(final GuiPipeline guiPipeline, final Identifier location, final int x, final int y, final int width, final int height, final int color);

	void blitSprite(final GuiPipeline guiPipeline, final Identifier location, final int spriteWidth, final int spriteHeight, final int textureX, final int textureY, final int x, final int y, final int width, final int height);

	void blitSprite(final GuiPipeline guiPipeline, final Identifier location, final int spriteWidth, final int spriteHeight, final int textureX, final int textureY, final int x, final int y, final int width, final int height, final int color);

	void blitSprite(final GuiPipeline guiPipeline, final TextureAtlasSprite sprite, final int x, final int y, final int width, final int height);

	void blitSprite(final GuiPipeline guiPipeline, final TextureAtlasSprite sprite, final int x, final int y, final int width, final int height, final int color);

	void item(final ItemStack itemStack, final int x, final int y);

	void item(final ItemStack itemStack, final int x, final int y, final int seed);

	void item(final LivingEntity owner, final ItemStack itemStack, final int x, final int y, final int seed);

	void fakeItem(final ItemStack itemStack, final int x, final int y);

	void fakeItem(final ItemStack itemStack, final int x, final int y, final int seed);

	void itemDecorations(final Font font, final ItemStack itemStack, final int x, final int y);

	void itemDecorations(final Font font, final ItemStack itemStack, final int x, final int y, final @org.jspecify.annotations.Nullable String overrideItemCount);

	void map(final MapRenderState mapRenderState);

	void entity(final EntityRenderState renderState, final float scale, final Vector3fc translation, final Quaternionfc rotation, final @org.jspecify.annotations.Nullable Quaternionfc overrideCameraAngle, final int x0, final int y0, final int x1, final int y1);

	void skin(final Model.Simple playerModel, final Identifier texture, final float scale, final float rotationX, final float rotationY, final float pivotY, final int x0, final int y0, final int x1, final int y1);

	void book(final BookModel bookModel, final Identifier texture, final float scale, final float open, final float flip, final int x0, final int y0, final int x1, final int y1);

	void bannerPattern(final BannerFlagModel flag, final DyeColor baseColor, final BannerPatternLayers resultBannerPatterns, final int x0, final int y0, final int x1, final int y1);

	void profilerChart(final List<ResultField> chartData, final int x0, final int y0, final int x1, final int y1);

	void setTooltipForNextFrame(final Component component, final int x, final int y);

	void setTooltipForNextFrame(final List<FormattedCharSequence> formattedCharSequences, final int x, final int y);

	void setTooltipForNextFrame(final Font font, final ItemStack itemStack, final int xo, final int yo);

	void setTooltipForNextFrame(final Font font, final ItemStack itemStack, final ClientTooltipPositioner positioner, final int xo, final int yo);

	void setTooltipForNextFrame(final Font font, final List<Component> texts, final Optional<TooltipComponent> optionalImage, final int xo, final int yo);

	void setTooltipForNextFrame(final Font font, final List<Component> texts, final Optional<TooltipComponent> optionalImage, final int xo, final int yo, final @org.jspecify.annotations.Nullable Identifier style);

	void setTooltipForNextFrame(final Font font, final List<FormattedCharSequence> tooltip, final Optional<TooltipComponent> component, final ClientTooltipPositioner positioner, final int xo, final int yo, final boolean replaceExisting, final @org.jspecify.annotations.Nullable Identifier style);

	void setTooltipForNextFrame(final Font font, final List<FormattedCharSequence> tooltip, final Optional<TooltipComponent> component, final ClientTooltipPositioner positioner, final int xo, final int yo, final boolean replaceExisting, final @org.jspecify.annotations.Nullable Identifier style, final int linesBeforeExtraSpace);

	void setTooltipForNextFrame(final Font font, final Component text, final int xo, final int yo);

	void setTooltipForNextFrame(final Font font, final Component text, final int xo, final int yo, final @org.jspecify.annotations.Nullable Identifier style);

	void setComponentTooltipForNextFrame(final Font font, final List<Component> lines, final int xo, final int yo);

	void setComponentTooltipForNextFrame(final Font font, final List<Component> lines, final int xo, final int yo, final @org.jspecify.annotations.Nullable Identifier style);

	void setTooltipForNextFrame(final Font font, final List<? extends FormattedCharSequence> lines, final int xo, final int yo);

	void setTooltipForNextFrame(final Font font, final List<? extends FormattedCharSequence> lines, final int xo, final int yo, final @org.jspecify.annotations.Nullable Identifier style);

	void setTooltipForNextFrame(final Font font, final List<FormattedCharSequence> tooltip, final ClientTooltipPositioner positioner, final int xo, final int yo, final boolean replaceExisting);

	void tooltip(final Font font, final List<ClientTooltipComponent> lines, final int xo, final int yo, final ClientTooltipPositioner positioner, final @org.jspecify.annotations.Nullable Identifier style, final int linesBeforeExtraSpace);

	void setPreeditOverlay(final Renderable preeditOverlay);

	void extractDeferredElements();

	TextureAtlasSprite getSprite(final SpriteId sprite);

	ActiveTextCollector textRendererForWidget(final AbstractWidget owner, final GuiGraphicsExtractor.HoveredTextEffects hoveredTextEffects);

	ActiveTextCollector textRenderer();

	ActiveTextCollector textRenderer(final GuiGraphicsExtractor.HoveredTextEffects hoveredTextEffects);

	ActiveTextCollector textRenderer(final GuiGraphicsExtractor.HoveredTextEffects hoveredTextEffects, final @org.jspecify.annotations.Nullable Consumer<Style> additionalHoverStyleConsumer);
}
