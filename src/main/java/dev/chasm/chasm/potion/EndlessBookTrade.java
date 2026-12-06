package dev.chasm.chasm.potion;

import dev.chasm.chasm.Chasm;
import java.util.ArrayList;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

/**
 * 图书管理员（大师级）出售「无限推进」附魔书：
 * 绿宝石 x5~10 + 书 -> 无限推进附魔书，确保附魔一定有稳定获取途径。
 */
@EventBusSubscriber(modid = Chasm.MODID, bus = EventBusSubscriber.Bus.GAME)
public class EndlessBookTrade {

    public static final ResourceKey<Enchantment> ENDLESS_KEY = ResourceKey.create(
        Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath("what_a_day", "endless_boost"));

    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() != VillagerProfession.LIBRARIAN) return;
        RegistryAccess access = event.getRegistryAccess();
        Holder<Enchantment> endless;
        try {
            endless = access.registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(ENDLESS_KEY);
        } catch (Exception e) {
            return; // 附魔注册失败时静默跳过交易
        }

        event.getTrades().computeIfAbsent(5, k -> new ArrayList<>()).add(new VillagerTrades.ItemListing() {
            @Override
            public MerchantOffer getOffer(Entity trader, RandomSource random) {
                int cost = 5 + random.nextInt(6);
                ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
                book.enchant(endless, 1);
                return new MerchantOffer(
                    new ItemCost(Items.EMERALD, cost),
                    Optional.of(new ItemCost(Items.BOOK, 1)),
                    book,
                    12,
                    30,
                    1.0F
                );
            }
        });
    }
}
