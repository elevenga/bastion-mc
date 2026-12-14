package pl.pierun.bastionmc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.Items;
import pl.pierun.bastionmc.State;

public class CapeLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    public CapeLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffer, int light, AbstractClientPlayer p, float limbSwing,
                       float limbSwingAmount, float pt, float age, float yaw, float pitch) {
        if (p != Minecraft.getInstance().player || p.isInvisible() || !p.isModelPartShown(PlayerModelPart.CAPE)) return;
        if (p.getSkin().capeTexture() != null || p.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)) return;
        int n = System.currentTimeMillis() < ClientGame.previewUntil ? ClientGame.previewCape : State.cape();
        if (n <= 0) return;
        pose.pushPose();
        pose.translate(0.0F, 0.0F, 0.125F);
        double dx = Mth.lerp(pt, p.xCloakO, p.xCloak) - Mth.lerp(pt, p.xo, p.getX());
        double dy = Mth.lerp(pt, p.yCloakO, p.yCloak) - Mth.lerp(pt, p.yo, p.getY());
        double dz = Mth.lerp(pt, p.zCloakO, p.zCloak) - Mth.lerp(pt, p.zo, p.getZ());
        float body = Mth.rotLerp(pt, p.yBodyRotO, p.yBodyRot);
        double sin = Mth.sin(body * ((float) Math.PI / 180F));
        double cos = -Mth.cos(body * ((float) Math.PI / 180F));
        float up = Mth.clamp((float) dy * 10.0F, -6.0F, 32.0F);
        float back = Mth.clamp((float) (dx * sin + dz * cos) * 100.0F, 0.0F, 150.0F);
        float side = Mth.clamp((float) (dx * cos - dz * sin) * 100.0F, -20.0F, 20.0F);
        float bob = Mth.lerp(pt, p.oBob, p.bob);
        up += Mth.sin(Mth.lerp(pt, p.walkDistO, p.walkDist) * 6.0F) * 32.0F * bob;
        if (p.isCrouching()) up += 25.0F;
        pose.mulPose(Axis.XP.rotationDegrees(6.0F + back / 2.0F + up));
        pose.mulPose(Axis.ZP.rotationDegrees(side / 2.0F));
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - side / 2.0F));
        VertexConsumer vc = buffer.getBuffer(RenderType.entitySolid(Capes.texture(n)));
        getParentModel().renderCloak(pose, vc, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
