package cool.furry.mc.projectexpansion.gametest;

import com.mojang.authlib.GameProfile;
import moze_intel.projecte.api.proxy.IEMCProxy;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;

import java.util.List;

// what the shared GameTests need that differs between versions
public class Platform {
    public static long emcValue(Item item) {
        return IEMCProxy.INSTANCE.getValue(item);
    }

    // ProjectE maps EMC when the server starts
    public static void prepareEmc(MinecraftServer server) {}

    public static boolean hasAdvancement(MinecraftServer server, ResourceLocation id) {
        return server.getAdvancements().getAdvancement(id) != null;
    }

    // the game test server gives ops a permission level of 0, so it's overridden instead
    public static ServerPlayer newPlayer(ServerLevel level, GameProfile profile, int permissionLevel) {
        return new ServerPlayer(level.getServer(), level, profile) {
            @Override
            protected int getPermissionLevel() {
                return permissionLevel;
            }
        };
    }

    public static boolean hasPlacedFeature(ServerLevel level, ResourceLocation id) {
        return level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.PLACED_FEATURE).containsKey(id);
    }

    public static boolean hasOreModifier(ServerLevel level, ResourceLocation id) {
        return level.registryAccess().registryOrThrow(net.minecraftforge.registries.ForgeRegistries.Keys.BIOME_MODIFIERS).containsKey(id);
    }

    // a source that keeps what it's sent as text, without suppressed output so failures come through too
    public static CommandSourceStack capturing(CommandSourceStack source, List<String> messages) {
        return source.withSource(new CommandSource() {
            @Override
            public void sendSystemMessage(Component component) {
                messages.add(component.getString());
            }

            @Override
            public boolean acceptsSuccess() {
                return true;
            }

            @Override
            public boolean acceptsFailure() {
                return true;
            }

            @Override
            public boolean shouldInformAdmins() {
                return false;
            }
        });
    }
}
