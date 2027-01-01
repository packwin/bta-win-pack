package packwin.winmod;

import net.minecraft.core.block.*;
import net.minecraft.core.block.entity.TileEntityDispatcher;
import net.minecraft.core.block.material.Materials;
import net.minecraft.core.block.tag.BlockTags;
import net.minecraft.core.item.block.ItemBlockSlabPainted;
import net.minecraft.core.item.block.ItemBlockStairsPainted;
import net.minecraft.core.sound.BlockSounds;
import net.minecraft.core.util.collection.NamespaceID;
import packwin.winmod.beacon.BlockLogicBeacon;
import packwin.winmod.beacon.TileEntityBeacon;
import packwin.winmod.blocks.*;
import packwin.winmod.client.FurnitureCreativeInventory;
import packwin.winmod.seavent.TileEntitySeaVent;
import turniplabs.halplibe.helper.BlockBuilder;
import turniplabs.halplibe.helper.creativeInventory.CreativeInventoryCategory;
import turniplabs.halplibe.helper.creativeInventory.CreativeInventoryPlacement;

public class WMBlocks {

	public static Block<? extends BlockLogicAxisAligned> THATCH;
	public static Block<? extends BlockLogicSlab> SLAB_THATCH;
	public static Block<? extends BlockLogicStairs> STAIRS_THATCH;

	public static Block<? extends BlockLogicCropsCoffee> CROPS_COFFEE;

	public static Block<? extends BlockLogicPipe> PIPE;

	public static Block<? extends BlockLogicBeacon> BEACON;

	public static Block<? extends BlockLogic> SLAB_WOOL;
	public static Block<? extends BlockLogic> STAIRS_WOOL;

	public static Block<? extends BlockLogic> CORAL_BLUE;
	public static Block<? extends BlockLogic> CORAL_PINK;
	public static Block<? extends BlockLogic> CORAL_PURPLE;
	public static Block<? extends BlockLogic> CORAL_RED;
	public static Block<? extends BlockLogic> CORAL_YELLOW;

	public static Block<? extends BlockLogicCoralStem> CORAL_STEM;

	public static Block<? extends BlockLogicSeaLantern> SEA_LANTERN;
	public static Block<? extends BlockLogicSeaLantern> SEA_LANTERN_LIT;

	public static Block<? extends BlockLogicSeagrassStill> SEAGRASS;
	public static Block<? extends BlockLogicSeagrassFlowing> SEAGRASS_FLOWING;

	public static Block<? extends BlockLogic> SEA_VENT;

	public static Block<? extends BlockLogic> BRICKS_MUD;
	public static Block<? extends BlockLogicSlab> SLAB_BRICKS_MUD;
	public static Block<? extends BlockLogicStairs> STAIRS_BRICKS_MUD;

	public static Block<? extends BlockLogic> DIRT_COARSE;

	public static Block<? extends BlockLogic> SAPLING_APPLE;
	public static Block<? extends BlockLogic> LEAVES_APPLE_FLOWERING;

