/*
 * This file is part of TechReborn, licensed under the MIT License (MIT).
 *
 * Copyright (c) 2026 TechReborn
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package techreborn.client.compat.emi;

import java.util.List;
import java.util.Map;

import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Scene;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvent;
import com.lowdragmc.lowdraglib2.utils.data.BlockPosFace;
import com.lowdragmc.lowdraglib2.integration.xei.emi.ModularUIEMIWidget;
import com.lowdragmc.lowdraglib2.utils.data.BlockInfo;
import com.lowdragmc.lowdraglib2.utils.virtuallevel.TrackedDummyWorld;

import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.TooltipComponent;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/** Only the viewport belongs to LDLib; EMI owns the controller and material slots. */
final class MultiblockPreview extends ModularUIEMIWidget {
	record Part(BlockState state, List<Block> candidates) {}

	private static Screen host;
	private static MultiblockPreview active;

	private final PreviewScene scene;

	private MultiblockPreview(ModularUI ui, PreviewScene scene) {
		super(ui);
		this.scene = scene;
	}

	static MultiblockPreview create(Map<BlockPos, Part> blocks, Block controller, int width, int height, int top) {
		var world = new TrackedDummyWorld();
		blocks.forEach((pos, part) -> world.addBlock(pos, new BlockInfo(part.state(), false)));
		var front = controller.getDefaultState();
		if (front.contains(Properties.HORIZONTAL_FACING)) {
			front = front.with(Properties.HORIZONTAL_FACING, Direction.WEST);
		}
		world.addBlock(BlockPos.ORIGIN, new BlockInfo(front, false));
		var positions = world.getFilledBlocks().longStream().mapToObj(BlockPos::fromLong).toList();
		var scene = new PreviewScene(blocks, controller);
		scene.createScene(world).setTickWorld(false).setShowHoverBlockTips(true);
		// LDLib2 2.2.46.a: the uncached path can render the selection overlay
		// at a different scale from the blocks, even on small structures.
		scene.syncCompile().useCacheBuffer();
		scene.setRenderedCore(positions);

		// Fit the bounding sphere to the renderer's 60 degree vertical field of view.
		var center = scene.getCenter();
		float radius = 0;
		for (BlockPos pos : positions) {
			radius = Math.max(radius, center.distance(pos.getX() + 0.5f, pos.getY() + 0.5f, pos.getZ() + 0.5f));
		}
		scene.setZoom((radius + 0.87f) * 2.1f * Math.max(1f, (float) height / width));
		scene.layout(layout -> layout.width(width).height(height));
		var ui = new ModularUI(UI.of(scene));
		ui.setTickWhileRending(true);
		ui.setDrawTooltips(false);
		ui.setAllowDebugMode(false);
		// ModularUI centers its root in the supplied area, including its input bounds.
		ui.init(width + 2, height + 2 * top);
		return new MultiblockPreview(ui, scene);
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		// EMI has no widget disposal hook. Keep at most the visible page's GPU cache.
		var screen = MinecraftClient.getInstance().currentScreen;
		if (screen != null && screen != host) {
			host = screen;
			ScreenEvents.remove(screen).register(closed -> {
				if (closed == host) {
					setActive(null);
					host = null;
				}
			});
		}
		setActive(this);
		super.render(context, mouseX, mouseY, delta);
		var bounds = getBounds();
		int columns = Math.max(1, (bounds.width() - 4) / 18);
		for (int i = 0; i < scene.choices.size(); i++) {
			int x = bounds.x() + 2 + (i % columns) * 18;
			int y = bounds.y() + 2 + (i / columns) * 18;
			if (y + 18 > bounds.bottom()) {
				break;
			}
			context.fill(x, y, x + 18, y + 18, 0xDD192732);
			scene.choices.get(i).render(context, x + 1, y + 1, delta, EmiIngredient.RENDER_ICON);
		}
	}

	@Override
	public List<TooltipComponent> getTooltip(int mouseX, int mouseY) {
		var bounds = getBounds();
		int x = mouseX - bounds.x() - 2;
		int y = mouseY - bounds.y() - 2;
		int columns = Math.max(1, (bounds.width() - 4) / 18);
		if (x >= 0 && y >= 0 && x < columns * 18 && (y / 18 + 1) * 18 <= bounds.height() - 2) {
			int index = y / 18 * columns + x / 18;
			if (index < scene.choices.size()) {
				return scene.choices.get(index).getTooltip();
			}
		}
		return super.getTooltip(mouseX, mouseY);
	}

	// LDLib normally selects on every mouse-up. Select only after two clicks on
	// the same block; the UI's generic double-click event only checks the scene.
	private static final class PreviewScene extends Scene {
		private final Map<BlockPos, Part> blocks;
		private final Block controller;
		private List<EmiStack> choices = List.of();
		private BlockPos previous;
		private long lastClickTime;
		private float downX, downY;

		PreviewScene(Map<BlockPos, Part> blocks, Block controller) {
			this.blocks = blocks;
			this.controller = controller;
		}

		@Override
		protected void onMouseDown(UIEvent event) {
			downX = event.x;
			downY = event.y;
			super.onMouseDown(event);
		}

		@Override
		protected void onMouseUp(UIEvent event) {
			BlockPosFace pressed = lastClickPosFace;
			lastClickPosFace = null;
			super.onMouseUp(event);
			if (event.button != 0 || Math.abs(event.x - downX) > 2 || Math.abs(event.y - downY) > 2) {
				previous = null;
				return;
			}
			if (lastHoverPosFace == null) {
				lastSelectedPosFace = null;
				previous = null;
				choices = List.of();
				return;
			}
			BlockPos pos = lastHoverPosFace.pos();
			if (pressed == null || !pos.equals(pressed.pos())) {
				previous = null;
				return;
			}
			long now = Util.getMeasuringTimeMs();
			if (pos.equals(previous) && now - lastClickTime < 300) {
				lastSelectedPosFace = lastHoverPosFace;
				previous = null;
				var part = blocks.get(pos);
				List<Block> candidates = pos.equals(BlockPos.ORIGIN) ? List.of(controller)
					: part == null ? List.of() : part.candidates();
				choices = candidates.stream().distinct().map(block -> MultiblockInfoEmiRecipe.toEmiStack(block, 1)).toList();
			} else {
				previous = pos;
				lastClickTime = now;
			}
		}
	}

	private static void setActive(MultiblockPreview next) {
		if (active != null && active != next) {
			active.modularUI.onRemoved();
		}
		active = next;
	}
}
