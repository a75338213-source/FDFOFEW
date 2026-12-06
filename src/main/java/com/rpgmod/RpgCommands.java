package com.rpgmod;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.rpgmod.data.Race;
import com.rpgmod.data.RpgData;
import com.rpgmod.data.Stat;
import com.rpgmod.data.Stats;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import java.util.Arrays;

public final class RpgCommands {
    private RpgCommands() {}

    public static void register(RegisterCommandsEvent e) {
        // 개발/테스트용: /race <종족id>  (OP 전용)
        e.getDispatcher().register(Commands.literal("race")
                .requires(s -> s.hasPermission(2))
                .then(Commands.argument("race", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(
                                Arrays.stream(Race.values()).map(r -> r.id), b))
                        .executes(c -> {
                            ServerPlayer p = c.getSource().getPlayerOrException();
                            Race r = Race.byId(StringArgumentType.getString(c, "race"));
                            if (r == null) {
                                c.getSource().sendFailure(Component.literal("알 수 없는 종족입니다."));
                                return 0;
                            }
                            ServerEvents.setRace(p, r);
                            return 1;
                        })));

        e.getDispatcher().register(Commands.literal("rpg")
                .then(Commands.literal("stats").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    RpgData d = RpgData.of(p);
                    StringBuilder sb = new StringBuilder();
                    sb.append("종족: ").append(d.race() == null ? "없음" : d.race().displayName)
                      .append(" | Lv.").append(d.level())
                      .append(" (").append(d.xp()).append("/").append(d.xpNeeded()).append(")")
                      .append(" | 포인트 ").append(d.points()).append("\n");
                    for (Stat s : Stat.values()) {
                        sb.append(s.displayName).append(": ").append(Stats.total(d, p, s)).append("  ");
                    }
                    c.getSource().sendSuccess(() -> Component.literal(sb.toString()), false);
                    return 1;
                }))
                .then(Commands.literal("effint").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    double v = Stats.total(RpgData.of(p), p, Stat.INT);
                    c.getSource().sendSuccess(() -> Component.literal("유효 지능: " + v), false);
                    return 1;
                }))
                .then(Commands.literal("addxp").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                .executes(c -> {
                                    ServerPlayer p = c.getSource().getPlayerOrException();
                                    ServerEvents.giveXp(p, IntegerArgumentType.getInteger(c, "amount"));
                                    return 1;
                                }))));
    }
}
