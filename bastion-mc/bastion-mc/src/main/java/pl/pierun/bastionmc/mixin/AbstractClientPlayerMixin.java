package pl.pierun.bastionmc.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.pierun.bastionmc.client.Capes;

@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {
    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void bastionmc$cape(CallbackInfoReturnable<PlayerSkin> cir) {
        if ((Object) this != Minecraft.getInstance().player || !RenderSystem.isOnRenderThread()) return;
        int n = Capes.current();
        if (n <= 0) return;
        PlayerSkin s = cir.getReturnValue();
        ResourceLocation tex = Capes.texture(n);
        cir.setReturnValue(new PlayerSkin(s.texture(), s.textureUrl(), tex, s.elytraTexture(), s.model(), s.secure()));
    }
}
