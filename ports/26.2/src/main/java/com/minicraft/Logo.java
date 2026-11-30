package com.minicraft;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** The Mini Client logo drawn from a 48x48 mask, so it works before any texture is loaded. */
public final class Logo {
	private static java.util.function.Supplier<net.minecraft.world.entity.player.PlayerSkin> skin;

	/** One cached lookup for the player's own skin (re-creating it every frame would refetch it). */
	public static net.minecraft.world.entity.player.PlayerSkin mySkin() {
		net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
		if (skin == null) skin = mc.getSkinManager().createLookup(mc.getGameProfile(), false);
		return skin.get();
	}

	private static net.minecraft.resources.Identifier tex = null;
	private static boolean tried = false;

	/** Loads the 256px logo straight from the mod jar (works even before resource packs load) with smooth filtering. */
	private static net.minecraft.resources.Identifier tex() {
		if (tried) return tex;
		tried = true;
		try (java.io.InputStream in = Logo.class.getResourceAsStream(Season.XMAS ? "/assets/miniclient/logo_xmas.png" : "/assets/miniclient/logo.png")) {
			com.mojang.blaze3d.platform.NativeImage img = com.mojang.blaze3d.platform.NativeImage.read(in);
			net.minecraft.client.renderer.texture.DynamicTexture dt = new net.minecraft.client.renderer.texture.DynamicTexture(() -> "miniclient_logo", img);
			try { dt.getClass().getMethod("setFilter", boolean.class, boolean.class).invoke(dt, true, false); } catch (Throwable ignored) {}
			net.minecraft.resources.Identifier id = net.minecraft.resources.Identifier.fromNamespaceAndPath("miniclient", "logo_dyn");
			net.minecraft.client.Minecraft.getInstance().getTextureManager().register(id, dt);
			tex = id;
		} catch (Throwable e) {
			tex = null;
		}
		return tex;
	}
	private static final int[][] RUNS = {
		{},
		{},
		{9,39},
		{7,12,36,41},
		{6,9,39,42},
		{5,7,41,44},
		{4,6,42,44},
		{3,5,43,45},
		{3,5,43,46},
		{2,4,44,46},
		{2,4,44,46},
		{2,4,45,46},
		{2,3,11,13,35,37,45,47},
		{2,3,10,14,34,38,45,47},
		{2,3,10,15,33,38,45,47},
		{2,3,10,16,32,38,45,47},
		{2,3,10,17,31,38,45,47},
		{2,3,10,18,30,38,45,47},
		{2,3,10,19,29,38,45,47},
		{2,3,10,20,28,38,45,47},
		{2,3,10,14,15,21,27,33,34,38,45,47},
		{2,3,10,14,16,22,26,32,34,38,45,47},
		{2,3,10,14,17,23,25,31,34,38,45,47},
		{2,3,10,14,18,30,34,38,45,47},
		{2,3,10,14,19,29,34,38,45,47},
		{2,3,10,14,20,28,34,38,45,47},
		{2,3,10,14,21,27,34,38,45,47},
		{2,3,10,14,22,26,34,38,45,47},
		{2,3,10,14,34,38,45,47},
		{2,3,10,14,34,38,45,47},
		{2,3,10,14,34,38,45,47},
		{2,3,10,14,34,38,45,47},
		{2,3,10,14,34,38,45,47},
		{2,3,10,14,24,25,34,38,45,47},
		{2,3,23,25,45,47},
		{2,3,22,26,45,47},
		{2,4,21,27,45,47},
		{2,4,21,27,44,46},
		{2,4,44,46},
		{3,5,44,46},
		{3,5,43,45},
		{4,6,42,44},
		{5,7,41,44},
		{5,9,40,43},
		{7,11,37,41},
		{8,40},
		{12,36},
		{}
	};

	public static void draw(GuiGraphicsExtractor g, float cx, float cy, float size, int argb) {
		net.minecraft.resources.Identifier t = tex();
		if (t != null) {
			int sz = Math.round(size);
			g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, t, Math.round(cx - size / 2f), Math.round(cy - size / 2f), 0f, 0f, sz, sz, sz, sz, argb);
			return;
		}
		drawMask(g, cx, cy, size, argb);
	}

	public static void drawMask(GuiGraphicsExtractor g, float cx, float cy, float size, int argb) {
		float c = size / 48f, x0 = cx - size / 2f, y0 = cy - size / 2f;
		for (int y = 0; y < 48; y++) {
			int[] r = RUNS[y];
			int ya = Math.round(y0 + y * c), yb = Math.round(y0 + (y + 1) * c);
			if (yb <= ya) continue;
			for (int i = 0; i < r.length; i += 2)
				g.fill(Math.round(x0 + r[i] * c), ya, Math.round(x0 + r[i + 1] * c), yb, argb);
		}
	}
}
