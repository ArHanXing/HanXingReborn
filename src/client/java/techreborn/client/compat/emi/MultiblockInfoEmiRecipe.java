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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntFunction;

import org.jetbrains.annotations.Nullable;

import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.ListEmiIngredient;
import dev.emi.emi.api.widget.TextWidget;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.emi.emi.config.EmiConfig;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import reborncore.common.util.Torus;
import techreborn.blockentity.machine.multiblock.FusionControlComputerBlockEntity;
import techreborn.blockentity.machine.tier1.GreenhouseControllerBlockEntity;
import techreborn.init.TRContent;
import techreborn.multiblock.MultiblockDefinition;

/**
 * Shows a multiblock structure and its required materials.
 * <p>
 * Every non-air key of the structure definition becomes a recipe input
 * (block × count, multi-choice keys like coil lists are shown as "any of"),
 * and the controller block is the output, so players can look up how many of
 * each block a machine needs before assembling it.
 */
public class MultiblockInfoEmiRecipe implements EmiRecipe {

	/** How many input slots are placed on a single row. */
	private static final int COLUMNS = 8;

	private final Identifier id;
	private final Block controller;
	private final EmiStack machine;
	private final List<EmiIngredient> inputs;
	private final Text materialsLabel;
	private final Map<BlockPos, MultiblockPreview.Part> preview = new LinkedHashMap<>();

	@FunctionalInterface
	private interface BlockConsumer {
		void add(BlockPos pos, BlockState state, List<Block> candidates);
	}

	public MultiblockInfoEmiRecipe(String id, MultiblockDefinition definition, Block controller) {
		this(id, controller, count -> Text.translatable("gui.techreborn.emi.multiblock_total", count), consumer ->
			definition.forEachKey(BlockPos.ORIGIN, Direction.EAST, (pos, key) ->
				consumer.add(pos, key.getHologramState(), key.getCandidateBlocks())));
	}

	static MultiblockInfoEmiRecipe fusion() {
		Block coil = TRContent.Machine.FUSION_COIL.block;
		return new MultiblockInfoEmiRecipe("fusion_control_computer", TRContent.Machine.FUSION_CONTROL_COMPUTER.block,
			count -> Text.translatable("gui.techreborn.emi.multiblock_fusion", count, FusionControlComputerBlockEntity.DEFAULT_SIZE), consumer ->
				Torus.generate(BlockPos.ORIGIN, FusionControlComputerBlockEntity.DEFAULT_SIZE)
					.forEach(pos -> consumer.add(pos, coil.getDefaultState(), List.of(coil))));
	}

	static MultiblockInfoEmiRecipe greenhouse() {
		Block bulb = TRContent.Machine.LAMP_INCANDESCENT.block;
		var lamp = bulb.getDefaultState().with(Properties.FACING, Direction.DOWN);
		var lamps = List.of(bulb, TRContent.Machine.LAMP_LED.block);
		return new MultiblockInfoEmiRecipe("greenhouse_controller", TRContent.Machine.GREENHOUSE_CONTROLLER.block,
			count -> Text.translatable("gui.techreborn.emi.multiblock_greenhouse", count), consumer ->
				GreenhouseControllerBlockEntity.forEachLamp(pos -> consumer.add(pos, lamp, lamps)));
	}

