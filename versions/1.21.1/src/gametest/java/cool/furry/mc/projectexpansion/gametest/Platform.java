package cool.furry.mc.projectexpansion.gametest;

import moze_intel.projecte.api.proxy.IEMCProxy;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;

import java.util.List;

// kept in line with the Forge versions' Platform, so the tests stay the same
public class Platform {
    public static long emcValue(Item item) {
        return IEMCProxy.INSTANCE.getValue(item);
    }

    // ProjectE maps EMC when datapacks are synced, which normally happens when the first player joins
    public static void prepareEmc(MinecraftServer server) {
        NeoForge.EVENT_BUS.post(new OnDatapackSyncEvent(server.getPlayerList(), null));
    }

    public static boolean hasAdvancement(MinecraftServer server, ResourceLocation id) {
        return server.getAdvancements().get(id) != null;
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
