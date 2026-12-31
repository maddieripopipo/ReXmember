package dev.rexmember;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.List;

public final class Highlighter {
    private static List<Box> boxes = List.of();
    private static String dim = "";
    private static int ticks;
    private static Text deferred; // actionbar is hidden behind screens, so repeat it on close

    public static void show(MinecraftClient client, List<Memory.Entry> entries, Text message) {
        boxes = entries.stream().map(e -> new Box(e.pos()).union(new Box(e.other()))).toList();
        dim = client.world.getRegistryKey().getValue().toString();
        ticks = ReXmemberClient.config.highlightSeconds * 20;
        client.player.sendMessage(message, true);
        deferred = client.currentScreen != null ? message : null;
    }

    public static void clear() {
        boxes = List.of();
        deferred = null;
        ticks = 0;
    }

    public static void tick(MinecraftClient client) {
        if (client.player == null || client.isPaused()) return;
        if (client.currentScreen == null && deferred != null) {
            client.player.sendMessage(deferred, true);
            deferred = null;
        }
        if (ticks > 0 && (client.currentScreen == null || !ReXmemberClient.config.pauseTimerInScreens)) ticks--;
    }

    public static void render(WorldRenderContext ctx) {
        if (ticks <= 0 || boxes.isEmpty()
                || !ctx.world().getRegistryKey().getValue().toString().equals(dim)) return;

        int rgb = ReXmemberClient.config.rgb();
        float r = (rgb >> 16 & 255) / 255f, g = (rgb >> 8 & 255) / 255f, b = (rgb & 255) / 255f;
        float fade = Math.min(1f, ticks / (float) Math.max(1, ReXmemberClient.config.fadeSeconds * 20));
        float pulse = 0.75f + 0.25f * (float) Math.sin(System.currentTimeMillis() / 200.0);

        MatrixStack matrices = ctx.matrixStack();
        Vec3d cam = ctx.camera().getPos();
        float fogStart = RenderSystem.getShaderFogStart();
        RenderSystem.setShaderFogStart(Float.MAX_VALUE);
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getRenderTypeLinesProgram);
        RenderSystem.lineWidth(3f);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(VertexFormat.DrawMode.LINES, VertexFormats.LINES);
        for (Box box : boxes) {
            Box local = box.offset(-cam.x, -cam.y, -cam.z);
            WorldRenderer.drawBox(matrices, buffer, local.expand(0.01), r, g, b, fade);
            WorldRenderer.drawBox(matrices, buffer, local.expand(0.06), r, g, b, 0.35f * fade * pulse); // halo
        }
        tessellator.draw();

        RenderSystem.lineWidth(1f);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.setShaderFogStart(fogStart);
    }
}
