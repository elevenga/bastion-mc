package pl.pierun.bastionmc;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(BastionMc.ID)
public class BastionMc {
    public static final String ID = "bastionmc";
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, ID);
    public static final DeferredHolder<MobEffect, MobEffect> PAMIEC = EFFECTS.register("pamiec", Pamiec::new);

    public BastionMc(IEventBus bus) {
        EFFECTS.register(bus);
        NeoForge.EVENT_BUS.register(ServerEvents.class);
        State.start();
    }
}
