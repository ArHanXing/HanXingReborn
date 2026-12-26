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

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.recipe.EmiRecipeSorting;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.stack.Comparison;
import dev.emi.emi.api.stack.EmiStack;
import techreborn.init.ModRecipes;
import techreborn.init.TRContent;
import techreborn.items.DynamicCellItem;

import net.minecraft.registry.Registries;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.RecipeType;
import net.minecraft.util.Identifier;
import net.minecraft.fluid.Fluid;
import net.minecraft.item.Items;

import java.util.List;
import java.util.Map;

import techreborn.client.compat.emi.core.EmiTextures;
import techreborn.client.compat.emi.core.LongHolder;
import techreborn.multiblock.MultiblockDefinition;
import techreborn.multiblock.MultiblockDefinitionLoader;

@EmiEntrypoint
public class TREmiPlugin implements EmiPlugin {
	public static final EmiStack CELL = EmiStack.of(TRContent.CELL);
	public static final EmiStack ALLOY_SMELTER_STACK = EmiStack.of(TRContent.Machine.ALLOY_SMELTER);
	public static final EmiStack IRON_ALLOY_FURNACE_STACK = EmiStack.of(TRContent.Machine.IRON_ALLOY_FURNACE);
	public static final EmiStack ASSEMBLY_MACHINE_STACK = EmiStack.of(TRContent.Machine.ASSEMBLY_MACHINE);
	public static final EmiStack BLAST_FURNACE_STACK = EmiStack.of(TRContent.Machine.INDUSTRIAL_BLAST_FURNACE);
	public static final EmiStack INDUSTRIAL_CENTRIFUGE_STACK = EmiStack.of(TRContent.Machine.INDUSTRIAL_CENTRIFUGE);
	public static final EmiStack CHEMICAL_REACTOR_STACK = EmiStack.of(TRContent.Machine.CHEMICAL_REACTOR);
	public static final EmiStack COMPRESSOR_STACK = EmiStack.of(TRContent.Machine.COMPRESSOR);
	public static final EmiStack DISTILLATION_TOWER_STACK = EmiStack.of(TRContent.Machine.DISTILLATION_TOWER);
	public static final EmiStack EXTRACTOR_STACK = EmiStack.of(TRContent.Machine.EXTRACTOR);
	public static final EmiStack GRINDER_STACK = EmiStack.of(TRContent.Machine.GRINDER);
	public static final EmiStack IMPLOSION_COMPRESSOR_STACK = EmiStack.of(TRContent.Machine.IMPLOSION_COMPRESSOR);
	public static final EmiStack INDUSTRIAL_ELECTROLYZER_STACK = EmiStack.of(TRContent.Machine.INDUSTRIAL_ELECTROLYZER);
	public static final EmiStack INDUSTRIAL_GRINDER_STACK = EmiStack.of(TRContent.Machine.INDUSTRIAL_GRINDER);
	public static final EmiStack INDUSTRIAL_SAWMILL_STACK = EmiStack.of(TRContent.Machine.INDUSTRIAL_SAWMILL);
	public static final EmiStack SCRAP_BOX_STACK = EmiStack.of(TRContent.SCRAP_BOX);
	public static final EmiStack SCRAPBOXINATOR_STACK = EmiStack.of(TRContent.Machine.SCRAPBOXINATOR);
	public static final EmiStack VACUUM_FREEZER_STACK = EmiStack.of(TRContent.Machine.VACUUM_FREEZER);
	public static final EmiStack LARGE_HEAT_SINK_STACK = EmiStack.of(TRContent.Machine.LARGE_HEAT_SINK);
	public static final EmiStack FLUID_REPLICATOR_STACK = EmiStack.of(TRContent.Machine.FLUID_REPLICATOR);
	public static final EmiStack FUSION_CONTROL_COMPUTER_STACK = EmiStack.of(TRContent.Machine.FUSION_CONTROL_COMPUTER);
	public static final EmiStack ROLLING_MACHINE_STACK = EmiStack.of(TRContent.Machine.ROLLING_MACHINE);
	public static final EmiStack SOLID_CANNING_MACHINE_STACK = EmiStack.of(TRContent.Machine.SOLID_CANNING_MACHINE);
	public static final EmiStack WIRE_MILL_STACK = EmiStack.of(TRContent.Machine.WIRE_MILL);

	public static final EmiStack THERMAL_GENERATOR_STACK = EmiStack.of(TRContent.Machine.THERMAL_GENERATOR);
	public static final EmiStack GAS_TURBINE_STACK = EmiStack.of(TRContent.Machine.GAS_TURBINE);
	public static final EmiStack DIESEL_GENERATOR_STACK = EmiStack.of(TRContent.Machine.DIESEL_GENERATOR);
	public static final EmiStack SEMI_FLUID_GENERATOR_STACK = EmiStack.of(TRContent.Machine.SEMI_FLUID_GENERATOR);
	public static final EmiStack PLASMA_GENERATOR_STACK = EmiStack.of(TRContent.Machine.PLASMA_GENERATOR);

