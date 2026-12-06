package com.rpgmod.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.rpgmod.net.CastSkillPacket;
import com.rpgmod.net.Network;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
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

    public static void init(IEventBus modBus) {
        modBus.addListener(ClientInit::registerKeys);
        MinecraftForge.EVENT_BUS.addListener(ClientInit::onKey);
        // TODO: 쿨타임 HUD는 빌드 성공 후 Forge 52.1.2에 맞는 렌더 이벤트로 추가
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
}
