package com.rpgmod.client;

import com.rpgmod.data.RpgData;
import com.rpgmod.data.Stat;
import com.rpgmod.data.Stats;
import com.rpgmod.net.AllocateStatPacket;
import com.rpgmod.net.Network;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class RpgScreen extends Screen {
    private int seenVersion = -1;

    public RpgScreen() {
        super(Component.literal("RPG 정보"));
    }

    @Override
    protected void init() {
        seenVersion = ClientData.version;
        RpgData d = ClientData.data();
        int x = width / 2 + 60;
        int y = 80;
        for (Stat s : Stat.values()) {
            Button b = Button.builder(Component.literal("+"), btn ->
                    Network.sendToServer(new AllocateStatPacket(s.ordinal())))
                    .bounds(x, y - 2, 20, 16).build();
            b.active = d.points() > 0;
            addRenderableWidget(b);
            y += 22;
        }
    }

    @Override
    public void tick() {
        if (seenVersion != ClientData.version) rebuildWidgets();
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        RpgData d = ClientData.data();
        Minecraft mc = Minecraft.getInstance();
        int x = width / 2 - 100;
        g.drawCenteredString(font, "RPG 정보", width / 2, 20, 0xFFFFFF);
        g.drawString(font, "종족: " + (d.race() == null ? "없음" : d.race().displayName), x, 38, 0xFFFFFF);
        g.drawString(font, "레벨 " + d.level() + "   경험치 " + d.xp() + " / " + d.xpNeeded(), x, 50, 0xFFFF55);
        g.drawString(font, "남은 스탯 포인트: " + d.points(), x, 62, 0x55FF55);

        int y = 80;
        for (Stat s : Stat.values()) {
            double total = Stats.total(d, mc.player, s);
            int race = d.race() == null ? 0 : d.race().bonus(s);
            g.drawString(font, s.displayName + ": " + trim(total) + "  (투자 " + d.alloc(s) + ", 종족 " + race + ")", x, y, 0xFFFFFF);
            y += 22;
        }
    }

    private static String trim(double v) {
        return v == Math.floor(v) ? String.valueOf((long) v) : String.format("%.2f", v);
    }
}
