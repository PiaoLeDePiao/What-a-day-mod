package dev.chasm.chasm.mixin;

import dev.chasm.chasm.client.AdvancementsPager;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.advancements.AdvancementTab;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 原版进度界面分页：选项卡超过一页（20 个）时显示 < > 翻页按钮与页码。
 * NeoForge 21.1.252 尚无此功能（官方分页在更晚版本才加入），此处自行实现。
 */
@Mixin(AdvancementsScreen.class)
public abstract class AdvancementsScreenMixin extends Screen {

    protected AdvancementsScreenMixin(Component title) {
        super(title);
    }

    @Shadow
    private Map<Integer, AdvancementTab> tabs;

    @Inject(method = "init", at = @At("TAIL"))
    private void what_a_day$addPager(CallbackInfo ci) {
        int count = this.tabs.size();
        if (count <= AdvancementsPager.MAX_TABS) {
            AdvancementsPager.active = false;
            return;
        }
        AdvancementsPager.active = true;
        AdvancementsPager.maxPages = (count - 1) / AdvancementsPager.MAX_TABS;
        if (AdvancementsPager.page > AdvancementsPager.maxPages) {
            AdvancementsPager.page = AdvancementsPager.maxPages;
        }
        int guiLeft = (this.width - 252) / 2;
        int guiTop = (this.height - 140) / 2;
        this.addRenderableWidget(Button.builder(Component.literal("<"),
                b -> AdvancementsPager.page = Math.max(AdvancementsPager.page - 1, 0))
            .pos(guiLeft, guiTop - 50).size(20, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal(">"),
                b -> AdvancementsPager.page = Math.min(AdvancementsPager.page + 1, AdvancementsPager.maxPages))
            .pos(guiLeft + 252 - 20, guiTop - 50).size(20, 20).build());
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void what_a_day$renderPage(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (!AdvancementsPager.active) return;
        int guiLeft = (this.width - 252) / 2;
        int guiTop = (this.height - 140) / 2;
        Component page = Component.literal((AdvancementsPager.page + 1) + " / " + (AdvancementsPager.maxPages + 1));
        int w = this.font.width(page);
        graphics.drawString(this.font, page.getVisualOrderText(), guiLeft + 126 - w / 2, guiTop - 44, -1);
    }
}
