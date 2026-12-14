package pl.pierun.bastionmc.client;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import pl.pierun.bastionmc.BastionMc;
import pl.pierun.bastionmc.State;

@EventBusSubscriber(modid = BastionMc.ID, value = Dist.CLIENT)
public final class ClientGame {
    public static int previewCape;
    public static long previewUntil;

    private ClientGame() {
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        String msg;
        while ((msg = State.MESSAGES.poll()) != null) player.displayClientMessage(Component.literal(msg), false);
    }

    @SubscribeEvent
    public static void commands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("peleryna")
                .executes(c -> {
                    c.getSource().sendSuccess(() -> Component.literal(State.info()), false);
                    return 1;
                })
                .then(Commands.literal("zdejmij").executes(c -> {
                    State.setCape(0);
                    c.getSource().sendSuccess(() -> Component.literal("Peleryna zdjęta."), false);
                    return 1;
                }))
                .then(Commands.literal("podglad").then(Commands.argument("numer", IntegerArgumentType.integer(1)).executes(c -> {
                    previewCape = IntegerArgumentType.getInteger(c, "numer");
                    previewUntil = System.currentTimeMillis() + 10_000;
                    c.getSource().sendSuccess(() -> Component.literal("Podgląd peleryny " + previewCape + " przez 10 sekund."), false);
                    return 1;
                })))
                .then(Commands.literal("odswiez").executes(c -> {
                    Capes.reload();
                    c.getSource().sendSuccess(() -> Component.literal("Wczytano grafiki pelerynek od nowa."), false);
                    return 1;
                }))
                .then(Commands.argument("numer", IntegerArgumentType.integer(1)).executes(c -> {
                    int n = IntegerArgumentType.getInteger(c, "numer");
                    if (State.setCape(n)) {
                        c.getSource().sendSuccess(() -> Component.literal("Założono pelerynę " + n + "."), false);
                        return 1;
                    }
                    c.getSource().sendFailure(Component.literal("Peleryna " + n + " jest jeszcze zablokowana. Masz odblokowane: " + State.capes() + "."));
                    return 0;
                })));
    }
}
