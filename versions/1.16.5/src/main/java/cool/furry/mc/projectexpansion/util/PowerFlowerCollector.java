package cool.furry.mc.projectexpansion.util;

import cool.furry.mc.projectexpansion.Main;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.math.BigInteger;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = Main.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class PowerFlowerCollector {
    // the emc is given right away so it's saved with the player, only syncing it waits so every flower doesn't send its own
    // what's waiting is cleared when the server stops, so a singleplayer world can't sync to the next one opened (#193)
    private static final Set<UUID> toSync = new HashSet<>();
    private static int tick = 0;

    public static boolean add(ServerPlayerEntity player, BigInteger amount) {
        @Nullable IKnowledgeProvider provider = Util.getKnowledgeProvider(player);
        if (provider == null) return false;
        provider.setEmc(provider.getEmc().add(amount));
        toSync.add(player.getUUID());
        return true;
    }

    public static void clear() {
        toSync.clear();
        tick = 0;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        tick++;
        if (tick >= 20) {
            tick = 0;
            for (UUID uuid : toSync) {
                @Nullable ServerPlayerEntity player = Util.getPlayer(uuid);
                if (player == null) continue;
                @Nullable IKnowledgeProvider provider = Util.getKnowledgeProvider(player);
                if (provider != null) provider.syncEmc(player);
            }
            toSync.clear();
        }
    }
}
