package cool.furry.mc.projectexpansion.util;

import cool.furry.mc.projectexpansion.config.Config;
import cool.furry.mc.projectexpansion.registries.SoundEvents;
import moze_intel.projecte.api.ItemInfo;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;

import javax.annotation.Nullable;
import java.math.BigInteger;
import java.util.*;

public class AlchemicalCollectionCollector {
    // the emc & knowledge are given right away so they're saved with the player, only syncing them & the sound wait
    // what's waiting is cleared when the server stops, so a singleplayer world can't sync to the next one opened (#193)
    public static final HashMap<UUID, Collected> saved = new HashMap<>();
    public record Collected(UUID player, List<ItemInfo> learned, long lastUpdatedAt) {
        public boolean inCooldown() {
            return System.currentTimeMillis() < lastUpdatedAt + 250;
        }

        public void process() {
            @Nullable IKnowledgeProvider provider = Util.getKnowledgeProvider(player);
            @Nullable ServerPlayer serverPlayer = Util.getPlayer(player);
            // nothing's lost if they've left, it was already given to them
            if (provider == null || serverPlayer == null) return;
            for (ItemInfo item : learned) {
                provider.syncKnowledgeChange(serverPlayer, item, true);
            }
            provider.syncEmc(serverPlayer);
            // a client option, which a dedicated server never loads
            if (!Config.client.Spec.isLoaded() || Config.client.alchemicalCollectionSound.get()) {
                Platform.level(serverPlayer).playSound(null, serverPlayer.blockPosition(), SoundEvents.ALCHEMICAL_COLLECTION_COLLECT.get(), SoundSource.BLOCKS, 1.0F, 0.85F);
            }
        }
    }

    public static void add(UUID player, BigInteger emc, List<ItemInfo> items) {
        @Nullable IKnowledgeProvider provider = Util.getKnowledgeProvider(player);
        if (provider == null) return;
        provider.setEmc(provider.getEmc().add(emc));
        List<ItemInfo> learned = new ArrayList<>();
        @Nullable Collected existing = get(player);
        if (existing != null) learned.addAll(existing.learned());
        for (ItemInfo item : items) {
            if (provider.addKnowledge(item)) learned.add(item);
        }
        saved.put(player, new Collected(player, learned, System.currentTimeMillis()));
    }

    public static @Nullable Collected get(UUID player) {
        return saved.get(player);
    }

    public static void clear() {
        saved.clear();
    }

    public static void process() {
        saved.values().removeIf(collected -> {
            if (collected.inCooldown()) return false;
            collected.process();
            return true;
        });
    }
}
