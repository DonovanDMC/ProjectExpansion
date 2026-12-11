package cool.furry.mc.projectexpansion.gametest;

import cool.furry.mc.projectexpansion.Main;
import cool.furry.mc.projectexpansion.block.entity.BlockEntityEMCLink;
import cool.furry.mc.projectexpansion.block.entity.BlockEntityTransmutationInterface;
import cool.furry.mc.projectexpansion.net.packets.to_server.PacketToggleEmcLock;
import cool.furry.mc.projectexpansion.registries.Blocks;
import cool.furry.mc.projectexpansion.registries.Enchantments;
import cool.furry.mc.projectexpansion.util.EmcLock;
import cool.furry.mc.projectexpansion.util.Matter;
import moze_intel.projecte.api.ItemInfo;
import moze_intel.projecte.api.capabilities.PECapabilities;
import moze_intel.projecte.api.capabilities.block_entity.IEmcStorage;
import moze_intel.projecte.api.proxy.IEMCProxy;
import moze_intel.projecte.gameObjs.registries.PEDataComponentTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

import java.math.BigInteger;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import static cool.furry.mc.projectexpansion.gametest.GameTestUtil.EMPTY;
import static cool.furry.mc.projectexpansion.gametest.GameTestUtil.blockEntity;
import static cool.furry.mc.projectexpansion.gametest.GameTestUtil.check;
import static cool.furry.mc.projectexpansion.gametest.GameTestUtil.emc;
import static cool.furry.mc.projectexpansion.gametest.GameTestUtil.knowledge;
import static cool.furry.mc.projectexpansion.gametest.GameTestUtil.mockPlayer;
import static cool.furry.mc.projectexpansion.gametest.GameTestUtil.payloadContext;
import static cool.furry.mc.projectexpansion.gametest.GameTestUtil.removePlayer;

// the emc link & transmutation interface, which both trade with their owner's transmutation
// in the emc batch, as only items with emc can go through them
@GameTestHolder(Main.MOD_ID)
@PrefixGameTestTemplate(false)
public class TransmutationGameTests {
    private static final BlockPos POS = new BlockPos(1, 1, 1);

