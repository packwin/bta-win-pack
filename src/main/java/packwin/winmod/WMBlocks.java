package packwin.winmod;

import net.minecraft.core.block.*;
import net.minecraft.core.block.entity.TileEntityDispatcher;
import net.minecraft.core.block.material.Materials;
import net.minecraft.core.block.tag.BlockTags;
import net.minecraft.core.sound.BlockSounds;
import net.minecraft.core.util.collection.NamespaceID;
import packwin.winmod.beacon.BlockLogicBeacon;
import packwin.winmod.beacon.TileEntityBeacon;
import packwin.winmod.blocks.TileEntityPipe;
import turniplabs.halplibe.helper.BlockBuilder;
import turniplabs.halplibe.helper.creativeInventory.CreativeInventoryCategory;
import turniplabs.halplibe.helper.creativeInventory.CreativeInventoryPlacement;

import packwin.winmod.blocks.BlockLogicCropsCoffee;
import packwin.winmod.blocks.BlockLogicPipe;

public class WMBlocks {

	public static Block<BlockLogicAxisAligned> thatch;
	public static Block<BlockLogicSlab> thatchSlab;
	public static Block<BlockLogicStairs> thatchStairs;

	public static Block<BlockLogicCropsCoffee> coffeeCrop;

	public static Block<BlockLogicPipe> pipe;

	public static Block<BlockLogicBeacon> beacon;

	public static void register() {
//		int startingBlockID = 12000;

		thatch = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(.75f)
			.setResistance(2.0f)
			.addTags(BlockTags.MINEABLE_BY_HOE)
			.setBlockSound(BlockSounds.GRASS)
			.setCreativeInventoryPlacement(new CreativeInventoryPlacement.Category(CreativeInventoryCategory.MISCELLANEOUS))
			.build("thatch", 12000, block -> new BlockLogicAxisAligned(block, Materials.LEAVES));

		thatchSlab = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(.75f)
			.setResistance(2.0f)
			.addTags(BlockTags.MINEABLE_BY_HOE)
			.setBlockSound(BlockSounds.GRASS)
			.setCreativeInventoryPlacement(new CreativeInventoryPlacement.Category(CreativeInventoryCategory.MISCELLANEOUS))
			.build("thatch_slab", 12001, block -> new BlockLogicSlab(block, thatch));

		thatchStairs = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(.75f)
			.setResistance(2.0f)
			.addTags(BlockTags.MINEABLE_BY_HOE)
			.setBlockSound(BlockSounds.GRASS)
			.setCreativeInventoryPlacement(new CreativeInventoryPlacement.Category(CreativeInventoryCategory.MISCELLANEOUS))
			.build("thatch_stairs", 12002, block -> new BlockLogicStairs(block, thatch));

		coffeeCrop = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(0.0f)
			.addTags(BlockTags.BROKEN_BY_FLUIDS)
			.setBlockSound(BlockSounds.GRASS)
			.build("coffee_crop", 12003, BlockLogicCropsCoffee::new);

		TileEntityDispatcher.addMapping(TileEntityPipe.class, NamespaceID.fromPool(WinMod.MOD_ID, "pipe"));
		pipe = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(1.0f)
			.addTags(BlockTags.MINEABLE_BY_PICKAXE)
			.setTileEntity(TileEntityPipe::new)
			.setBlockSound(BlockSounds.METAL)
			.setCreativeInventoryPlacement(new CreativeInventoryPlacement.Category(CreativeInventoryCategory.MISCELLANEOUS))
			.build("pipe", 12004, BlockLogicPipe::new);

		TileEntityDispatcher.addMapping(TileEntityBeacon.class, NamespaceID.fromPool(WinMod.MOD_ID, "beacon"));
		beacon = new BlockBuilder(WinMod.MOD_ID)
			.setHardness(10f)
			.setResistance(250f)
			.setLuminance(15)
			.setBlockSound(BlockSounds.STONE)
			.addTags(BlockTags.MINEABLE_BY_PICKAXE)
			.setCreativeInventoryPlacement(new CreativeInventoryPlacement.Category(CreativeInventoryCategory.MISCELLANEOUS))
			.build("beacon", 12005, block -> new BlockLogicBeacon(block, Materials.STONE));
	}
}
