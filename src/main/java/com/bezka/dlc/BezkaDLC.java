package com.bezka.dlc;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public final class BezkaDLC implements ClientModInitializer {
    public static final BezkaDLC INSTANCE = new BezkaDLC();
    public boolean autoSprint, fullbright, esp, killAura, triggerBot, swingAnimation;
    public boolean onlySwing = true;
    public float auraRange = 3.0f;
    public float swingStrength = 1.0f;
    public float swingSpeed = 1.0f; // GUI slider: 0.5 to 20
    public String swingType = "Swipe";
    private boolean rightShiftDown;
    private final Path cfg = Paths.get("config", "bezkadlc.properties");
    private LivingEntity target;

    @Override public void onInitializeClient() {
        load();
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (!esp || mc.player == null || mc.world == null) return;
            MatrixStack matrices = context.matrixStack();
            if (matrices == null) return;
            Vec3d camera = context.camera().getPos();
            VertexConsumerProvider.Immediate consumers = mc.getBufferBuilders().getEntityVertexConsumers();
            VertexConsumer lines = consumers.getBuffer(RenderLayer.getLines());
            matrices.push();
            matrices.translate(-camera.x, -camera.y, -camera.z);
            for (PlayerEntity other : mc.world.getPlayers()) {
                if (other == mc.player || !other.isAlive() || other.isSpectator()) continue;
                Box box = other.getBoundingBox().expand(0.05);
                VertexRendering.drawBox(matrices, lines, box, 1.0f, 0.25f, 0.65f, 1.0f);
            }
            matrices.pop();
            consumers.draw(RenderLayer.getLines());
        });
    }

    private void tick(MinecraftClient mc) {
        if (mc.getWindow() != null) {
            boolean pressed = GLFW.glfwGetKey(mc.getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
            if (pressed && !rightShiftDown && mc.player != null) {
                if (mc.currentScreen instanceof BezkaScreen) mc.setScreen(null);
                else if (mc.currentScreen == null) mc.setScreen(new BezkaScreen());
            }
            rightShiftDown = pressed;
        }
        if (mc.player == null || mc.world == null) return;
        if (autoSprint && mc.player.forwardSpeed > 0 && !mc.player.isSneaking()) mc.player.setSprinting(true);
        // Newer Minecraft uses SimpleOption for gamma, not the old mutable field.
        if (fullbright) mc.options.getGamma().setValue(1.0);
        target = null;
        if (killAura) {
            double best = auraRange * auraRange;
            for (PlayerEntity player : mc.world.getPlayers()) {
                if (player == mc.player || !player.isAlive() || player.isSpectator()) continue;
                double d = mc.player.squaredDistanceTo(player);
                if (d < best && mc.player.canSee(player)) { best = d; target = player; }
            }
            if (target != null && mc.interactionManager != null) {
                Vec3d from = mc.player.getEyePos();
                Vec3d to = target.getBoundingBox().getCenter();
                Vec3d diff = to.subtract(from);
                float yaw = (float) (Math.toDegrees(Math.atan2(diff.z, diff.x)) - 90.0);
                float pitch = (float) -Math.toDegrees(Math.atan2(diff.y, Math.sqrt(diff.x * diff.x + diff.z * diff.z)));
                mc.player.setYaw(yaw);
                mc.player.setPitch(MathHelper.clamp(pitch, -90f, 90f));
                if (mc.player.getAttackCooldownProgress(0.0f) >= 0.95f) {
                    mc.interactionManager.attackEntity(mc.player, target);
                    mc.player.swingHand(Hand.MAIN_HAND);
                }
            }
        } else if (triggerBot && mc.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult hit
                && hit.getEntity() instanceof PlayerEntity victim && victim != mc.player
                && victim.isAlive() && !victim.isSpectator() && mc.interactionManager != null
                && mc.player.squaredDistanceTo(victim) <= auraRange * auraRange
                && mc.player.getAttackCooldownProgress(0f) >= 0.95f) {
            mc.interactionManager.attackEntity(mc.player, victim);
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }

    public void save() {
        Properties p = new Properties();
        p.setProperty("autoSprint", Boolean.toString(autoSprint));
        p.setProperty("fullbright", Boolean.toString(fullbright));
        p.setProperty("esp", Boolean.toString(esp));
        p.setProperty("killAura", Boolean.toString(killAura));
        p.setProperty("triggerBot", Boolean.toString(triggerBot));
        p.setProperty("swingAnimation", Boolean.toString(swingAnimation));
        p.setProperty("onlySwing", Boolean.toString(onlySwing));
        p.setProperty("auraRange", Float.toString(auraRange));
        p.setProperty("swingStrength", Float.toString(swingStrength));
        p.setProperty("swingSpeed", Float.toString(swingSpeed));
        p.setProperty("swingType", swingType);
        try { Files.createDirectories(cfg.getParent()); try (OutputStream stream = Files.newOutputStream(cfg)) { p.store(stream, "Bezka DLC"); } }
        catch (IOException e) { System.err.println("[Bezka] Save failed: " + e.getMessage()); }
    }
    private void load() {
        if (!Files.isRegularFile(cfg)) return;
        Properties p = new Properties();
        try (InputStream stream = Files.newInputStream(cfg)) {
            p.load(stream);
            autoSprint = Boolean.parseBoolean(p.getProperty("autoSprint", "false"));
            fullbright = Boolean.parseBoolean(p.getProperty("fullbright", "false"));
            esp = Boolean.parseBoolean(p.getProperty("esp", "false"));
            killAura = Boolean.parseBoolean(p.getProperty("killAura", "false"));
            triggerBot = Boolean.parseBoolean(p.getProperty("triggerBot", "false"));
            swingAnimation = Boolean.parseBoolean(p.getProperty("swingAnimation", "false"));
            onlySwing = Boolean.parseBoolean(p.getProperty("onlySwing", "true"));
            auraRange = Float.parseFloat(p.getProperty("auraRange", "3.0"));
            swingStrength = Float.parseFloat(p.getProperty("swingStrength", "1.0"));
            swingSpeed = Float.parseFloat(p.getProperty("swingSpeed", "1.0"));
            swingType = p.getProperty("swingType", "Swipe");
        } catch (Exception e) { System.err.println("[Bezka] Load failed: " + e.getMessage()); }
    }
}