    private static IItemHandler items(GameTestHelper helper) {
        return Objects.requireNonNull(helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(POS), null), "No item handler at " + POS);
    }

    // placing it like a player would sets the owner & the per second limits
    private static BlockEntityEMCLink link(GameTestHelper helper, Matter matter, ServerPlayer owner) {
        helper.setBlock(POS, Objects.requireNonNull(matter.getEMCLink()));
        BlockEntityEMCLink link = blockEntity(helper, POS, BlockEntityEMCLink.class);
        link.handlePlace(owner, ItemStack.EMPTY);
        return link;
    }

    private static BlockEntityTransmutationInterface transmutationInterface(GameTestHelper helper, ServerPlayer owner) {
        helper.setBlock(POS, Blocks.TRANSMUTATION_INTERFACE.get());
        BlockEntityTransmutationInterface be = blockEntity(helper, POS, BlockEntityTransmutationInterface.class);
        be.handlePlace(owner, ItemStack.EMPTY);
        return be;
    }

    private static long sellValue(Item item) {
        return IEMCProxy.INSTANCE.getSellValue(new ItemStack(item));
    }

    // the nbt filter turns away anything projecte wouldn't keep, like a custom name
    private static ItemStack named(Item item, int count) {
        ItemStack stack = new ItemStack(item, count);
        stack.set(DataComponents.CUSTOM_NAME, Component.literal("Named"));
        ItemInfo info = ItemInfo.fromStack(stack);
        check(!IEMCProxy.INSTANCE.getPersistentInfo(info).equals(info), "ProjectE keeps custom names, so they can't be used to test the filter");
        return stack;
    }

    @GameTest(template = EMPTY, batch = "emc")
    public static void emcLinkSellsItems(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper);
        link(helper, Matter.FINAL, player);
        ItemStack left = items(helper).insertItem(1, new ItemStack(Items.DIAMOND, 4), false);
        check(left.isEmpty(), "The link gave back " + left);
        check(emc(player).longValueExact() == sellValue(Items.DIAMOND) * 4, "The owner has " + emc(player) + " EMC instead of " + sellValue(Items.DIAMOND) * 4);
        check(knowledge(player).hasKnowledge(ItemInfo.fromItem(Items.DIAMOND)), "The owner didn't learn diamonds");
        removePlayer(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY, batch = "emc")
    public static void emcLinkBuysItems(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper);
        BlockEntityEMCLink link = link(helper, Matter.FINAL, player);
        link.itemStack = new ItemStack(Items.DIAMOND);
        knowledge(player).setEmc(BigInteger.valueOf(IEMCProxy.INSTANCE.getValue(Items.DIAMOND) * 3));
        ItemStack out = items(helper).extractItem(0, 64, false);
        check(out.is(Items.DIAMOND) && out.getCount() == 3, "Got " + out + " instead of 3 diamonds");
        check(emc(player).signum() == 0, "The owner has " + emc(player) + " EMC left over");
        removePlayer(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY, batch = "emc")
    public static void emcLinkLimitsImports(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper);
        link(helper, Matter.BASIC, player);
        int limit = Matter.BASIC.getEMCLinkItemLimit();
        check(limit < 64, "A basic link can import " + limit + " items a second, so a stack doesn't test the limit");
        ItemStack left = items(helper).insertItem(1, new ItemStack(Items.COBBLESTONE, 64), false);
        check(left.getCount() == 64 - limit, "The link took " + (64 - left.getCount()) + " cobblestone instead of " + limit);
        ItemStack again = items(helper).insertItem(1, new ItemStack(Items.COBBLESTONE), false);
        check(again.getCount() == 1, "The link took more cobblestone after reaching its limit");
        removePlayer(player);
        helper.succeed();
    }

    // the limits shown on the client only change when it's sent an update, which has to happen when they reset too (#192)
    // its own batch, as other tests placing blocks in the same chunk would also mark it for saving
    @GameTest(template = EMPTY, batch = "emc_link_sync")
    public static void emcLinkSyncsLimitReset(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper);
        BlockEntityEMCLink link = link(helper, Matter.BASIC, player);
        int limit = Matter.BASIC.getEMCLinkItemLimit();
        // marking it dirty also sends the update, so a chunk that needs saving again means one was sent
        // it's watched every tick, as the chunk being saved clears that again
        AtomicBoolean watching = new AtomicBoolean(), sent = new AtomicBoolean();
        helper.onEachTick(() -> {
            if (watching.get() && helper.getLevel().getChunkAt(helper.absolutePos(POS)).isUnsaved()) sent.set(true);
        });
        // placing the link marks the chunk for saving again a couple ticks later, so that has to happen first
        helper.runAfterDelay(5, () -> {
            items(helper).insertItem(1, new ItemStack(Items.COBBLESTONE), false);
            check(link.remainingImport == limit - 1, "The link has " + link.remainingImport + " imports left instead of " + (limit - 1));
            helper.getLevel().getChunkAt(helper.absolutePos(POS)).setUnsaved(false);
            watching.set(true);
            helper.runAfterDelay(25, () -> {
                removePlayer(player);
                check(link.remainingImport == limit, "The import limit didn't reset");
                check(sent.get(), "The link didn't send an update when its limits reset");
                helper.succeed();
            });
        });
    }

    @GameTest(template = EMPTY, batch = "emc")
    public static void emcLinkLimitsExports(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper);
        BlockEntityEMCLink link = link(helper, Matter.BASIC, player);
        link.itemStack = new ItemStack(Items.COBBLESTONE);
        int limit = Matter.BASIC.getEMCLinkItemLimit();
        knowledge(player).setEmc(BigInteger.valueOf(IEMCProxy.INSTANCE.getValue(Items.COBBLESTONE) * 64));
        ItemStack out = items(helper).extractItem(0, 64, false);
        check(out.getCount() == limit, "Got " + out.getCount() + " cobblestone instead of " + limit);
        check(items(helper).extractItem(0, 64, false).isEmpty(), "The link gave out more cobblestone after reaching its limit");
        removePlayer(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY, batch = "emc")
    public static void emcLinkFilterKeepsRejectedItems(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper);
        BlockEntityEMCLink link = link(helper, Matter.FINAL, player);
        check(link.getFilterStatus(), "The link's nbt filter isn't on by default");
        ItemStack left = items(helper).insertItem(1, named(Items.COBBLESTONE, 16), false);
        check(emc(player).signum() == 0, "The filter let named cobblestone through");
        check(left.getCount() == 16, "The filter turned away 16 named cobblestone, but only gave back " + left.getCount());
        removePlayer(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY, batch = "emc")
    public static void emcLinkNeedsOnlineOwner(GameTestHelper helper) {
        helper.setBlock(POS, Objects.requireNonNull(Matter.FINAL.getEMCLink()));
        BlockEntityEMCLink link = blockEntity(helper, POS, BlockEntityEMCLink.class);
        link.handlePlace(null, ItemStack.EMPTY);
        link.owner = UUID.randomUUID();
        link.itemStack = new ItemStack(Items.COBBLESTONE);
        ItemStack left = items(helper).insertItem(1, new ItemStack(Items.DIAMOND, 4), false);
        check(left.getCount() == 4, "The link took items for an offline owner");
        check(items(helper).extractItem(0, 64, false).isEmpty(), "The link gave out items for an offline owner");
        helper.succeed();
    }

    @GameTest(template = EMPTY, batch = "emc")
    public static void emcLinkFillsBuckets(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper);
        BlockEntityEMCLink link = link(helper, Matter.FINAL, player);
        // water is worth nothing on top of its bucket, so it's free
        check(IEMCProxy.INSTANCE.getValue(Items.LAVA_BUCKET) > IEMCProxy.INSTANCE.getValue(Items.BUCKET), "Lava is worth nothing on top of its bucket");
        link.itemStack = new ItemStack(Items.LAVA_BUCKET);
        BigInteger start = BigInteger.valueOf(IEMCProxy.INSTANCE.getValue(Items.LAVA_BUCKET) * 2);
        knowledge(player).setEmc(start);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
        link.handleActivation(player, InteractionHand.MAIN_HAND);
        check(player.getInventory().countItem(Items.LAVA_BUCKET) == 1, "The player didn't get a lava bucket");
        check(player.getInventory().countItem(Items.BUCKET) == 0, "The empty bucket wasn't used up");
        check(emc(player).compareTo(start) < 0, "Filling the bucket was free");
        removePlayer(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY, batch = "emc")
    public static void interfaceSellsItems(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper);
        transmutationInterface(helper, player);
        ItemStack left = items(helper).insertItem(0, new ItemStack(Items.DIAMOND, 4), false);
        check(left.isEmpty(), "The interface gave back " + left);
        check(emc(player).longValueExact() == sellValue(Items.DIAMOND) * 4, "The owner has " + emc(player) + " EMC instead of " + sellValue(Items.DIAMOND) * 4);
        check(knowledge(player).hasKnowledge(ItemInfo.fromItem(Items.DIAMOND)), "The owner didn't learn diamonds");
        removePlayer(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY, batch = "emc")
    public static void interfaceBuysKnownItems(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper);
        knowledge(player).addKnowledge(ItemInfo.fromItem(Items.DIAMOND));
        knowledge(player).setEmc(BigInteger.valueOf(IEMCProxy.INSTANCE.getValue(Items.DIAMOND) * 2));
        transmutationInterface(helper, player);
        IItemHandler items = items(helper);
        int slot = -1;
        for (int i = 1; i < items.getSlots(); i++) {
            if (items.getStackInSlot(i).is(Items.DIAMOND)) slot = i;
        }
        check(slot != -1, "The interface doesn't list diamonds");
        check(items.getStackInSlot(slot).getCount() == 2, "The interface lists " + items.getStackInSlot(slot).getCount() + " diamonds instead of 2");
        ItemStack out = items.extractItem(slot, 64, false);
        check(out.is(Items.DIAMOND) && out.getCount() == 2, "Got " + out + " instead of 2 diamonds");
        check(emc(player).signum() == 0, "The owner has " + emc(player) + " EMC left over");
        removePlayer(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY, batch = "emc")
    public static void interfaceRefusesLockedItems(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper);
        transmutationInterface(helper, player);
        ItemStack locked = new ItemStack(Items.DIAMOND, 4);
        EmcLock.toggle(locked);
        ItemStack left = items(helper).insertItem(0, locked, false);
        check(left.getCount() == 4, "The interface took EMC locked diamonds");
        check(emc(player).signum() == 0, "The owner got EMC for locked diamonds");
        removePlayer(player);
        helper.succeed();
    }

    // the lock key sends the slot in the player's inventory, it used to send the open menu's slot, so it couldn't work in creative's inventory
    @GameTest(template = EMPTY, batch = "emc")
    public static void lockKeyTogglesInventorySlot(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper);
        try {
            ItemStack diamonds = new ItemStack(Items.DIAMOND, 4);
            player.getInventory().setItem(20, diamonds);
            new PacketToggleEmcLock(20).handle(payloadContext(player));
            check(EmcLock.isLocked(player.getInventory().getItem(20)), "Inventory slot 20 wasn't locked");
            new PacketToggleEmcLock(20).handle(payloadContext(player));
            check(!EmcLock.isLocked(player.getInventory().getItem(20)), "Inventory slot 20 wasn't unlocked");
            // slots past the inventory are ignored, rather than crashing
            new PacketToggleEmcLock(player.getInventory().getContainerSize()).handle(payloadContext(player));
            new PacketToggleEmcLock(-1).handle(payloadContext(player));
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY, batch = "emc")
    public static void interfaceFilterKeepsRejectedItems(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper);
        BlockEntityTransmutationInterface be = transmutationInterface(helper, player);
        check(be.getFilterStatus(), "The interface's nbt filter isn't on by default");
        ItemStack left = items(helper).insertItem(0, named(Items.COBBLESTONE, 16), false);
        check(emc(player).signum() == 0, "The filter let named cobblestone through");
        check(left.getCount() == 16, "The filter turned away 16 named cobblestone, but only gave back " + left.getCount());
        removePlayer(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY, batch = "emc")
    public static void interfaceNeedsOnlineOwner(GameTestHelper helper) {
        helper.setBlock(POS, Blocks.TRANSMUTATION_INTERFACE.get());
        blockEntity(helper, POS, BlockEntityTransmutationInterface.class).owner = UUID.randomUUID();
        ItemStack left = items(helper).insertItem(0, new ItemStack(Items.DIAMOND, 4), false);
        check(left.getCount() == 4, "The interface took items for an offline owner");
        helper.succeed();
    }

    // it only takes emc in, anything asking for emc back used to be told it got all it asked for
    @GameTest(template = EMPTY, batch = "emc")
    public static void emcLinkGivesNoEmc(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper);
        link(helper, Matter.BASIC, player);
        IEmcStorage storage = Objects.requireNonNull(helper.getLevel().getCapability(PECapabilities.EMC_STORAGE_CAPABILITY, helper.absolutePos(POS), Direction.UP), "No EMC storage at " + POS);
        long simulated = storage.extractEmc(1000, IEmcStorage.EmcAction.SIMULATE);
        long extracted = storage.extractEmc(1000, IEmcStorage.EmcAction.EXECUTE);
        check(simulated == 0 && extracted == 0, "The link gave out " + simulated + " EMC simulated & " + extracted + " for real, without having any");
        removePlayer(player);
        helper.succeed();
    }

    // filling used to take an item from the selected hotbar slot, even with the bucket in the other hand
    @GameTest(template = EMPTY, batch = "emc")
    public static void emcLinkFillsBucketsInOffhand(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper);
        BlockEntityEMCLink link = link(helper, Matter.FINAL, player);
        link.itemStack = new ItemStack(Items.LAVA_BUCKET);
        knowledge(player).setEmc(BigInteger.valueOf(IEMCProxy.INSTANCE.getValue(Items.LAVA_BUCKET) * 2));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND));
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.BUCKET));
        link.handleActivation(player, InteractionHand.OFF_HAND);
        check(player.getMainHandItem().is(Items.DIAMOND), "Filling the offhand bucket took the diamond out of the main hand");
        check(player.getInventory().countItem(Items.LAVA_BUCKET) == 1, "The player didn't get a lava bucket");
        check(player.getInventory().countItem(Items.BUCKET) == 0, "The empty bucket wasn't used up");
        removePlayer(player);
        helper.succeed();
    }

    // what these offer is only what the owner could buy, breaking them used to drop all of it for free
    private static int mineWithAlchemicalCollection(GameTestHelper helper, ServerPlayer player, BlockEntity blockEntity, Item counted) {
        ItemStack tool = new ItemStack(Items.DIAMOND_PICKAXE);
        tool.enchant(helper.getLevel().registryAccess().holderOrThrow(Enchantments.ALCHEMICAL_COLLECTION), 1);
        tool.set(PEDataComponentTypes.ACTIVE.get(), true);
        player.setItemInHand(InteractionHand.MAIN_HAND, tool);
        BlockPos pos = helper.absolutePos(POS);
        Block.getDrops(helper.getLevel().getBlockState(pos), helper.getLevel(), pos, blockEntity, player, tool);
        List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2));
        int count = drops.stream().filter(drop -> drop.getItem().is(counted)).mapToInt(drop -> drop.getItem().getCount()).sum();
        drops.forEach(ItemEntity::discard);
        return count;
    }

    @GameTest(template = EMPTY, batch = "emc")
    public static void emcLinkAlchemicalCollectionDropsNothingExtra(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper);
        BlockEntityEMCLink link = link(helper, Matter.BASIC, player);
        link.itemStack = new ItemStack(Items.DIAMOND);
        knowledge(player).setEmc(BigInteger.valueOf(IEMCProxy.INSTANCE.getValue(Items.DIAMOND) * 64));
        int diamonds = mineWithAlchemicalCollection(helper, player, link, Items.DIAMOND);
        check(diamonds == 0, "Breaking the link dropped " + diamonds + " diamonds it was only offering");
        removePlayer(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY, batch = "emc")
    public static void interfaceAlchemicalCollectionDropsNothingExtra(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper);
        BlockEntityTransmutationInterface be = transmutationInterface(helper, player);
        knowledge(player).addKnowledge(ItemInfo.fromItem(Items.DIAMOND));
        knowledge(player).setEmc(BigInteger.valueOf(IEMCProxy.INSTANCE.getValue(Items.DIAMOND) * 64));
        int diamonds = mineWithAlchemicalCollection(helper, player, be, Items.DIAMOND);
        check(diamonds == 0, "Breaking the interface dropped " + diamonds + " diamonds it was only offering");
        removePlayer(player);
        helper.succeed();
    }
}
