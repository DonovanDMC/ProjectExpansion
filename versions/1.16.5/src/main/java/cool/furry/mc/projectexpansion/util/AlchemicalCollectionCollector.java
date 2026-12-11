package cool.furry.mc.projectexpansion.util;

import cool.furry.mc.projectexpansion.config.Config;
import cool.furry.mc.projectexpansion.registries.SoundEvents;
import moze_intel.projecte.api.ItemInfo;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.SoundCategory;

import javax.annotation.Nullable;
import java.math.BigInteger;
import java.util.*;

public class AlchemicalCollectionCollector {
    // the emc & knowledge are given right away so they're saved with the player, only syncing them & the sound wait
    // what's waiting is cleared when the server stops, so a singleplayer world can't sync to the next one opened (#193)
    public static final HashMap<UUID, Collected> saved = new HashMap<>();
    public static final class Collected {
        private final UUID player;
        private final List<ItemInfo> learned;
        private final long lastUpdatedAt;

        public Collected(UUID player, List<ItemInfo> learned, long lastUpdatedAt) {
            this.player = player;
            this.learned = learned;
            this.lastUpdatedAt = lastUpdatedAt;
        }

        public UUID player() {
            return player;
        }

        public List<ItemInfo> learned() {
            return learned;
        }

        public long lastUpdatedAt() {
            return lastUpdatedAt;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            Collected that = (Collected) o;
            return Objects.equals(player, that.player) && Objects.equals(learned, that.learned) && lastUpdatedAt == that.lastUpdatedAt;
        }

        @Override
        public int hashCode() {
            return Objects.hash(player, learned, lastUpdatedAt);
        }

        @Override
        public String toString() {
            return "Collected[player=" + player + ", learned=" + learned + ", lastUpdatedAt=" + lastUpdatedAt + "]";
        }

        public boolean inCooldown() {
            return System.currentTimeMillis() < lastUpdatedAt + 250;
        }

        public void process() {
            @Nullable IKnowledgeProvider provider = Util.getKnowledgeProvider(player);
            @Nullable ServerPlayerEntity serverPlayer = Util.getPlayer(player);
            // nothing's lost if they've left, it was already given to them
            if (provider == null || serverPlayer == null) return;
            for (ItemInfo item : learned) {
                provider.syncKnowledgeChange(serverPlayer, item, true);
            }
            provider.syncEmc(serverPlayer);
            // a client option, which a dedicated server never loads
            if (!Config.client.Spec.isLoaded() || Config.client.alchemicalCollectionSound.get()) {
                serverPlayer.level.playSound(null, serverPlayer.blockPosition(), SoundEvents.ALCHEMICAL_COLLECTION_COLLECT.get(), SoundCategory.BLOCKS, 1.0F, 0.85F);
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
