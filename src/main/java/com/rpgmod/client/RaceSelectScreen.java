package com.rpgmod.client;

import com.rpgmod.data.Race;
import com.rpgmod.net.ChooseRacePacket;
import com.rpgmod.net.Network;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class RaceSelectScreen extends Screen {
    // "beast" = 수인 (서버가 고양이/황소 중 무작위 결정)
    private static final String[] IDS = {
            "human", "elf", "goblin", "orc", "beast", "reptilian",
            "dragonkin", "golem", "undead", "ghoul", "enderman", "shulker",
            "werewolf", "high_elf", "imp", "gargoyle", "pan"
    };

    public RaceSelectScreen() {
        super(Component.literal("종족 선택"));
    }

    @Override
    protected void init() {
        int cols = 3, w = 140, h = 20, gap = 6;
        int x0 = (width - (cols * w + (cols - 1) * gap)) / 2;
        int y0 = 50;
        for (int i = 0; i < IDS.length; i++) {
            String id = IDS[i];
            int x = x0 + (i % cols) * (w + gap);
            int y = y0 + (i / cols) * (h + gap);
            Component label, tip;
            if (id.equals("beast")) {
                label = Component.literal("수인 (랜덤)");
                tip = Component.literal("고양이형 또는 황소형 중 하나가 무작위로 결정됩니다.");
            } else {
                Race r = Race.byId(id);
                label = Component.literal(r.displayName);
                tip = Component.literal(r.describe());
            }
            addRenderableWidget(Button.builder(label, b -> {
                Network.sendToServer(new ChooseRacePacket(id));
                onClose();
            }).bounds(x, y, w, h).tooltip(Tooltip.create(tip)).build());
        }
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        g.drawCenteredString(font, "종족을 선택하세요 (한 번 선택하면 영구 유지됩니다)", width / 2, 20, 0xFFFFFF);
    }
}
