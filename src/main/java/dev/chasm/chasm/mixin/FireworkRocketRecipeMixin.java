package dev.chasm.chasm.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.FireworkRocketRecipe;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 原版烟花配方对火药数量没有上限检查（matches 只要求"有纸+有火药"），
 * 4~8 个火药会被它抢单并钳制成 3 级飞行时间。
 * 这里在火药数 > 3 时让原版配方不匹配，交给本模组的 FireworkFlightRecipe（4~8 级）。
 */
@Mixin(FireworkRocketRecipe.class)
public class FireworkRocketRecipeMixin {

    @Inject(method = "matches", at = @At("HEAD"), cancellable = true)
    private void what_a_day$handOverToLongFlight(CraftingInput input, Level level, CallbackInfoReturnable<Boolean> cir) {
        int powder = 0;
        boolean paper = false;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty())
                continue;
            if (stack.is(Items.PAPER)) {
                paper = true;
            } else if (stack.is(Items.GUNPOWDER)) {
                powder++;
            } else {
                return; // 混有其它物品时交给原版逻辑处理
            }
        }
        if (paper && powder > 3)
            cir.setReturnValue(false);
    }
}
