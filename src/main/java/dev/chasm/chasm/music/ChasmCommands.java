package dev.chasm.chasm.music;

import dev.chasm.chasm.Chasm;
import java.util.List;
import java.util.Map;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.commands.Commands;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** 服务端命令：/what_a_day adv（进度诊断）、/what_a_day selftest（功能自检）。音乐控制见 ChasmClientCommands。 */
@EventBusSubscriber(modid = Chasm.MODID, bus = EventBusSubscriber.Bus.GAME)
public class ChasmCommands {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("what_a_day")
            .then(Commands.literal("adv").executes(ctx -> {
                int total = 0;
                int tabCount = 0;
                for (AdvancementHolder holder : ctx.getSource().getServer().getAdvancements().getAllAdvancements()) {
                    total++;
                    if (holder.value().display().isPresent())
                        tabCount++;
                }
                Map<ResourceLocation, List<Resource>> files =
                        ctx.getSource().getServer().getResourceManager()
                                .listResourceStacks("advancements", id -> true);
                String msg = "进度诊断：已加载进度 " + total + " 条、带显示选项卡 " + tabCount
                        + " 个；数据包中共有 advancement 文件 " + files.size() + " 个。"
                        + "（文件数明显多于已加载数时，说明有进度文件加载失败，请把日志里以 "
                        + "'Couldn't load advancement' 开头的报错发回来）";
                ctx.getSource().sendSuccess(() -> Component.literal(msg), false);
                return 1;
            }))
            .then(Commands.literal("selftest").executes(ctx -> {
                RegistryAccess ra = ctx.getSource().getServer().registryAccess();
                boolean enchant = ra.registryOrThrow(Registries.ENCHANTMENT)
                        .containsKey(rl("endless_boost"));
                boolean potion = ra.registryOrThrow(Registries.POTION)
                        .containsKey(rl("what_a_day_flight"));
                boolean potionLong = ra.registryOrThrow(Registries.POTION)
                        .containsKey(rl("what_a_day_flight_long"));
                boolean structure = ra.registryOrThrow(Registries.STRUCTURE)
                        .containsKey(rl("sinkhole"));
                boolean structureSet = ra.registryOrThrow(Registries.STRUCTURE_SET)
                        .containsKey(rl("sinkhole"));
                boolean glue = BuiltInRegistries.ITEM
                        .containsKey(ResourceLocation.fromNamespaceAndPath("create", "super_glue"));
                boolean serializer = ra.registryOrThrow(Registries.RECIPE_SERIALIZER)
                        .containsKey(rl("firework_flight"))
                        && ra.registryOrThrow(Registries.RECIPE_SERIALIZER)
                        .containsKey(rl("firework_boost"));
                boolean component = ra.registryOrThrow(Registries.DATA_COMPONENT_TYPE)
                        .containsKey(rl("boost_level"));

                StringBuilder sb = new StringBuilder("What a Day 自检：");
                sb.append("\n 无限推进附魔: ").append(yes(enchant));
                sb.append("\n 飞行药水(30分): ").append(yes(potion));
                sb.append("\n 飞行药水(2小时): ").append(yes(potionLong));
                sb.append("\n 天坑结构: ").append(yes(structure));
                sb.append("\n 天坑结构集: ").append(yes(structureSet));
                sb.append("\n 强力胶物品: ").append(yes(glue));
                sb.append("\n 烟花配方(长效+强化): ").append(yes(serializer));
                sb.append("\n boost_level 组件: ").append(yes(component));
                sb.append("\n （坐骑/胶/酿造需在游戏内实测；附魔书请找图书管理员大师级）");
                ctx.getSource().sendSuccess(() -> Component.literal(sb.toString()), false);
                return 1;
            })));
    }

    private static ResourceLocation rl(String path) {
        return ResourceLocation.fromNamespaceAndPath("what_a_day", path);
    }

    private static String yes(boolean b) {
        return b ? "OK" : "MISSING";
    }
}
