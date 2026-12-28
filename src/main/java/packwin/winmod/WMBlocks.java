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

	public static void register() {
//		int startingBlockID = 12000;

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
			.setHardness(1.0f)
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
	}
}
