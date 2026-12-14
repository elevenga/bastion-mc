package pl.pierun.bastionmc;

import java.util.Set;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.neoforge.common.EffectCure;

public class Pamiec extends MobEffect {
    public Pamiec() {
        super(MobEffectCategory.BENEFICIAL, 0x7FB3D5);
    }

    @Override
    public void fillEffectCures(Set<EffectCure> cures, MobEffectInstance instance) {
    }
}
