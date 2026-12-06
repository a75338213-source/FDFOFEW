package com.rpgmod.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.rpgmod.data.Race;
import com.rpgmod.net.CastSkillPacket;
import com.rpgmod.net.Network;
import com.rpgmod.skill.Skill;
import com.rpgmod.skill.SkillRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderGuiLayerEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import org.lwjgl.glfw.GLFW;

public final class ClientInit {
    private ClientInit() {}

    public static final String CATEGORY = "key.categories.rpgmod";
    public static final KeyMapping[] SKILL_KEYS = {
            new KeyMapping("key.rpgmod.skill1", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, CATEGORY),
            new KeyMapping("key.rpgmod.skill2", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, CATEGORY)
    };
    public static final KeyMapping RPG_MENU =
            new KeyMapping("key.rpgmod.rpg_menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY);

    private static long lastHudNanos = 0;

    public static void init(IEventBus modBus) {
        modBus.addListener(ClientInit::registerKeys);
        MinecraftForge.EVENT_BUS.addListener(ClientInit::onKey);
        MinecraftForge.EVENT_BUS.addListener(ClientInit::onRenderGui);
    }

    private static void registerKeys(RegisterKeyMappingsEvent e) {
        for (KeyMapping k : SKILL_KEYS) e.register(k);
        e.register(RPG_MENU);
    }

    private static void onKey(InputEvent.Key e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null || e.getAction() != GLFW.GLFW_PRESS) return;

        for (int i = 0; i < SKILL_KEYS.length; i++) {
            if (SKILL_KEYS[i].matches(e.getKey(), e.getScanCode())) {
                Network.sendToServer(new CastSkillPacket(i));
                return;
            }
        }
        if (RPG_MENU.matches(e.getKey(), e.getScanCode())) {
            if (ClientData.data().race() == null) mc.setScreen(new RaceSelectScreen());
            else mc.setScreen(new RpgScreen());
        }
    }

    /** 스킬 쿨타임 HUD (레이어 이벤트가 여러 번 오므로 프레임당 한 번만 그림) */
    private static void onRenderGui(RenderGuiLayerEvent.Post e) {
        long nowNanos = System.nanoTime();
        if (nowNanos - lastHudNanos < 2_000_000L) return;
        lastHudNanos = nowNanos;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui) return;
        Race race = ClientData.data().race();
        if (race == null) return;

        GuiGraphics g = e.getGuiGraphics();
        int x = 10;
        int y = mc.getWindow().getGuiScaledHeight() - 50;
        long now = mc.level.getGameTime();

        for (int slot = 0; slot < SkillRegistry.SLOTS; slot++) {
            Skill s = SkillRegistry.get(race, slot);
            if (s == null) continue;
            long remain = ClientData.cdEnd[slot] - now;
            String key = SKILL_KEYS[slot].getTranslatedKeyMessage().getString();
            boolean ready = remain <= 0;
            String text = "[" + key + "] " + s.name() + (ready ? "  준비됨" : String.format("  %.1fs", remain / 20.0));
            g.drawString(mc.font, text, x, y, ready ? 0x55FF55 : 0xFF5555);
            if (!ready && ClientData.cdTotal[slot] > 0) {
                int w = 80;
                int fill = (int) (w * (1.0 - (double) remain / ClientData.cdTotal[slot]));
                g.fill(x, y + 10, x + w, y + 12, 0xFF333333);
                g.fill(x, y + 10, x + fill, y + 12, 0xFFFFAA00);
            }
            y -= 16;
        }
    }
}
