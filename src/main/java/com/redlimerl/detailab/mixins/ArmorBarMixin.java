package com.redlimerl.detailab.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.redlimerl.detailab.render.ArmorBarRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public class ArmorBarMixin {

    @Inject(method = "extractArmor", at = @At("RETURN"))
    private static void renderArmorOverlay(GuiGraphicsExtractor context, Player player, int i, int j, int k, int x, CallbackInfo ci) {
        ArmorBarRenderer.INSTANCE.render(context, player);
    }

    @WrapOperation(method = "extractArmor", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getArmorValue()I"))
    private static int injected(Player playerEntity, Operation<Integer> operation) {
        return 0;
    }
}
