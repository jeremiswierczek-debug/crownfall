package com.crownfall.client.hud;

import com.crownfall.Crownfall;
import com.crownfall.entity.boss.CrownfallBoss;
import com.crownfall.registry.ModSounds;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

import java.util.HashSet;
import java.util.Set;

/**
 * Crownfall's boss HUD: an ornate health bar with a trailing damage segment and phase markers,
 * plus a cinematic title card the first time you see a boss.
 */
public final class BossHud {
    private static final ResourceLocation FRAME = Crownfall.id("textures/gui/boss_bar_frame.png");
    private static final ResourceLocation FILL = Crownfall.id("textures/gui/boss_bar_fill.png");
    private static final ResourceLocation FLOURISH = Crownfall.id("textures/gui/intro_flourish.png");
    private static final int FRAME_W = 216, FRAME_H = 18, FILL_W = 200, FILL_H = 6, FILL_X = 8, FILL_Y = 6;
    private static final int INTRO_TICKS = 120;
    private static final double RANGE = 96.0;

    private static CrownfallBoss tracked;
    private static float shown = 1.0f;
    private static float trail = 1.0f;
    private static float lastFraction = 1.0f;
    private static int trailDelay;
    private static float barAlpha;
    private static int ticks;
    private static final Set<Integer> introduced = new HashSet<>();

    private static int introStart = -10000;
    private static Component introName = Component.empty();
    private static Component introEpithet = Component.empty();
    private static int introColor = 0xFFFFFF;

    private BossHud() {}

