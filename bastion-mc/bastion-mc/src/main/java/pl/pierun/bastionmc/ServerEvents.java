package pl.pierun.bastionmc;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public final class ServerEvents {
    private static final Map<UUID, Saved> SAVED = new HashMap<>();
    private static int ticks;

    private record Saved(List<ItemStack> items, int level, float progress, int total) {
    }

    private ServerEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        if (event.isCanceled() || !(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.serverLevel().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) return;
        if (!State.useCharge()) return;
        Inventory inv = player.getInventory();
        List<ItemStack> items = new ArrayList<>();
        for (int i = 0; i < inv.getContainerSize(); i++) items.add(inv.getItem(i).copy());
        SAVED.put(player.getUUID(), new Saved(items, player.experienceLevel, player.experienceProgress, player.totalExperience));
        inv.clearContent();
        player.experienceLevel = 0;
        player.experienceProgress = 0;
        player.totalExperience = 0;
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) return;
        Saved saved = SAVED.remove(event.getOriginal().getUUID());
        if (saved == null) return;
        Player player = event.getEntity();
        Inventory inv = player.getInventory();
        for (int i = 0; i < saved.items().size() && i < inv.getContainerSize(); i++) inv.setItem(i, saved.items().get(i));
        player.experienceLevel = saved.level();
        player.experienceProgress = saved.progress();
        player.totalExperience = saved.total();
        player.displayClientMessage(Component.literal("Pamięć zachowała Twój ekwipunek. Zostało: " + State.charges() + "/" + State.MAX_CHARGES), false);
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        if (++ticks % 40 != 0) return;
        int charges = State.charges();
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            if (!player.isAlive()) continue;
            MobEffectInstance current = player.getEffect(BastionMc.PAMIEC);
            if (charges <= 0) {
                if (current != null) player.removeEffect(BastionMc.PAMIEC);
            } else if (current == null || current.getAmplifier() != charges - 1) {
                if (current != null) player.removeEffect(BastionMc.PAMIEC);
                player.addEffect(new MobEffectInstance(BastionMc.PAMIEC, MobEffectInstance.INFINITE_DURATION, charges - 1, false, false, true));
            }
        }
    }
}
