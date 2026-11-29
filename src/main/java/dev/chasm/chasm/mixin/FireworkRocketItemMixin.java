package dev.chasm.chasm.mixin;

import net.minecraft.world.item.FireworkRocketItem;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 让烟花可以在附魔台附魔。
 * 1.21.1 没有 enchantable 数据组件（1.21.2 才加入），可附魔性由
 * Item.getEnchantmentValue 决定（官方映射实证 1.21.1 存在）。
 * 该方法声明在 Item 基类（FireworkRocketItem 未覆写），因此对 Item 注入、
 * 运行时用 instanceof 判断，仅对烟花返回 1，其余物品原样放行。
 * 附魔台只会列出 supported_items 含烟花的附魔（what_a_day:endless_boost）。
 */
@Mixin(Item.class)
public class FireworkRocketItemMixin {

    @Inject(method = "getEnchantmentValue", at = @At("HEAD"), cancellable = true)
    private void chasm$fireworkEnchantable(CallbackInfoReturnable<Integer> cir) {
        if ((Object) this instanceof FireworkRocketItem) {
            cir.setReturnValue(1);
        }
    }
}