    public static void tick(Minecraft mc) {
        ticks++;
        if (mc.level == null || mc.player == null) {
            tracked = null;
            introduced.clear();
            barAlpha = 0;
            return;
        }
        CrownfallBoss best = null;
        double bestDist = RANGE * RANGE;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e instanceof CrownfallBoss boss && !boss.isRemoved()) {
                double d = boss.distanceToSqr(mc.player);
                if (d < bestDist) {
                    bestDist = d;
                    best = boss;
                }
            }
        }
        if (best == null) {
            tracked = null;
            barAlpha = Math.max(0.0f, barAlpha - 0.08f);
            return;
        }
        float fraction = Mth.clamp(best.getHealth() / best.getMaxHealth(), 0.0f, 1.0f);
        if (best != tracked) {
            tracked = best;
            shown = trail = lastFraction = fraction;
            if (introduced.add(best.getId())) {
                introStart = ticks;
                introName = best.getDisplayName();
                introEpithet = best.getEpithet();
                introColor = best.getThemeColor();
                mc.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.BOSS_INTRO, 1.0f));
            }
        }
        if (fraction < lastFraction - 1.0E-4f) trailDelay = 16;
        lastFraction = fraction;
        shown += (fraction - shown) * 0.3f;
        if (trailDelay > 0) {
            trailDelay--;
        } else if (trail > fraction) {
            trail = Math.max(fraction, trail - 0.008f);
        }
        if (fraction > trail) trail = fraction;
        barAlpha = Math.min(1.0f, barAlpha + 0.06f);
    }

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.level == null) return;
        float pt = delta.getGameTimeDeltaPartialTick(true);
        renderIntro(g, mc, pt);
        if (tracked != null && barAlpha > 0.02f) renderBar(g, mc, tracked, pt);
    }

    // ---- health bar ------------------------------------------------------------------------------------------------
    private static void renderBar(GuiGraphics g, Minecraft mc, CrownfallBoss boss, float pt) {
        Font font = mc.font;
        float introT = ticks - introStart + pt;
        float alpha = barAlpha * (introT < INTRO_TICKS - 30 ? 0.0f : Mth.clamp((introT - (INTRO_TICKS - 30)) / 20.0f, 0.0f, 1.0f));
        if (alpha <= 0.02f) return;
        int w = g.guiWidth();
        int x = (w - FRAME_W) / 2;
        int y = 14;
        int theme = boss.getThemeColor();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        // dark backing behind the fill
        g.fill(x + FILL_X, y + FILL_Y, x + FILL_X + FILL_W, y + FILL_Y + FILL_H, argb(alpha * 0.85f, 0x0E0A16));

        // trailing damage segment
        int trailW = Math.round(FILL_W * trail);
        int shownW = Math.round(FILL_W * shown);
        if (trailW > shownW) {
            g.fill(x + FILL_X + shownW, y + FILL_Y, x + FILL_X + trailW, y + FILL_Y + FILL_H, argb(alpha, 0xFFE9B0));
        }
        // main fill, tinted with the boss colour
        if (shownW > 0) {
            float r = ((theme >> 16) & 0xFF) / 255f, gg = ((theme >> 8) & 0xFF) / 255f, b = (theme & 0xFF) / 255f;
            float flash = boss.isShielded() ? 0.35f + 0.35f * Mth.sin((ticks + pt) * 0.5f) : 0.0f;
            RenderSystem.setShaderColor(Math.min(1, r + flash), Math.min(1, gg + flash), Math.min(1, b + flash), alpha);
            g.blit(FILL, x + FILL_X, y + FILL_Y, 0, 0, shownW, FILL_H, FILL_W, FILL_H);
            RenderSystem.setShaderColor(1, 1, 1, 1);
        }
        // phase dividers
        int phases = boss.getMaxPhase();
        for (int p = 1; p < phases; p++) {
            float threshold = thresholdFor(boss, p + 1);
            int px = x + FILL_X + Math.round(FILL_W * threshold);
            g.fill(px, y + FILL_Y - 1, px + 1, y + FILL_Y + FILL_H + 1, argb(alpha * 0.9f, 0x000000));
        }
        // ornate frame on top
        RenderSystem.setShaderColor(1, 1, 1, alpha);
        g.blit(FRAME, x, y, 0, 0, FRAME_W, FRAME_H, FRAME_W, FRAME_H);
        RenderSystem.setShaderColor(1, 1, 1, 1);

        // name above the bar
        Component name = boss.getDisplayName();
        int nameW = font.width(name);
        int textAlpha = (int) (alpha * 255);
        if (textAlpha > 8) {
            g.drawString(font, name, (w - nameW) / 2, y - 10, (textAlpha << 24) | brighten(theme), true);
            // phase pips under the bar
            StringBuilder pips = new StringBuilder();
            for (int p = 1; p <= phases; p++) pips.append(p <= boss.getPhase() ? "\u25C6" : "\u25C7").append(p < phases ? " " : "");
            Component pipText = Component.literal(pips.toString());
            g.drawString(font, pipText, (w - font.width(pipText)) / 2, y + FRAME_H + 1, (textAlpha << 24) | theme, true);
            if (boss.isShielded()) {
                Component shield = Component.translatable("hud.crownfall.shielded").withStyle(ChatFormatting.ITALIC);
                g.drawString(font, shield, (w - font.width(shield)) / 2, y + FRAME_H + 11, (textAlpha << 24) | 0xE0E0FF, true);
            }
        }
        RenderSystem.disableBlend();
    }

    private static float thresholdFor(CrownfallBoss boss, int phase) {
        for (int i = 100; i >= 0; i--) {
            if (boss.phaseForHealth(i / 100.0f) >= phase) return i / 100.0f;
        }
        return 0.0f;
    }

    // ---- intro title card --------------------------------------------------------------------------------------------
    private static void renderIntro(GuiGraphics g, Minecraft mc, float pt) {
        float t = ticks - introStart + pt;
        if (t < 0 || t > INTRO_TICKS) return;
        Font font = mc.font;
        int w = g.guiWidth();
        int h = g.guiHeight();
        float in = Mth.clamp(t / 14.0f, 0.0f, 1.0f);
        float out = Mth.clamp((INTRO_TICKS - t) / 22.0f, 0.0f, 1.0f);
        float alpha = Math.min(in, out);
        float ease = 1.0f - (1.0f - in) * (1.0f - in);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        // cinematic letterbox bars
        int bar = Math.round(h * 0.11f * ease * out);
        g.fill(0, 0, w, bar, argb(0.85f, 0x050308));
        g.fill(0, h - bar, w, h, argb(0.85f, 0x050308));

        int cy = Math.round(h * 0.34f);
        // soft dark band behind the text
        g.fillGradient(0, cy - 34, w, cy, argb(0.0f, 0), argb(alpha * 0.55f, 0x0B0712));
        g.fillGradient(0, cy, w, cy + 40, argb(alpha * 0.55f, 0x0B0712), argb(0.0f, 0));

        int textAlpha = (int) (alpha * 255);
        if (textAlpha > 8) {
            Component above = Component.translatable("hud.crownfall.boss_awakens");
            float spread = 1.0f + (1.0f - ease) * 0.6f;
            drawScaled(g, font, above, w / 2.0f, cy - 30, 0.9f * spread, (textAlpha << 24) | 0xBFB3D6);

            float nameScale = 3.0f - (1.0f - ease) * 0.6f;
            drawScaled(g, font, introName, w / 2.0f, cy - 16, nameScale, (textAlpha << 24) | brighten(introColor));

            // flourish lines growing out from the centre
            float grow = Mth.clamp((t - 6) / 24.0f, 0.0f, 1.0f);
            int lineW = Math.round(130 * (1.0f - (1.0f - grow) * (1.0f - grow)));
            int lineColor = argb(alpha, introColor);
            g.fill(w / 2 - 8 - lineW, cy + 13, w / 2 - 8, cy + 14, lineColor);
            g.fill(w / 2 + 8, cy + 13, w / 2 + 8 + lineW, cy + 14, lineColor);
            RenderSystem.setShaderColor(1, 1, 1, alpha);
            g.blit(FLOURISH, w / 2 - 8, cy + 6, 0, 0, 16, 16, 16, 16);
            RenderSystem.setShaderColor(1, 1, 1, 1);

            drawScaled(g, font, introEpithet, w / 2.0f, cy + 22, 1.4f, (textAlpha << 24) | 0xE6DDF5);
        }
        RenderSystem.disableBlend();
    }

    private static void drawScaled(GuiGraphics g, Font font, Component text, float cx, float y, float scale, int color) {
        g.pose().pushPose();
        g.pose().translate(cx, y, 0);
        g.pose().scale(scale, scale, 1.0f);
        g.drawString(font, text, -font.width(text) / 2, 0, color, true);
        g.pose().popPose();
    }

    private static int argb(float alpha, int rgb) {
        return (Mth.clamp((int) (alpha * 255), 0, 255) << 24) | (rgb & 0xFFFFFF);
    }

    private static int brighten(int rgb) {
        int r = Math.min(255, ((rgb >> 16) & 0xFF) + 40);
        int g = Math.min(255, ((rgb >> 8) & 0xFF) + 40);
        int b = Math.min(255, (rgb & 0xFF) + 40);
        return (r << 16) | (g << 8) | b;
    }
}
