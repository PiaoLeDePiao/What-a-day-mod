package dev.chasm.chasm.mixin;

import net.minecraft.world.item.FireworkRocketItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * 让烟花可以在附魔台附魔。
 * 1.21.1 没有 enchantable 数据组件（1.21.2 才加入），可附魔性由
 * Item.getEnchantmentValue 决定——烟花原返回 0，这里改为 1。
 * 附魔台只会列出 supported_items 含烟花的附魔（即 chasm:endless_boost）。
 */
@Mixin(FireworkRocketItem.class)
public class FireworkRocketItemMixin {

    @Overwrite
    public int getEnchantmentValue() {
        return 1;
    }
}
