package com.example.markettracker.mixin;

import com.example.markettracker.Config;
import com.example.markettracker.MarketMath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class ContainerScreenMixin {
    // 26.x renamed renderSlot -> extractSlot and GuiGraphics -> GuiGraphicsExtractor.
    @Inject(method = "extractSlot", at = @At("TAIL"))
    private void markettracker$border(GuiGraphicsExtractor g, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
        if (slot.container instanceof Inventory) return;
        if (slot.getItem().isEmpty()) return;

        Double pct = MarketMath.flipProfitPct(slot.getItem());
        if (pct == null) return;

        int color;
        if (pct >= Config.GOOD_PROFIT_PCT) color = 0xFF33FF33;          // green: good flip
        else if (pct >= Config.GOOD_PROFIT_PCT / 2) color = 0xFFFFDD33; // yellow: okay
        else return;

        int x = slot.x, y = slot.y;
        g.fill(x, y, x + 16, y + 1, color);
        g.fill(x, y + 15, x + 16, y + 16, color);
        g.fill(x, y, x + 1, y + 16, color);
        g.fill(x + 15, y, x + 16, y + 16, color);
    }
}