	public static final EmiStack AUTO_CRAFTING_TABLE_STACK = EmiStack.of(TRContent.Machine.AUTO_CRAFTING_TABLE);
	public static final EmiStack IRON_FURNACE_STACK = EmiStack.of(TRContent.Machine.IRON_FURNACE);
	public static final EmiStack ELECTRIC_FURNACE_STACK = EmiStack.of(TRContent.Machine.ELECTRIC_FURNACE);
	public static final EmiStack LARGE_CHEMICAL_REACTOR_STACK = EmiStack.of(TRContent.Machine.LARGE_CHEMICAL_REACTOR);
	public static final EmiStack ORE_CRUSHER_STACK = EmiStack.of(TRContent.Machine.ORE_CRUSHER);
	public static final EmiStack LARGE_ORE_CRUSHER_STACK = EmiStack.of(TRContent.Machine.LARGE_ORE_CRUSHER);
	public static final EmiStack INDUSTRIAL_ALLOY_SMELTER_STACK = EmiStack.of(TRContent.Machine.INDUSTRIAL_ALLOY_SMELTER);
	public static final EmiStack LARGE_CENTRIFUGE_STACK = EmiStack.of(TRContent.Machine.LARGE_CENTRIFUGE);
	public static final EmiStack LARGE_ELECTROLYZER_STACK = EmiStack.of(TRContent.Machine.LARGE_ELECTROLYZER);
	public static final EmiStack LARGE_EXTRACTOR_STACK = EmiStack.of(TRContent.Machine.LARGE_EXTRACTOR);
	public static final EmiStack LARGE_GREENHOUSE_STACK = EmiStack.of(TRContent.Machine.LARGE_GREENHOUSE);
	public static final EmiStack LARGE_RANCH_STACK = EmiStack.of(TRContent.Machine.LARGE_RANCH);
	public static final EmiStack LARGE_GAS_TURBINE_STACK = EmiStack.of(TRContent.Machine.LARGE_GAS_TURBINE);
	public static final EmiStack LARGE_COMBUSTION_ENGINE_STACK = EmiStack.of(TRContent.Machine.LARGE_COMBUSTION_ENGINE);
	public static final EmiStack UNIVERSAL_CHEMICAL_FUEL_ENGINE_STACK = EmiStack.of(TRContent.Machine.UNIVERSAL_CHEMICAL_FUEL_ENGINE);
	public static final EmiStack SPACE_ELEVATOR_STACK = EmiStack.of(TRContent.Machine.SPACE_ELEVATOR);
	public static final EmiStack SPACE_ELEVATOR_ASSEMBLER_STACK = EmiStack.of(TRContent.Machine.SPACE_ELEVATOR_ASSEMBLER);
	public static final EmiStack SPACE_ELEVATOR_MINER_STACK = EmiStack.of(TRContent.Machine.SPACE_ELEVATOR_MINER);
	public static final EmiStack HUNTER_PROCESS_REACTOR_STACK = EmiStack.of(TRContent.Machine.HUNTER_PROCESS_REACTOR);
	public static final EmiStack KROLL_REDUCTION_VESSEL_STACK = EmiStack.of(TRContent.Machine.KROLL_REDUCTION_VESSEL);
	public static final EmiStack CULTIVATION_VESSEL_STACK = EmiStack.of(TRContent.Machine.CULTIVATION_VESSEL);
	public static final EmiStack IRRADIATED_MUTAGENSIS_CHAMBER_STACK = EmiStack.of(TRContent.Machine.IRRADIATED_MUTAGENSIS_CHAMBER);
	public static final EmiStack SUPERCRITICAL_POLYMERIZATION_CHAMBER_STACK = EmiStack.of(TRContent.Machine.SUPERCRITICAL_POLYMERIZATION_CHAMBER);
	public static final EmiStack LARGE_MIXER_STACK = EmiStack.of(TRContent.Machine.LARGE_MIXER);
	public static final EmiStack LARGE_REFINERY_STACK = EmiStack.of(TRContent.Machine.LARGE_REFINERY);
	public static final EmiStack ISOTOPE_SEPARATOR_STACK = EmiStack.of(TRContent.Machine.ISOTOPE_SEPARATOR);
	public static final EmiStack NAQUADAH_DERESONATOR_STACK = EmiStack.of(TRContent.Machine.NAQUADAH_DERESONATOR);
	public static final EmiStack VOID_DRILL_STACK = EmiStack.of(TRContent.Machine.VOID_DRILL);
	public static final EmiStack GAS_COLLECTOR_STACK = EmiStack.of(TRContent.Machine.GAS_COLLECTOR);
	public static final EmiStack ROCKETDYNE_F1A_ENGINE_STACK = EmiStack.of(TRContent.Machine.ROCKETDYNE_F1A_ENGINE);