	public static void register() {
//		int startingBlockID = 12000;

		FurnitureCreativeInventory.register();

		THATCH = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(.75f)
			.setResistance(2.0f)
			.addTags(BlockTags.MINEABLE_BY_HOE)
			.setBlockSound(BlockSounds.GRASS)
			.setCreativeInventoryPlacement(new CreativeInventoryPlacement.Category(CreativeInventoryCategory.MISCELLANEOUS))
			.build("thatch", 12000, block -> new BlockLogicAxisAligned(block, Materials.LEAVES));

		SLAB_THATCH = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(.75f)
			.setResistance(2.0f)
			.addTags(BlockTags.MINEABLE_BY_HOE)
			.setBlockSound(BlockSounds.GRASS)
			.setCreativeInventoryPlacement(new CreativeInventoryPlacement.Category(CreativeInventoryCategory.MISCELLANEOUS))
			.build("slab_thatch", 12001, block -> new BlockLogicSlab(block, THATCH));

		STAIRS_THATCH = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(.75f)
			.setResistance(2.0f)
			.addTags(BlockTags.MINEABLE_BY_HOE)
			.setBlockSound(BlockSounds.GRASS)
			.setCreativeInventoryPlacement(new CreativeInventoryPlacement.Category(CreativeInventoryCategory.MISCELLANEOUS))
			.build("stairs_thatch", 12002, block -> new BlockLogicStairs(block, THATCH));

		CROPS_COFFEE = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(0.0f)
			.addTags(BlockTags.BROKEN_BY_FLUIDS)
			.setBlockSound(BlockSounds.GRASS)
			.build("coffee_crop", 12003, BlockLogicCropsCoffee::new);

		TileEntityDispatcher.addMapping(TileEntityPipe.class, NamespaceID.fromPool(WinMod.MOD_ID, "pipe"));
		PIPE = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(2.0f)
			.addTags(BlockTags.MINEABLE_BY_PICKAXE)
			.setTileEntity(TileEntityPipe::new)
			.setBlockSound(BlockSounds.METAL)
			.setCreativeInventoryPlacement(new CreativeInventoryPlacement.Category(CreativeInventoryCategory.MISCELLANEOUS))
			.build("pipe", 12004, BlockLogicPipe::new);

		TileEntityDispatcher.addMapping(TileEntityBeacon.class, NamespaceID.fromPool(WinMod.MOD_ID, "beacon"));
		BEACON = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(10f)
			.setResistance(250f)
			.setLuminance(15)
			.setBlockSound(BlockSounds.STONE)
			.addTags(BlockTags.MINEABLE_BY_PICKAXE)
			.setCreativeInventoryPlacement(new CreativeInventoryPlacement.Category(CreativeInventoryCategory.MISCELLANEOUS))
			.build("beacon", 12005, block -> new BlockLogicBeacon(block, Materials.STONE));

		SLAB_WOOL = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(0.8f)
			.setBlockSound(BlockSounds.CLOTH)
			.addTags(BlockTags.MINEABLE_BY_SHEARS)
			.setCreativeInventoryPlacement(new CreativeInventoryPlacement.Category(CreativeInventoryCategory.MISCELLANEOUS))
			.setBlockItem(ItemBlockSlabPainted::new)
			.build("slab_wool", 12006,
				b -> new BlockLogicSlabWool(b, Blocks.WOOL))
			.withLitInteriorSurface(true);

		STAIRS_WOOL = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(0.8f)
			.setBlockSound(BlockSounds.CLOTH)
			.addTags(BlockTags.MINEABLE_BY_SHEARS)
			.setCreativeInventoryPlacement(new CreativeInventoryPlacement.Category(CreativeInventoryCategory.MISCELLANEOUS))
			.setBlockItem(ItemBlockStairsPainted::new)
			.build("stairs_wool", 12007,
				b -> new BlockLogicStairsWool(b, Blocks.WOOL))
			.withLitInteriorSurface(true);

		CORAL_BLUE = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(2f)
			.setBlockSound(BlockSounds.GRASS)
			.addTags(BlockTags.MINEABLE_BY_HOE)
			.setCreativeInventoryPlacement(new CreativeInventoryPlacement.Category(CreativeInventoryCategory.MISCELLANEOUS))
			.build("coral_blue", 12008, block -> new BlockLogic(block, Materials.CACTUS));

		CORAL_PINK = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(2f)
			.setBlockSound(BlockSounds.GRASS)
			.addTags(BlockTags.MINEABLE_BY_HOE)
			.setCreativeInventoryPlacement(new CreativeInventoryPlacement.Category(CreativeInventoryCategory.MISCELLANEOUS))
			.build("coral_pink", 12009, block -> new BlockLogic(block, Materials.CACTUS));

		CORAL_PURPLE = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(2f)
			.setBlockSound(BlockSounds.GRASS)
			.addTags(BlockTags.MINEABLE_BY_HOE)
			.setCreativeInventoryPlacement(new CreativeInventoryPlacement.Category(CreativeInventoryCategory.MISCELLANEOUS))
			.build("coral_purple", 12010, block -> new BlockLogic(block, Materials.CACTUS));

		CORAL_RED = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(2f)
			.setBlockSound(BlockSounds.GRASS)
			.addTags(BlockTags.MINEABLE_BY_HOE)
			.setCreativeInventoryPlacement(new CreativeInventoryPlacement.Category(CreativeInventoryCategory.MISCELLANEOUS))
			.build("coral_red", 12011, block -> new BlockLogic(block, Materials.CACTUS));

		CORAL_YELLOW = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(2f)
			.setBlockSound(BlockSounds.GRASS)
			.addTags(BlockTags.MINEABLE_BY_HOE)
			.setCreativeInventoryPlacement(new CreativeInventoryPlacement.Category(CreativeInventoryCategory.MISCELLANEOUS))
			.build("coral_yellow", 12012, block -> new BlockLogic(block, Materials.CACTUS));

		CORAL_STEM = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(2.0f)
			.setBlockSound(BlockSounds.STONE)
			.addTags(BlockTags.MINEABLE_BY_PICKAXE)
			.setCreativeInventoryPlacement(new CreativeInventoryPlacement.Category(CreativeInventoryCategory.MISCELLANEOUS))
			.build("coral_stem", 12013, block -> new BlockLogicCoralStem(block, Materials.CACTUS));

		SEA_LANTERN = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(2.5f)
			.setLuminance(8)
			.addTags(BlockTags.MINEABLE_BY_HOE)
			.setBlockSound(BlockSounds.GRASS)
			.setCreativeInventoryPlacement(new CreativeInventoryPlacement.Category(CreativeInventoryCategory.MISCELLANEOUS))
			.build("sea_lantern", 12014, block -> new BlockLogicSeaLantern(block, Materials.GLASS));

		SEA_LANTERN_LIT = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(2.5f)
			.setLuminance(15)
			.addTags(BlockTags.MINEABLE_BY_HOE)
			.setBlockSound(BlockSounds.GRASS)
			.build("sea_lantern_lit", 12015, block -> new BlockLogicSeaLantern(block, Materials.GLASS));

		SEAGRASS = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(0.0f)
			.setResistance(0.0f)
			.setLightOpacity(Blocks.FLUID_WATER_STILL.lightBlock())
			.setBlockSound(BlockSounds.GRASS)
			.addTags(BlockTags.IS_WATER, BlockTags.PLACE_OVERWRITES, BlockTags.MINEABLE_BY_SHEARS)
			.setCreativeInventoryPlacement(new CreativeInventoryPlacement.Category(CreativeInventoryCategory.MISCELLANEOUS))
			.build("seagrass", 12016,
				block -> new BlockLogicSeagrassStill(block, SEAGRASS_FLOWING));

		SEAGRASS_FLOWING = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(0.0f)
			.setResistance(0.0f)
			.setLightOpacity(Blocks.FLUID_WATER_FLOWING.lightBlock())
			.setBlockSound(BlockSounds.GRASS)
			.addTags(BlockTags.IS_WATER, BlockTags.PLACE_OVERWRITES, BlockTags.MINEABLE_BY_SHEARS, BlockTags.NOT_IN_CREATIVE_MENU)
			.setStatParent(() -> SEAGRASS)
			.build("seagrass_flowing", 12017,
				block -> new BlockLogicSeagrassFlowing(block, SEAGRASS));

		SEA_VENT = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(3.0f)
			.setResistance(10.0f)
			.setLuminance(13)
			.setBlockSound(BlockSounds.STONE)
			.addTags(BlockTags.MINEABLE_BY_PICKAXE)
			.setCreativeInventoryPlacement(new CreativeInventoryPlacement.Category(CreativeInventoryCategory.MISCELLANEOUS))
			.build("sea_vent", 12018, BlockLogicSeaVent::new);
		TileEntityDispatcher.addMapping(
			TileEntitySeaVent.class,
			NamespaceID.fromPool(WinMod.MOD_ID, "sea_vent")
		);

		BRICKS_MUD = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(1.75f)
			.setResistance(7.0f)
			.addTags(BlockTags.MINEABLE_BY_PICKAXE)
			.setBlockSound(BlockSounds.STONE)
			.setCreativeInventoryPlacement(new CreativeInventoryPlacement.Category(CreativeInventoryCategory.MISCELLANEOUS))
			.build("bricks_mud", 12019, block -> new BlockLogic(block, Materials.STONE));

		SLAB_BRICKS_MUD = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(1.75f)
			.setResistance(7.0f)
			.addTags(BlockTags.MINEABLE_BY_PICKAXE)
			.setBlockSound(BlockSounds.STONE)
			.setCreativeInventoryPlacement(new CreativeInventoryPlacement.Category(CreativeInventoryCategory.MISCELLANEOUS))
			.build("slab_bricks_mud", 12020, block -> new BlockLogicSlab(block, BRICKS_MUD));

		STAIRS_BRICKS_MUD = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(1.75f)
			.setResistance(7.0f)
			.addTags(BlockTags.MINEABLE_BY_PICKAXE)
			.setBlockSound(BlockSounds.STONE)
			.setCreativeInventoryPlacement(new CreativeInventoryPlacement.Category(CreativeInventoryCategory.MISCELLANEOUS))
			.build("stairs_bricks_mud", 12021, block -> new BlockLogicStairs(block, BRICKS_MUD));

		DIRT_COARSE = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(0.625f)
			.setResistance(1.0f)
			.addTags(
				BlockTags.MINEABLE_BY_SHOVEL,
				BlockTags.GROWS_FLOWERS,
				BlockTags.GROWS_SUGAR_CANE,
				BlockTags.GROWS_TREES,
				BlockTags.CAVES_CUT_THROUGH
			)
			.setBlockSound(BlockSounds.GRAVEL)
			.setCreativeInventoryPlacement(new CreativeInventoryPlacement.Category(CreativeInventoryCategory.MISCELLANEOUS))
			.build("dirt_coarse", 12022, block -> new BlockLogic(block, Materials.DIRT));

		SAPLING_APPLE = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(0.0f)
			.setBlockSound(BlockSounds.GRASS)
			.addTags(BlockTags.BROKEN_BY_FLUIDS, BlockTags.PLANTABLE_IN_JAR)
			.setCreativeInventoryPlacement(new CreativeInventoryPlacement.Category(CreativeInventoryCategory.MISCELLANEOUS))
			.build("sapling_apple", 12023, BlockLogicSaplingApple::new);

		LEAVES_APPLE_FLOWERING = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(0.2f)
			.setLightOpacity(1)
			.setBlockSound(BlockSounds.GRASS)
			.addTags(BlockTags.MINEABLE_BY_AXE, BlockTags.MINEABLE_BY_HOE, BlockTags.MINEABLE_BY_SWORD, BlockTags.MINEABLE_BY_SHEARS)
			.setCreativeInventoryPlacement(new CreativeInventoryPlacement.Category(CreativeInventoryCategory.MISCELLANEOUS))
			.build("leaves_apple_flowering", 12024, BlockLogicLeavesAppleFlowering::new);
	}
}
