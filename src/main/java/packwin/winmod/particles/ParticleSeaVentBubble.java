package packwin.winmod.particles;

import net.minecraft.client.render.particle.Particle;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.world.World;
import net.minecraft.core.block.tag.BlockTags;
import net.minecraft.core.world.pos.TilePos;
import packwin.winmod.seavent.TileEntitySeaVent;

public class ParticleSeaVentBubble extends Particle {

	private static final IconCoordinate texture =
		TextureRegistry.getTexture("minecraft:particle/bubble");

	private final World particleWorld;
	private final double maxY;
	private final double riseSpeed;

	public ParticleSeaVentBubble(
		World world, double x, double y, double z,
		double xa, double ya, double za
	) {
		super(world, x, y, z, xa, ya, za);

		this.particleWorld = world;
		this.maxY = Math.floor(y) + TileEntitySeaVent.MAX_HEIGHT;

		this.tex = texture;
		this.rCol = this.gCol = this.bCol = 1.0F;
		this.size = 0.2f + random.nextFloat() * 0.8f;

		this.xd = (random.nextFloat() - 0.5) * 0.02f;

		this.riseSpeed = 0.05 + random.nextFloat() * 0.04;
		this.lifetime = (int) Math.ceil(
			TileEntitySeaVent.MAX_HEIGHT / this.riseSpeed
		) + 20;

		this.yd = this.riseSpeed;
		this.zd = (random.nextFloat() - 0.5) * 0.02f;

		this.gravity = 0;

		this.noPhysics = true;
	}

	@Override
	public void tick() {
		this.yd = this.riseSpeed;

		double nextX = this.x + this.xd;
		double nextY = this.y + this.yd;
		double nextZ = this.z + this.zd;

		TilePos pos = new TilePos(nextX, nextY, nextZ);

		if (nextY >= maxY
			|| !pos.inBounds(particleWorld)
			|| !particleWorld.getBlockType(pos).hasTag(BlockTags.IS_WATER)) {
			this.remove();
			return;
		}

		super.tick();
	}
}