	public static final EmiRecipeCategory ALLOY_SMELTER_CATEGORY =
		new EmiRecipeCategory(trId("alloy_smelter"), ALLOY_SMELTER_STACK, EmiTextures.ALLOY_SMELTING,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory ASSEMBLING_MACHINE_CATEGORY =
		new EmiRecipeCategory(trId("assembling_machine"), ASSEMBLY_MACHINE_STACK, EmiTextures.ASSEMBLING,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory BLAST_FURNACE_CATEGORY =
		new EmiRecipeCategory(trId("blast_furnace"), BLAST_FURNACE_STACK, EmiTextures.BLAST_FURNACE,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory CENTRIFUGE_CATEGORY =
		new EmiRecipeCategory(trId("centrifuge"), INDUSTRIAL_CENTRIFUGE_STACK, EmiTextures.CENTRIFUGE,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory CHEMICAL_REACTOR_CATEGORY =
		new EmiRecipeCategory(trId("chemical_reactor"), CHEMICAL_REACTOR_STACK, EmiTextures.CHEMICAL_REACTING,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory COMPRESSOR_CATEGORY =
		new EmiRecipeCategory(trId("compressor"), COMPRESSOR_STACK, EmiTextures.COMPRESSING,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory DISTILLATION_TOWER_CATEGORY =
		new EmiRecipeCategory(trId("distillation_tower"), DISTILLATION_TOWER_STACK, EmiTextures.DISTILLATION_TOWER,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory EXTRACTOR_CATEGORY =
		new EmiRecipeCategory(trId("extractor"), EXTRACTOR_STACK, EmiTextures.EXTRACTING,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory GRINDER_CATEGORY =
		new EmiRecipeCategory(trId("grinder"), GRINDER_STACK, EmiTextures.GRINDING,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory IMPLOSION_COMPRESSOR_CATEGORY =
		new EmiRecipeCategory(trId("implosion_compressor"), IMPLOSION_COMPRESSOR_STACK,
			EmiTextures.IMPLOSION_COMPRESSING, EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory INDUSTRIAL_ELECTROLYZER_CATEGORY =
		new EmiRecipeCategory(trId("industrial_electrolyzer"), INDUSTRIAL_ELECTROLYZER_STACK,
			EmiTextures.ELECTROLYZING, EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory INDUSTRIAL_GRINDER_CATEGORY =
		new EmiRecipeCategory(trId("industrial_grinder"), INDUSTRIAL_GRINDER_STACK, EmiTextures.INDUSTRIAL_GRINDING,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory INDUSTRIAL_SAWMILL_CATEGORY =
		new EmiRecipeCategory(trId("industrial_sawmill"), INDUSTRIAL_SAWMILL_STACK, EmiTextures.SAWMILLING,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory SCRAPBOX_CATEGORY =
		new EmiRecipeCategory(trId("scrapbox"), SCRAP_BOX_STACK, EmiTextures.SCRAPBOX,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory LARGE_HEAT_SINK_CATEGORY =
		new EmiRecipeCategory(trId("large_heat_sink"), LARGE_HEAT_SINK_STACK, LARGE_HEAT_SINK_STACK,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory VACUUM_FREEZER_CATEGORY =
		new EmiRecipeCategory(trId("vacuum_freezer"), VACUUM_FREEZER_STACK, EmiTextures.VACUUM_FREEZING,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory FLUID_REPLICATOR_CATEGORY =
		new EmiRecipeCategory(trId("fluid_replicator"), FLUID_REPLICATOR_STACK, EmiTextures.FLUID_REPLICATING,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory FUSION_REACTOR_CATEGORY =
		new EmiRecipeCategory(trId("fusion_reactor"), FUSION_CONTROL_COMPUTER_STACK, EmiTextures.FUSION_REACTOR,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory ROLLING_MACHINE_CATEGORY =
		new EmiRecipeCategory(trId("rolling_machine"), ROLLING_MACHINE_STACK, EmiTextures.ROLLING_MACHINE,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory SOLID_CANNING_MACHINE_CATEGORY =
		new EmiRecipeCategory(trId("solid_canning_machine"), SOLID_CANNING_MACHINE_STACK, EmiTextures.CANNING,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory WIRE_MILL_CATEGORY =
		new EmiRecipeCategory(trId("wire_mill"), WIRE_MILL_STACK, EmiTextures.WIRE_MILLING,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiStack LATHE_STACK = EmiStack.of(TRContent.Machine.LATHE);
	public static final EmiStack LARGE_LATHE_STACK = EmiStack.of(TRContent.Machine.LARGE_LATHE);
	public static final EmiStack LARGE_COMPRESSOR_STACK = EmiStack.of(TRContent.Machine.LARGE_COMPRESSOR);
	public static final EmiStack LARGE_WIRE_MILL_STACK = EmiStack.of(TRContent.Machine.LARGE_WIRE_MILL);
	public static final EmiStack LARGE_GRINDER_STACK = EmiStack.of(TRContent.Machine.LARGE_GRINDER);
	public static final EmiStack PRIMITIVE_DISTILLATION_TOWER_STACK = EmiStack.of(TRContent.Machine.PRIMITIVE_DISTILLATION_TOWER);
	public static final EmiStack ROTARY_HEARTH_FURNACE_STACK = EmiStack.of(TRContent.Machine.ROTARY_HEARTH_FURNACE);
	public static final EmiStack FURNACE_PRO_MAX_STACK = EmiStack.of(TRContent.Machine.FURNACE_PRO_MAX);
	public static final EmiStack PRECISE_ASSEMBLER_STACK = EmiStack.of(TRContent.Machine.PRECISE_ASSEMBLER);
	public static final EmiRecipeCategory LATHE_CATEGORY =
		new EmiRecipeCategory(trId("lathe"), LATHE_STACK, EmiTextures.LATHE,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory PRECISE_ASSEMBLER_CATEGORY =
		new EmiRecipeCategory(trId("precise_assembler"), PRECISE_ASSEMBLER_STACK, EmiTextures.PRECISE_ASSEMBLER,
			EmiRecipeSorting.compareOutputThenInput());

	public static final EmiRecipeCategory THERMAL_GENERATOR_CATEGORY =
		new EmiRecipeCategory(trId("thermal_generator"), THERMAL_GENERATOR_STACK, THERMAL_GENERATOR_STACK,
			EmiRecipeSorting.compareInputThenOutput());
	public static final EmiRecipeCategory GAS_TURBINE_CATEGORY =
		new EmiRecipeCategory(trId("gas_turbine"), GAS_TURBINE_STACK, GAS_TURBINE_STACK,
			EmiRecipeSorting.compareInputThenOutput());
	public static final EmiRecipeCategory DIESEL_GENERATOR_CATEGORY =
		new EmiRecipeCategory(trId("diesel_generator"), DIESEL_GENERATOR_STACK, DIESEL_GENERATOR_STACK,
			EmiRecipeSorting.compareInputThenOutput());
	public static final EmiRecipeCategory SEMI_FLUID_GENERATOR_CATEGORY =
		new EmiRecipeCategory(trId("semi_fluid_generator"), SEMI_FLUID_GENERATOR_STACK, SEMI_FLUID_GENERATOR_STACK,
			EmiRecipeSorting.compareInputThenOutput());
	public static final EmiRecipeCategory ROCKETDYNE_ENGINE_CATEGORY =
		new EmiRecipeCategory(trId("rocketdyne_engine"), ROCKETDYNE_F1A_ENGINE_STACK, ROCKETDYNE_F1A_ENGINE_STACK,
			EmiRecipeSorting.compareInputThenOutput());
	public static final EmiRecipeCategory PLASMA_GENERATOR_CATEGORY =
		new EmiRecipeCategory(trId("plasma_generator"), PLASMA_GENERATOR_STACK, PLASMA_GENERATOR_STACK,
			EmiRecipeSorting.compareInputThenOutput());

	public static final EmiRecipeCategory SPACE_ELEVATOR_ASSEMBLER_CATEGORY =
		new EmiRecipeCategory(trId("space_elevator_assembler"), SPACE_ELEVATOR_ASSEMBLER_STACK, SPACE_ELEVATOR_ASSEMBLER_STACK,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory SPACE_EXPLORATION_CATEGORY =
		new EmiRecipeCategory(trId("space_exploration"), SPACE_ELEVATOR_STACK, SPACE_ELEVATOR_STACK,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory SPACE_ELEVATOR_MINER_CATEGORY =
		new EmiRecipeCategory(trId("space_elevator_miner"), SPACE_ELEVATOR_MINER_STACK, SPACE_ELEVATOR_MINER_STACK,
			EmiRecipeSorting.compareOutputThenInput());

	public static final EmiRecipeCategory HUNTER_PROCESS_REACTOR_CATEGORY =
		new EmiRecipeCategory(trId("hunter_process_reactor"), HUNTER_PROCESS_REACTOR_STACK, EmiTextures.HUNTER_PROCESS_REACTOR,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory KROLL_REDUCTION_VESSEL_CATEGORY =
		new EmiRecipeCategory(trId("kroll_reduction_vessel"), KROLL_REDUCTION_VESSEL_STACK, EmiTextures.KROLL_REDUCTION_VESSEL,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory CULTIVATION_VESSEL_CATEGORY =
		new EmiRecipeCategory(trId("cultivation_vessel"), CULTIVATION_VESSEL_STACK, EmiTextures.CULTIVATION_VESSEL,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory IRRADIATED_MUTAGENSIS_CHAMBER_CATEGORY =
		new EmiRecipeCategory(trId("irradiated_mutagensis_chamber"), IRRADIATED_MUTAGENSIS_CHAMBER_STACK, EmiTextures.IRRADIATED_MUTAGENSIS_CHAMBER,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory SUPERCRITICAL_POLYMERIZATION_CHAMBER_CATEGORY =
		new EmiRecipeCategory(trId("supercritical_polymerization_chamber"), SUPERCRITICAL_POLYMERIZATION_CHAMBER_STACK, EmiTextures.SUPERCRITICAL_POLYMERIZATION_CHAMBER,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory LARGE_MIXER_CATEGORY =
		new EmiRecipeCategory(trId("large_mixer"), LARGE_MIXER_STACK, EmiTextures.MIXING,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory LARGE_REFINERY_CATEGORY =
		new EmiRecipeCategory(trId("large_refinery"), LARGE_REFINERY_STACK, EmiTextures.REFINING,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory ISOTOPE_SEPARATOR_CATEGORY =
		new EmiRecipeCategory(trId("isotope_separator"), ISOTOPE_SEPARATOR_STACK, EmiTextures.ROTOR,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory NAQUADAH_DERESONATOR_CATEGORY =
		new EmiRecipeCategory(trId("naquadah_deresonator"), NAQUADAH_DERESONATOR_STACK, EmiTextures.RESONATING,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory VOID_DRILL_CATEGORY =
		new EmiRecipeCategory(trId("void_drill"), VOID_DRILL_STACK, EmiTextures.DRILLING,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory GAS_COLLECTOR_CATEGORY =
		new EmiRecipeCategory(trId("gas_collector"), GAS_COLLECTOR_STACK, EmiTextures.COLLECTING,
			EmiRecipeSorting.compareOutputThenInput());

	public static final EmiRecipeCategory LARGE_CHEMICAL_REACTOR_CATEGORY =
		new EmiRecipeCategory(trId("large_chemical_reactor"), LARGE_CHEMICAL_REACTOR_STACK,
			EmiTextures.LARGE_CHEMICAL_REACTOR, EmiRecipeSorting.compareOutputThenInput());

	public static final EmiRecipeCategory ORE_CRUSHER_CATEGORY =
		new EmiRecipeCategory(trId("ore_crusher"), ORE_CRUSHER_STACK, EmiTextures.ORE_CRUSHER,
			EmiRecipeSorting.compareOutputThenInput());

	public static final EmiRecipeCategory GREENHOUSE_CATEGORY =
		new EmiRecipeCategory(trId("greenhouse"), LARGE_GREENHOUSE_STACK, EmiTextures.GREENHOUSE,
			EmiRecipeSorting.compareOutputThenInput());
	public static final EmiRecipeCategory RANCH_CATEGORY =
		new EmiRecipeCategory(trId("ranch"), LARGE_RANCH_STACK, EmiTextures.RANCH,
			EmiRecipeSorting.compareOutputThenInput());

	public static final EmiRecipeCategory FLUID_FROM_CONTAINER_CATEGORY =
		new EmiRecipeCategory(trId("fluid_from_container"), EmiStack.of(Items.BUCKET));
	public static final EmiRecipeCategory FLUID_INTO_CONTAINER_CATEGORY =
		new EmiRecipeCategory(trId("fluid_into_container"), EmiStack.of(Items.WATER_BUCKET));

	public static final EmiRecipeCategory MULTIBLOCK_INFO_CATEGORY =
		new EmiRecipeCategory(trId("multiblock_info"), EmiStack.of(TRContent.MULTIBLOCK_BUILDER));

	/**
	 * Maps every JSON multiblock definition id to its controller machine, used
	 * to build the multiblock info page.
	 */
	private static final Map<String, TRContent.Machine> MULTIBLOCK_MACHINES = Map.ofEntries(
		Map.entry("digital_miner", TRContent.Machine.DIGITAL_MINER),
		Map.entry("dyson_swarm_host", TRContent.Machine.DYSON_SWARM_HOST),
		Map.entry("dyson_swarm_receiver", TRContent.Machine.DYSON_SWARM_RECEIVER),
		Map.entry("large_chemical_reactor", TRContent.Machine.LARGE_CHEMICAL_REACTOR),
		Map.entry("distillation_tower", TRContent.Machine.DISTILLATION_TOWER),
		Map.entry("large_mixer", TRContent.Machine.LARGE_MIXER),
		Map.entry("large_refinery", TRContent.Machine.LARGE_REFINERY),
		Map.entry("isotope_separator", TRContent.Machine.ISOTOPE_SEPARATOR),
		Map.entry("naquadah_deresonator", TRContent.Machine.NAQUADAH_DERESONATOR),
		Map.entry("rocketdyne_f1a_engine", TRContent.Machine.ROCKETDYNE_F1A_ENGINE),
		Map.entry("void_drill", TRContent.Machine.VOID_DRILL),
		Map.entry("gas_collector", TRContent.Machine.GAS_COLLECTOR),
		Map.entry("fluid_replicator", TRContent.Machine.FLUID_REPLICATOR),
		Map.entry("implosion_compressor", TRContent.Machine.IMPLOSION_COMPRESSOR),
		Map.entry("industrial_blast_furnace", TRContent.Machine.INDUSTRIAL_BLAST_FURNACE),
		Map.entry("industrial_grinder", TRContent.Machine.INDUSTRIAL_GRINDER),
		Map.entry("industrial_sawmill", TRContent.Machine.INDUSTRIAL_SAWMILL),
		Map.entry("vacuum_freezer", TRContent.Machine.VACUUM_FREEZER),
		Map.entry("large_heat_sink", TRContent.Machine.LARGE_HEAT_SINK),
		Map.entry("large_canning_machine", TRContent.Machine.LARGE_CANNING_MACHINE),
		Map.entry("rotary_hearth_furnace", TRContent.Machine.ROTARY_HEARTH_FURNACE),
		Map.entry("large_compressor", TRContent.Machine.LARGE_COMPRESSOR),
		Map.entry("large_wire_mill", TRContent.Machine.LARGE_WIRE_MILL),
		Map.entry("large_ore_crusher", TRContent.Machine.LARGE_ORE_CRUSHER),
		Map.entry("large_grinder", TRContent.Machine.LARGE_GRINDER),
		Map.entry("primitive_distillation_tower", TRContent.Machine.PRIMITIVE_DISTILLATION_TOWER),
		Map.entry("large_lathe", TRContent.Machine.LARGE_LATHE),
		Map.entry("furnace_pro_max", TRContent.Machine.FURNACE_PRO_MAX),
		Map.entry("precise_assembler", TRContent.Machine.PRECISE_ASSEMBLER),
		Map.entry("industrial_alloy_smelter", TRContent.Machine.INDUSTRIAL_ALLOY_SMELTER),
		Map.entry("large_centrifuge", TRContent.Machine.LARGE_CENTRIFUGE),
		Map.entry("large_electrolyzer", TRContent.Machine.LARGE_ELECTROLYZER),
		Map.entry("large_extractor", TRContent.Machine.LARGE_EXTRACTOR),
		Map.entry("large_greenhouse", TRContent.Machine.LARGE_GREENHOUSE),
		Map.entry("large_ranch", TRContent.Machine.LARGE_RANCH),
		Map.entry("large_gas_turbine", TRContent.Machine.LARGE_GAS_TURBINE),
		Map.entry("large_combustion_engine", TRContent.Machine.LARGE_COMBUSTION_ENGINE),
		Map.entry("universal_chemical_fuel_engine", TRContent.Machine.UNIVERSAL_CHEMICAL_FUEL_ENGINE),
		Map.entry("space_elevator", TRContent.Machine.SPACE_ELEVATOR),
		Map.entry("space_elevator_assembler", TRContent.Machine.SPACE_ELEVATOR_ASSEMBLER),
		Map.entry("space_elevator_miner", TRContent.Machine.SPACE_ELEVATOR_MINER),
		Map.entry("hunter_process_reactor", TRContent.Machine.HUNTER_PROCESS_REACTOR),
		Map.entry("kroll_reduction_vessel", TRContent.Machine.KROLL_REDUCTION_VESSEL),
		Map.entry("cultivation_vessel", TRContent.Machine.CULTIVATION_VESSEL),
		Map.entry("irradiated_mutagensis_chamber", TRContent.Machine.IRRADIATED_MUTAGENSIS_CHAMBER),
		Map.entry("supercritical_polymerization_chamber", TRContent.Machine.SUPERCRITICAL_POLYMERIZATION_CHAMBER));

	@Override
	public void register(EmiRegistry registry) {
		// Alloy Smelting
		registry.addCategory(ALLOY_SMELTER_CATEGORY);
		registry.addWorkstation(ALLOY_SMELTER_CATEGORY, ALLOY_SMELTER_STACK);
		registry.addWorkstation(ALLOY_SMELTER_CATEGORY, IRON_ALLOY_FURNACE_STACK);
		registry.addWorkstation(ALLOY_SMELTER_CATEGORY, INDUSTRIAL_ALLOY_SMELTER_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.ALLOY_SMELTER)) {
			registry.addRecipe(new SimpleTwoInputEmiRecipe(recipe, ALLOY_SMELTER_CATEGORY, 1));
		}

		// Assembling
		registry.addCategory(ASSEMBLING_MACHINE_CATEGORY);
		registry.addWorkstation(ASSEMBLING_MACHINE_CATEGORY, ASSEMBLY_MACHINE_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.ASSEMBLING_MACHINE)) {
			registry.addRecipe(new AssemblingMachineEmiRecipe(recipe));
		}

		// Blast Furnace
		registry.addCategory(BLAST_FURNACE_CATEGORY);
		registry.addWorkstation(BLAST_FURNACE_CATEGORY, BLAST_FURNACE_STACK);
		registry.addWorkstation(BLAST_FURNACE_CATEGORY, ROTARY_HEARTH_FURNACE_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.BLAST_FURNACE)) {
			registry.addRecipe(new BlastFurnaceEmiRecipe(recipe));
		}

		// Centrifuge
		registry.addCategory(CENTRIFUGE_CATEGORY);
		registry.addWorkstation(CENTRIFUGE_CATEGORY, INDUSTRIAL_CENTRIFUGE_STACK);
		registry.addWorkstation(CENTRIFUGE_CATEGORY, LARGE_CENTRIFUGE_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.CENTRIFUGE)) {
			registry.addRecipe(new CentrifugeEmiRecipe(recipe));
		}

		// Chemical Reacting (small)
		registry.addCategory(CHEMICAL_REACTOR_CATEGORY);
		registry.addWorkstation(CHEMICAL_REACTOR_CATEGORY, CHEMICAL_REACTOR_STACK);
		registry.addWorkstation(CHEMICAL_REACTOR_CATEGORY, LARGE_CHEMICAL_REACTOR_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.CHEMICAL_REACTOR)) {
			registry.addRecipe(new TwoInTwoOutEmiRecipe(recipe, CHEMICAL_REACTOR_CATEGORY, 10));
		}

		// Large Chemical Reactor
		registry.addCategory(LARGE_CHEMICAL_REACTOR_CATEGORY);
		registry.addWorkstation(LARGE_CHEMICAL_REACTOR_CATEGORY, LARGE_CHEMICAL_REACTOR_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.LARGE_CHEMICAL_REACTOR)) {
			registry.addRecipe(new LargeChemicalReactorEmiRecipe(recipe));
		}

		// Ore Crushing
		registry.addCategory(ORE_CRUSHER_CATEGORY);
		registry.addWorkstation(ORE_CRUSHER_CATEGORY, ORE_CRUSHER_STACK);
		registry.addWorkstation(ORE_CRUSHER_CATEGORY, LARGE_ORE_CRUSHER_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.ORE_CRUSHER)) {
			registry.addRecipe(new OreCrusherEmiRecipe(recipe));
		}

		// Greenhouse growing
		registry.addCategory(GREENHOUSE_CATEGORY);
		registry.addWorkstation(GREENHOUSE_CATEGORY, LARGE_GREENHOUSE_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.GREENHOUSE)) {
			registry.addRecipe(new SimpleTwoOutputEmiRecipe(recipe, GREENHOUSE_CATEGORY, 32));
		}

		// Ranch breeding
		registry.addCategory(RANCH_CATEGORY);
		registry.addWorkstation(RANCH_CATEGORY, LARGE_RANCH_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.RANCH)) {
			registry.addRecipe(new SimpleTwoOutputEmiRecipe(recipe, RANCH_CATEGORY, 32));
		}

		// Compressing
		registry.addCategory(COMPRESSOR_CATEGORY);
		registry.addWorkstation(COMPRESSOR_CATEGORY, COMPRESSOR_STACK);
		registry.addWorkstation(COMPRESSOR_CATEGORY, LARGE_COMPRESSOR_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.COMPRESSOR)) {
			registry.addRecipe(new SimpleOneInputEmiRecipe(recipe, COMPRESSOR_CATEGORY, 1));
		}

		// Distillation Tower
		registry.addCategory(DISTILLATION_TOWER_CATEGORY);
		registry.addWorkstation(DISTILLATION_TOWER_CATEGORY, DISTILLATION_TOWER_STACK);
		registry.addWorkstation(DISTILLATION_TOWER_CATEGORY, PRIMITIVE_DISTILLATION_TOWER_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.DISTILLATION_TOWER)) {
			registry.addRecipe(new DistillationTowerEmiRecipe(recipe));
		}

		// Extracting
		registry.addCategory(EXTRACTOR_CATEGORY);
		registry.addWorkstation(EXTRACTOR_CATEGORY, EXTRACTOR_STACK);
		registry.addWorkstation(EXTRACTOR_CATEGORY, LARGE_EXTRACTOR_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.EXTRACTOR)) {
			registry.addRecipe(new SimpleOneInputEmiRecipe(recipe, EXTRACTOR_CATEGORY, 1));
		}

		// Grinding
		registry.addCategory(GRINDER_CATEGORY);
		registry.addWorkstation(GRINDER_CATEGORY, GRINDER_STACK);
		registry.addWorkstation(GRINDER_CATEGORY, INDUSTRIAL_GRINDER_STACK);
		registry.addWorkstation(GRINDER_CATEGORY, LARGE_GRINDER_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.GRINDER)) {
			registry.addRecipe(new SimpleOneInputEmiRecipe(recipe, GRINDER_CATEGORY, 1));
		}

		// Implosion Compressor
		registry.addCategory(IMPLOSION_COMPRESSOR_CATEGORY);
		registry.addWorkstation(IMPLOSION_COMPRESSOR_CATEGORY, IMPLOSION_COMPRESSOR_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.IMPLOSION_COMPRESSOR)) {
			registry.addRecipe(new ImplosionCompressorEmiRecipe(recipe));
		}

		// Industrial Electrolyzing
		registry.addCategory(INDUSTRIAL_ELECTROLYZER_CATEGORY);
		registry.addWorkstation(INDUSTRIAL_ELECTROLYZER_CATEGORY, INDUSTRIAL_ELECTROLYZER_STACK);
		registry.addWorkstation(INDUSTRIAL_ELECTROLYZER_CATEGORY, LARGE_ELECTROLYZER_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.INDUSTRIAL_ELECTROLYZER)) {
			registry.addRecipe(new IndustrialElectrolyzerEmiRecipe(recipe));
		}

		// Industrial Grinding
		registry.addCategory(INDUSTRIAL_GRINDER_CATEGORY);
		registry.addWorkstation(INDUSTRIAL_GRINDER_CATEGORY, INDUSTRIAL_GRINDER_STACK);
		LongHolder grinderCapacityHolder = new LongHolder(1000 * 81);
		for (var recipe : getRecipes(registry, ModRecipes.INDUSTRIAL_GRINDER)) {
			registry.addRecipe(new IndustrialGrinderEmiRecipe(recipe, grinderCapacityHolder));
		}

		// Industrial Sawmilling
		registry.addCategory(INDUSTRIAL_SAWMILL_CATEGORY);
		registry.addWorkstation(INDUSTRIAL_SAWMILL_CATEGORY, INDUSTRIAL_SAWMILL_STACK);
		LongHolder sawmillCapacityHolder = new LongHolder(1000 * 81);
		for (var recipe : getRecipes(registry, ModRecipes.INDUSTRIAL_SAWMILL)) {
			registry.addRecipe(new IndustrialSawmillEmiRecipe(recipe, sawmillCapacityHolder));
		}

		// Scrapbox
		registry.addCategory(SCRAPBOX_CATEGORY);
		registry.addWorkstation(SCRAPBOX_CATEGORY, SCRAPBOXINATOR_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.SCRAPBOX)) {
			registry.addRecipe(new SimpleOneInputEmiRecipe(recipe, SCRAPBOX_CATEGORY, 1));
		}

		// Vacuum Freezing
		registry.addCategory(VACUUM_FREEZER_CATEGORY);
		registry.addWorkstation(VACUUM_FREEZER_CATEGORY, VACUUM_FREEZER_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.VACUUM_FREEZER)) {
			registry.addRecipe(new SimpleOneInputEmiRecipe(recipe, VACUUM_FREEZER_CATEGORY, 64));
		}

		// Large Heat Sink: own recipe type with its own coolant accounting.
		registry.addCategory(LARGE_HEAT_SINK_CATEGORY);
		registry.addWorkstation(LARGE_HEAT_SINK_CATEGORY, LARGE_HEAT_SINK_STACK);
		LongHolder heatSinkCapacityHolder = new LongHolder(1000 * 81);
		for (var recipe : getRecipes(registry, ModRecipes.LARGE_HEAT_SINK)) {
			registry.addRecipe(new LargeHeatSinkEmiRecipe(recipe, heatSinkCapacityHolder));
		}

		// Fluid Replicating
		registry.addCategory(FLUID_REPLICATOR_CATEGORY);
		registry.addWorkstation(FLUID_REPLICATOR_CATEGORY, FLUID_REPLICATOR_STACK);
		LongHolder replicatorCapacityHolder = new LongHolder(1000 * 81);
		for (var recipe : getRecipes(registry, ModRecipes.FLUID_REPLICATOR)) {
			registry.addRecipe(new FluidReplicatorEmiRecipe(recipe, replicatorCapacityHolder));
		}

		// Fusion Reactor
		registry.addCategory(FUSION_REACTOR_CATEGORY);
		registry.addWorkstation(FUSION_REACTOR_CATEGORY, FUSION_CONTROL_COMPUTER_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.FUSION_REACTOR)) {
			registry.addRecipe(new FusionReactorEmiRecipe(recipe));
		}

		// Rolling Machine
		registry.addCategory(ROLLING_MACHINE_CATEGORY);
		registry.addWorkstation(ROLLING_MACHINE_CATEGORY, ROLLING_MACHINE_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.ROLLING_MACHINE)) {
			registry.addRecipe(new RollingMachineEmiRecipe(recipe));
		}

		// Solid Canning
		registry.addCategory(SOLID_CANNING_MACHINE_CATEGORY);
		registry.addWorkstation(SOLID_CANNING_MACHINE_CATEGORY, SOLID_CANNING_MACHINE_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.SOLID_CANNING_MACHINE)) {
			registry.addRecipe(new SimpleTwoInputEmiRecipe(recipe, SOLID_CANNING_MACHINE_CATEGORY, 1));
		}

		// Wire Milling
		registry.addCategory(WIRE_MILL_CATEGORY);
		registry.addWorkstation(WIRE_MILL_CATEGORY, WIRE_MILL_STACK);
		registry.addWorkstation(WIRE_MILL_CATEGORY, LARGE_WIRE_MILL_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.WIRE_MILL)) {
			registry.addRecipe(new SimpleOneInputEmiRecipe(recipe, WIRE_MILL_CATEGORY, 1));
		}

		// Lathe
		registry.addCategory(LATHE_CATEGORY);
		registry.addWorkstation(LATHE_CATEGORY, LATHE_STACK);
		registry.addWorkstation(LATHE_CATEGORY, LARGE_LATHE_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.LATHE)) {
			registry.addRecipe(new SimpleOneInputEmiRecipe(recipe, LATHE_CATEGORY, 1));
		}

		// Precise Assembler
		registry.addCategory(PRECISE_ASSEMBLER_CATEGORY);
		registry.addWorkstation(PRECISE_ASSEMBLER_CATEGORY, PRECISE_ASSEMBLER_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.PRECISE_ASSEMBLER)) {
			registry.addRecipe(new PreciseAssemblerEmiRecipe(recipe));
		}

		// Generators
		registry.addCategory(THERMAL_GENERATOR_CATEGORY);
		registry.addWorkstation(THERMAL_GENERATOR_CATEGORY, THERMAL_GENERATOR_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.THERMAL_GENERATOR)) {
			registry.addRecipe(new FluidGeneratorEmiRecipe(recipe, THERMAL_GENERATOR_CATEGORY, 10, 1000000));
		}

		registry.addCategory(GAS_TURBINE_CATEGORY);
		registry.addWorkstation(GAS_TURBINE_CATEGORY, GAS_TURBINE_STACK);
		registry.addWorkstation(GAS_TURBINE_CATEGORY, LARGE_GAS_TURBINE_STACK);
		registry.addWorkstation(GAS_TURBINE_CATEGORY, UNIVERSAL_CHEMICAL_FUEL_ENGINE_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.GAS_GENERATOR)) {
			registry.addRecipe(new FluidGeneratorEmiRecipe(recipe, GAS_TURBINE_CATEGORY, 10, 1000000));
		}

		registry.addCategory(DIESEL_GENERATOR_CATEGORY);
		registry.addWorkstation(DIESEL_GENERATOR_CATEGORY, DIESEL_GENERATOR_STACK);
		registry.addWorkstation(DIESEL_GENERATOR_CATEGORY, LARGE_COMBUSTION_ENGINE_STACK);
		registry.addWorkstation(DIESEL_GENERATOR_CATEGORY, UNIVERSAL_CHEMICAL_FUEL_ENGINE_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.DIESEL_GENERATOR)) {
			registry.addRecipe(new FluidGeneratorEmiRecipe(recipe, DIESEL_GENERATOR_CATEGORY, 10, 10000));
		}

		registry.addCategory(SEMI_FLUID_GENERATOR_CATEGORY);
		registry.addWorkstation(SEMI_FLUID_GENERATOR_CATEGORY, SEMI_FLUID_GENERATOR_STACK);
		registry.addWorkstation(SEMI_FLUID_GENERATOR_CATEGORY, UNIVERSAL_CHEMICAL_FUEL_ENGINE_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.SEMI_FLUID_GENERATOR)) {
			registry.addRecipe(new FluidGeneratorEmiRecipe(recipe, SEMI_FLUID_GENERATOR_CATEGORY, 10, 1000000));
		}

		// Space Elevator units
		registry.addCategory(SPACE_ELEVATOR_ASSEMBLER_CATEGORY);
		registry.addWorkstation(SPACE_ELEVATOR_ASSEMBLER_CATEGORY, SPACE_ELEVATOR_ASSEMBLER_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.SPACE_ELEVATOR_ASSEMBLER)) {
			registry.addRecipe(new SpaceElevatorAssemblerEmiRecipe(recipe));
		}

		registry.addCategory(SPACE_EXPLORATION_CATEGORY);
		registry.addWorkstation(SPACE_EXPLORATION_CATEGORY, SPACE_ELEVATOR_STACK);
		registry.addCategory(SPACE_ELEVATOR_MINER_CATEGORY);
		registry.addWorkstation(SPACE_ELEVATOR_MINER_CATEGORY, SPACE_ELEVATOR_MINER_STACK);
		// Legacy SpaceElevatorMiner recipes are no longer executable. Only the
		// server's current-viewer filtered task catalogue may advertise mining.
		SpaceEmiData.Bridge.register(registry);

		// Misc multiblock machines
		registry.addCategory(HUNTER_PROCESS_REACTOR_CATEGORY);
		registry.addWorkstation(HUNTER_PROCESS_REACTOR_CATEGORY, HUNTER_PROCESS_REACTOR_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.HUNTER_PROCESS_REACTOR)) {
			registry.addRecipe(new SixInFourOutEmiRecipe(recipe, HUNTER_PROCESS_REACTOR_CATEGORY));
		}

		registry.addCategory(KROLL_REDUCTION_VESSEL_CATEGORY);
		registry.addWorkstation(KROLL_REDUCTION_VESSEL_CATEGORY, KROLL_REDUCTION_VESSEL_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.KROLL_REDUCTION_VESSEL)) {
			registry.addRecipe(new SixInFourOutEmiRecipe(recipe, KROLL_REDUCTION_VESSEL_CATEGORY));
		}

		registry.addCategory(CULTIVATION_VESSEL_CATEGORY);
		registry.addWorkstation(CULTIVATION_VESSEL_CATEGORY, CULTIVATION_VESSEL_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.CULTIVATION_VESSEL)) {
			registry.addRecipe(new FourInTwoOutEmiRecipe(recipe, CULTIVATION_VESSEL_CATEGORY));
		}

		registry.addCategory(IRRADIATED_MUTAGENSIS_CHAMBER_CATEGORY);
		registry.addWorkstation(IRRADIATED_MUTAGENSIS_CHAMBER_CATEGORY, IRRADIATED_MUTAGENSIS_CHAMBER_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.IRRADIATED_MUTAGENSIS_CHAMBER)) {
			registry.addRecipe(new FourInTwoOutEmiRecipe(recipe, IRRADIATED_MUTAGENSIS_CHAMBER_CATEGORY));
		}

		registry.addCategory(SUPERCRITICAL_POLYMERIZATION_CHAMBER_CATEGORY);
		registry.addWorkstation(SUPERCRITICAL_POLYMERIZATION_CHAMBER_CATEGORY, SUPERCRITICAL_POLYMERIZATION_CHAMBER_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.SUPERCRITICAL_POLYMERIZATION_CHAMBER)) {
			registry.addRecipe(new FourInTwoOutEmiRecipe(recipe, SUPERCRITICAL_POLYMERIZATION_CHAMBER_CATEGORY));
		}

		registry.addCategory(LARGE_MIXER_CATEGORY);
		registry.addWorkstation(LARGE_MIXER_CATEGORY, LARGE_MIXER_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.LARGE_MIXER)) {
			registry.addRecipe(new FourInSixOutEmiRecipe(recipe, LARGE_MIXER_CATEGORY));
		}

		registry.addCategory(LARGE_REFINERY_CATEGORY);
		registry.addWorkstation(LARGE_REFINERY_CATEGORY, LARGE_REFINERY_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.LARGE_REFINERY)) {
			registry.addRecipe(new FourInSixOutEmiRecipe(recipe, LARGE_REFINERY_CATEGORY));
		}

