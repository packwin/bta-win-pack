package packwin.winmod.particles;

import net.minecraft.client.render.particle.Particle;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.world.World;

public class ParticleBeaconSplash extends Particle {
	private static final IconCoordinate[] FRAMES = {
		TextureRegistry.getTexture("winmod:particle/beacon_splash_0"),
		TextureRegistry.getTexture("winmod:particle/beacon_splash_1"),
		TextureRegistry.getTexture("winmod:particle/beacon_splash_2"),
		TextureRegistry.getTexture("winmod:particle/beacon_splash_3")
	};

	public ParticleBeaconSplash(World world, double x, double y, double z, double xa, double ya, double za) {
		super(world, x, y, z, xa, ya, za);
		this.tex = FRAMES[0];
		this.rCol = this.gCol = this.bCol = 1.0F; // tint
		this.size = 0.8f + random.nextFloat() * 0.4f;
		this.lifetime = 30 + random.nextInt(10);

		this.xd = 0.0 + (random.nextFloat() - 0.5) * 0.04f;	// sideways (x) speed
		this.yd = 0.05 + random.nextFloat() * 0.04f;			// upward speed
		this.zd = 0.0 + (random.nextFloat() - 0.5) * 0.04f;	// sideways (z) speed
		this.gravity = 0.5f + random.nextFloat() * 0.1f;
	}

	@Override
	public void tick() {
		int frame = Math.min(age * FRAMES.length / lifetime, FRAMES.length - 1);
		this.tex = FRAMES[frame];
		super.tick();
	}
}
