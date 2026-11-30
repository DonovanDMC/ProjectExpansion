package cool.furry.mc.projectexpansion.gametest;

import cool.furry.mc.projectexpansion.Main;
import cool.furry.mc.projectexpansion.capability.CapabilityAlchemicalBookLocations;
import cool.furry.mc.projectexpansion.capability.IAlchemicalBookLocationsProvider;
import cool.furry.mc.projectexpansion.registries.Items;
import cool.furry.mc.projectexpansion.util.OwnerData;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.Objects;

import static cool.furry.mc.projectexpansion.gametest.GameTestUtil.EMPTY;
import static cool.furry.mc.projectexpansion.gametest.GameTestUtil.check;
import static cool.furry.mc.projectexpansion.gametest.GameTestUtil.mockPlayer;

@GameTestHolder(Main.MOD_ID)
@PrefixGameTestTemplate(false)
public class AlchemicalBookGameTests {
    private static ItemStack boundBook(ServerPlayer player) {
        ItemStack stack = new ItemStack(Items.ADVANCED_ALCHEMICAL_BOOK.get());
        new OwnerData(player.getUUID(), player.getScoreboardName()).set(stack);
        return stack;
    }

    private static void addsLocation(ItemStack stack, ServerPlayer player, String name) {
        try {
            IAlchemicalBookLocationsProvider provider = CapabilityAlchemicalBookLocations.from(stack);
            provider.addLocation(player, name);
            check(provider.getLocations().stream().anyMatch(location -> location.name().equals(name)), "The book didn't keep " + name);
        } catch (CapabilityAlchemicalBookLocations.BookError error) {
            throw new IllegalStateException("Couldn't add " + name, error);
        }
    }

    @GameTest(template = EMPTY)
    public static void unboundBookAddsLocation(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper);
        addsLocation(new ItemStack(Items.ADVANCED_ALCHEMICAL_BOOK.get()), player, "home");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void boundBookAddsLocation(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper);
        addsLocation(boundBook(player), player, "home");
        helper.succeed();
    }

    // dying and leaving the end both replace the player, which has to keep its locations (#190)
    @GameTest(template = EMPTY)
    public static void boundBookKeepsLocationsAfterRespawn(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper);
        ItemStack stack = boundBook(player);
        addsLocation(stack, player, "home");
        for (boolean fromEnd : new boolean[]{false, true}) {
            ServerPlayer respawned = player.server.getPlayerList().respawn(player, fromEnd);
            check(respawned != player, "The player wasn't replaced");
            addsLocation(stack, respawned, fromEnd ? "end" : "death");
            check(CapabilityAlchemicalBookLocations.fromPlayer(respawned).getLocations().stream().anyMatch(location -> location.name().equals("home")), "The locations were lost after respawning" + (fromEnd ? " from the end" : ""));
            player = respawned;
        }
        // the test only takes the first player offline
        GameTestUtil.removePlayer(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void boundBookWorksAfterChangingDimension(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper);
        ItemStack stack = boundBook(player);
        addsLocation(stack, player, "home");
        // the same removal and revive as going through a portal
        player.teleportTo(Objects.requireNonNull(player.server.getLevel(Level.NETHER)), 0.5, 100, 0.5, 0, 0);
        check(CapabilityAlchemicalBookLocations.fromPlayer(player).getLocations().stream().anyMatch(location -> location.name().equals("home")), "The locations were lost after changing dimension");
        addsLocation(stack, player, "nether");
        helper.succeed();
    }
}