		registry.addCategory(ISOTOPE_SEPARATOR_CATEGORY);
		registry.addWorkstation(ISOTOPE_SEPARATOR_CATEGORY, ISOTOPE_SEPARATOR_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.ISOTOPE_SEPARATOR)) {
			registry.addRecipe(new IsotopeSeparatorEmiRecipe(recipe));
		}

		registry.addCategory(NAQUADAH_DERESONATOR_CATEGORY);
		registry.addWorkstation(NAQUADAH_DERESONATOR_CATEGORY, NAQUADAH_DERESONATOR_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.NAQUADAH_DERESONATOR)) {
			registry.addRecipe(new NaquadahDeresonatorEmiRecipe(recipe));
		}

		registry.addCategory(VOID_DRILL_CATEGORY);
		registry.addWorkstation(VOID_DRILL_CATEGORY, VOID_DRILL_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.VOID_DRILL)) {
			registry.addRecipe(new VoidDrillEmiRecipe(recipe));
		}

		registry.addCategory(GAS_COLLECTOR_CATEGORY);
		registry.addWorkstation(GAS_COLLECTOR_CATEGORY, GAS_COLLECTOR_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.GAS_COLLECTOR)) {
			registry.addRecipe(new GasCollectorEmiRecipe(recipe));
		}

		// Rocketdyne F-1A: a fuel-only category. The engine's compressed air is a
		// hard requirement of the machine rather than part of the fuel definition,
		// so the recipe page shows just the fuel and its calorific value.
		registry.addCategory(ROCKETDYNE_ENGINE_CATEGORY);
		registry.addWorkstation(ROCKETDYNE_ENGINE_CATEGORY, ROCKETDYNE_F1A_ENGINE_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.ROCKETDYNE_ENGINE)) {
			registry.addRecipe(new FluidGeneratorEmiRecipe(recipe, ROCKETDYNE_ENGINE_CATEGORY, 10, 1000000));
		}

		registry.addCategory(PLASMA_GENERATOR_CATEGORY);
		registry.addWorkstation(PLASMA_GENERATOR_CATEGORY, PLASMA_GENERATOR_STACK);
		for (var recipe : getRecipes(registry, ModRecipes.PLASMA_GENERATOR)) {
			registry.addRecipe(new FluidGeneratorEmiRecipe(recipe, PLASMA_GENERATOR_CATEGORY, 10, 500000000));
		}

		// Add machines that do vanilla things
		registry.addWorkstation(VanillaEmiRecipeCategories.CRAFTING, AUTO_CRAFTING_TABLE_STACK);
		registry.addWorkstation(VanillaEmiRecipeCategories.SMELTING, IRON_FURNACE_STACK);
		registry.addWorkstation(VanillaEmiRecipeCategories.SMELTING, ELECTRIC_FURNACE_STACK);
		registry.addWorkstation(VanillaEmiRecipeCategories.SMELTING, FURNACE_PRO_MAX_STACK);

		// Multiblock structure info: every JSON-defined machine lists the
		// blocks it needs (block × count) as inputs and its controller as output.
		registry.addCategory(MULTIBLOCK_INFO_CATEGORY);
		registry.addRecipe(MultiblockInfoEmiRecipe.fusion());
		registry.addRecipe(MultiblockInfoEmiRecipe.greenhouse());
		for (Map.Entry<String, TRContent.Machine> entry : MULTIBLOCK_MACHINES.entrySet()) {
			MultiblockDefinition definition = MultiblockDefinitionLoader.get(entry.getKey());
			if (definition == null) {
				continue;
			}
			registry.addRecipe(new MultiblockInfoEmiRecipe(entry.getKey(), definition, entry.getValue().block));
		}

		// Fluid ↔ Cell container recipes
		registry.addCategory(FLUID_FROM_CONTAINER_CATEGORY);
		registry.addCategory(FLUID_INTO_CONTAINER_CATEGORY);

		// Cells should be compared with NBT data
		registry.setDefaultComparison(CELL, Comparison.compareComponents());

		// Fluid into and from Cells
		Identifier cellId = CELL.getId();
		for (Fluid fluid : Registries.FLUID) {

			if (!fluid.isStill(fluid.getDefaultState())) {
				continue;
			}

		Identifier fluidId = Registries.FLUID.getId(fluid);
			EmiStack fluidStack = EmiStack.of(fluid, 1000 * 81);
			EmiStack fluidCellStack = EmiStack.of(DynamicCellItem.getCellWithFluid(fluid));

			Identifier fromId =
				Identifier.of("techreborn",
					"/fluid_from_container/extra_mod_integrations_core/" + cellId.getNamespace() + "/" +
						cellId.getNamespace() + "/" + fluidId.getNamespace() + "/" + fluidId.getPath());
			registry.addRecipe(new techreborn.client.compat.emi.core.FluidFromContainerEmiRecipe(fromId, fluidStack, fluidCellStack, CELL));
			Identifier intoId =
				Identifier.of("techreborn",
					"/fluid_into_container/extra_mod_integrations_core/" + cellId.getNamespace() + "/" +
						cellId.getNamespace() + "/" + fluidId.getNamespace() + "/" + fluidId.getPath());
			registry.addRecipe(new techreborn.client.compat.emi.core.FluidIntoContainerEmiRecipe(intoId, fluidStack, CELL, fluidCellStack));
		}
	}

	public static Identifier trId(String path) {
		return Identifier.of("techreborn", path);
	}

	@SuppressWarnings("unchecked")
	private static <T extends net.minecraft.recipe.Recipe<?>> List<RecipeEntry<T>>
		getRecipes(EmiRegistry registry, RecipeType<T> type) {
		List<RecipeEntry<T>> list = new java.util.ArrayList<>();
		for (RecipeEntry<?> entry : registry.getRecipeManager().values()) {
			if (entry.value().getType() == type) {
				list.add((RecipeEntry<T>) entry);
			}
		}
		return list;
	}
}