	private MultiblockInfoEmiRecipe(String id, Block controller, IntFunction<Text> label, Consumer<BlockConsumer> structure) {
		this.id = Identifier.of("techreborn", "multiblock_info/" + id);
		this.controller = controller;
		this.machine = EmiStack.of(controller);

		Map<List<Block>, Integer> counts = new LinkedHashMap<>();
		structure.accept((pos, state, candidates) -> {
			// Furnace Pro Max already includes the output controller in its pattern.
			if (pos.equals(BlockPos.ORIGIN)) {
				return;
			}
			if (!state.isAir()) {
				preview.put(pos, new MultiblockPreview.Part(state, candidates));
			}
			if (!candidates.isEmpty()) {
				List<Block> sorted = candidates.stream()
					.sorted(Comparator.comparing(block -> Registries.BLOCK.getId(block).toString()))
					.toList();
				counts.merge(sorted, 1, Integer::sum);
			}
		});
		this.materialsLabel = label.apply(counts.values().stream().mapToInt(Integer::intValue).sum());

		List<EmiIngredient> inputs = new ArrayList<>();
		for (Map.Entry<List<Block>, Integer> entry : counts.entrySet()) {
			List<Block> blocks = entry.getKey();
			int amount = entry.getValue();
			if (blocks.size() == 1) {
				inputs.add(toEmiStack(blocks.get(0), amount));
			} else {
				// A transfer handler can read each candidate stack directly, so keep the
				// required amount on both the ingredient and its alternatives.
				var variants = blocks.stream().map(block -> toEmiStack(block, amount)).toList();
				inputs.add(new ListEmiIngredient(variants, amount));
			}
		}
		this.inputs = inputs;
	}

	/**
	 * Converts a structure block to an EMI stack, showing fluid blocks (e.g.
	 * the Industrial Grinder's water) as fluid instead of an empty item.
	 */
	static EmiStack toEmiStack(Block block, int amount) {
		BlockState state = block.getDefaultState();
		if (!state.getFluidState().isEmpty()) {
			return EmiStack.of(state.getFluidState().getFluid(), amount * FluidConstants.BUCKET);
		}
		return EmiStack.of(new ItemStack(block.asItem(), amount));
	}

	@Override
	public EmiRecipeCategory getCategory() {
		return TREmiPlugin.MULTIBLOCK_INFO_CATEGORY;
	}

	@Override
	public @Nullable Identifier getId() {
		return id;
	}

	@Override
	public List<EmiIngredient> getInputs() {
		return inputs;
	}

	@Override
	public List<EmiStack> getOutputs() {
		return List.of(machine);
	}

	@Override
	public int getDisplayWidth() {
		return 202;
	}

	@Override
	public int getDisplayHeight() {
		// EMI 1.1 RecipeScreen reserves 52 px plus the margin; RecipeTab uses 46 px for chrome.
		int screen = MinecraftClient.getInstance().getWindow().getScaledHeight();
		int available = Math.min(EmiConfig.maximumRecipeScreenHeight, screen - 52 - EmiConfig.verticalMargin) - 46;
		// EMI positions the native fill button from the requested height, not the
		// clipped widget height. Leave room for its optional 23 px bottom strip.
		return Math.max(1, available - 23);
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		int width = widgets.getWidth();
		int rows = Math.max(1, Math.ceilDiv(inputs.size(), COLUMNS));
		int footerHeight = Math.max(30, rows * 18 + 12);
		int footerY = widgets.getHeight() - footerHeight;
		int previewHeight = footerY - 16;
		var renderer = MinecraftClient.getInstance().textRenderer;
		String title = renderer.trimToWidth(machine.getName().getString(), width - 4);
		widgets.addText(Text.literal(title), width / 2, 2, 0xFF304B62, false)
			.horizontalAlign(TextWidget.Alignment.CENTER);

		if (previewHeight > 2) {
			widgets.addDrawable(0, 13, width, previewHeight, (context, mouseX, mouseY, delta) -> {
				context.fill(0, 0, width, previewHeight, 0xFF526675);
				context.fillGradient(1, 1, width - 1, previewHeight - 1, 0xFF263745, 0xFF475C68);
			});
			widgets.add(MultiblockPreview.create(preview, controller, width - 2, previewHeight - 2, 14));
		}

		widgets.addText(materialsLabel, 0, footerY, 0xFF3F3F3F, false);
		for (int i = 0; i < inputs.size(); i++) {
			widgets.addSlot(inputs.get(i), i % COLUMNS * 18, footerY + 12 + i / COLUMNS * 18);
		}
		widgets.addTexture(TRTextures.ARROW_RIGHT_EMPTY, width - 48, footerY + (footerHeight - 10) / 2);
		widgets.addSlot(machine, width - 26, footerY + (footerHeight - 26) / 2).large(true).recipeContext(this);
	}
}
