package packwin.winmod.beacon;

import net.minecraft.client.render.camera.ICamera;
import net.minecraft.client.render.renderer.BlendFactor;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.Shaders;
import net.minecraft.client.render.renderer.State;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import java.util.List;

/** Renders spawn-preview markers as translucent, Lighty-style floor tiles. */
public final class SpawnPreviewRenderer {
	private static final double TILE_INSET = 0.055;
	private static final double SURFACE_OFFSET = 0.006;

	private SpawnPreviewRenderer() {}

	public static void render(ICamera camera, float partialTicks) {
		if (!SpawnPreview.isEnabled()) return;

		List<SpawnPreview.Marker>[] rows = SpawnPreview.getRows();
		boolean hasMarkers = false;
		for (List<SpawnPreview.Marker> row : rows) {
			if (row != null && !row.isEmpty()) {
				hasMarkers = true;
				break;
			}
		}
		if (!hasMarkers) return;

		// Keep the overlay in the normal world depth buffer so it is occluded by
		// walls and blocks. Save/restore the legacy GL state around our draw call.
		GLRenderer.pushFrame();
		GLRenderer.setShader(Shaders.COLOR);
		GLRenderer.enableState(State.BLEND);
		GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA);
		GLRenderer.enableState(State.DEPTH_TEST);
		GLRenderer.disableState(State.CULL_FACE);
		GLRenderer.setDepthMask(false);

		TessellatorGeneral t = GLRenderer.getTessellator();
		t.startDrawingQuads();
		t.setTranslation(-camera.getX(partialTicks), -camera.getY(partialTicks), -camera.getZ(partialTicks));

		for (List<SpawnPreview.Marker> row : rows) {
			if (row == null) continue;

			for (SpawnPreview.Marker marker : row) {
				setColour(t, marker.type());

				double x0 = marker.x() + TILE_INSET;
				double x1 = marker.x() + 1.0 - TILE_INSET;
				double z0 = marker.z() + TILE_INSET;
				double z1 = marker.z() + 1.0 - TILE_INSET;
				double y = marker.y() + marker.lift() + SURFACE_OFFSET;

				t.addVertex(x0, y, z0);
				t.addVertex(x1, y, z0);
				t.addVertex(x1, y, z1);
				t.addVertex(x0, y, z1);
			}
		}

		t.draw();
		t.setTranslation(0.0, 0.0, 0.0);

		GLRenderer.setDepthMask(true);
		GLRenderer.enableState(State.CULL_FACE);
		GLRenderer.disableState(State.BLEND);
		GLRenderer.popFrame();
	}

	private static void setColour(TessellatorGeneral t, SpawnPreview.MarkerType type) {
		switch (type) {
			case PROTECTED -> t.setColor4f(0.18f, 0.82f, 0.35f, 0.42f);
			case SPAWNABLE_NOW -> t.setColor4f(0.92f, 0.16f, 0.14f, 0.42f);
			case NOT_SPAWNABLE_NOW -> t.setColor4f(1.0f, 0.64f, 0.12f, 0.42f);
		}
	}
}
