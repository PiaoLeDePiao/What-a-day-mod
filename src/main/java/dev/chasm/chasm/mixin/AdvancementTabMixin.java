package dev.chasm.chasm.mixin;

import dev.chasm.chasm.client.AdvancementsPager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.advancements.AdvancementTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 非当前页的选项卡：不渲染、不响应点击。
 */
@Mixin(AdvancementTab.class)
public abstract class AdvancementTabMixin {

    @Inject(method = "drawTab", at = @At("HEAD"), cancellable = true)
    private void what_a_day$skipDrawTab(GuiGraphics graphics, int x, int y, boolean selected, CallbackInfo ci) {
        if (AdvancementsPager.active && pageOf() != AdvancementsPager.page) ci.cancel();
    }

    @Inject(method = "drawIcon", at = @At("HEAD"), cancellable = true)
    private void what_a_day$skipDrawIcon(GuiGraphics graphics, int x, int y, CallbackInfo ci) {
        if (AdvancementsPager.active && pageOf() != AdvancementsPager.page) ci.cancel();
    }

    @Inject(method = "isMouseOver", at = @At("HEAD"), cancellable = true)
    private void what_a_day$skipMouseOver(int mx, int my, double sx, double sy, CallbackInfoReturnable<Boolean> cir) {
        if (AdvancementsPager.active && pageOf() != AdvancementsPager.page) cir.setReturnValue(false);
    }

    private int pageOf() {
        return ((AdvancementTab) (Object) this).getIndex() / AdvancementsPager.MAX_TABS;
    }
}
