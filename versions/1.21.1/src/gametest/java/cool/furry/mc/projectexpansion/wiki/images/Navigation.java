package cool.furry.mc.projectexpansion.wiki.images;

import cool.furry.mc.projectexpansion.registries.Enchantments;
import cool.furry.mc.projectexpansion.registries.Items;
import cool.furry.mc.projectexpansion.util.AdvancedAlchemicalChest;
import cool.furry.mc.projectexpansion.util.Matter;
import cool.furry.mc.projectexpansion.util.Star;
import cool.furry.mc.projectexpansion.util.storage.EmcStorageTier;
import cool.furry.mc.projectexpansion.wiki.ItemRow;
import cool.furry.mc.projectexpansion.wiki.WikiImage;
import moze_intel.projecte.gameObjs.registries.PEItems;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

// the icons for each page on the home page and sidebar, and the footer, see WikiImage, listed in WikiImages.DEFINITIONS
public final class Navigation {
    private Navigation() {}

    /******************
     * EMC Generation *
     ******************/

    @WikiImage("Home/collectors.png")
    @ItemRow(scale = 4)
    public static List<ItemStack> collectors() {
        return icon(Matter.MAGENTA.getCollectorItem());
    }

    @WikiImage("Home/relays.png")
    @ItemRow(scale = 4)
    public static List<ItemStack> relays() {
        return icon(Matter.MAGENTA.getRelayItem());
    }

    @WikiImage("Home/power-flowers.png")
    @ItemRow(scale = 4)
    public static List<ItemStack> powerFlowers() {
        return icon(Matter.MAGENTA.getPowerFlowerItem());
    }

    @WikiImage("Home/compact-sun.png")
    @ItemRow(scale = 4)
    public static List<ItemStack> compactSun() {
        return icon(Items.COMPACT_SUN.get());
    }

    @WikiImage("Home/stars.png")
    @ItemRow(scale = 4)
    public static List<ItemStack> stars() {
        return icon(Star.VALUES[Star.VALUES.length - 1].asGargantuanItem());
    }

    @WikiImage("Home/matter-and-fuel.png")
    @ItemRow(scale = 4)
    public static List<ItemStack> matterAndFuel() {
        return icon(Matter.MAGENTA.getMatter());
    }

    /**************
     * Moving EMC *
     **************/

    @WikiImage("Home/emc-link.png")
    @ItemRow(scale = 4)
    public static List<ItemStack> emcLink() {
        return icon(Matter.MAGENTA.getEMCLinkItem());
    }

    @WikiImage("Home/emc-pipes.png")
    @ItemRow(scale = 4)
    public static List<ItemStack> emcPipes() {
        return icon(Items.EMC_PIPE.get());
    }

    @WikiImage("Home/emc-storage.png")
    @ItemRow(scale = 4)
    public static List<ItemStack> emcStorage() {
        return icon(Items.EMC_STORAGE.get(EmcStorageTier.ADVANCED).get());
    }

    @WikiImage("Home/emc-refinery.png")
    @ItemRow(scale = 4)
    public static List<ItemStack> emcRefinery() {
        return icon(Items.EMC_REFINERY.get());
    }

    @WikiImage("Home/ianthium.png")
    @ItemRow(scale = 4)
    public static List<ItemStack> ianthium() {
        return icon(Items.IANTHIUM_INGOT.get());
    }

    @WikiImage("Home/condenser-mk3.png")
    @ItemRow(scale = 4)
    public static List<ItemStack> condenserMk3() {
        return icon(Items.CONDENSER_MK3.get());
    }

    @WikiImage("Home/transmutation-interface.png")
    @ItemRow(scale = 4)
    public static List<ItemStack> transmutationInterface() {
        return icon(Items.TRANSMUTATION_INTERFACE.get());
    }

    /*****************
     * Items & Tools *
     *****************/

    @WikiImage("Home/arcane-transmutation-tablet.png")
    @ItemRow(scale = 4)
    public static List<ItemStack> arcaneTransmutationTablet() {
        return icon(Items.ARCANE_TRANSMUTATION_TABLET.get());
    }

    @WikiImage("Home/alchemical-book.png")
    @ItemRow(scale = 4)
    public static List<ItemStack> alchemicalBook() {
        return icon(Items.ARCANE_ALCHEMICAL_BOOK.get());
    }

    @WikiImage("Home/advanced-alchemical-chest.png")
    @ItemRow(scale = 4)
    public static List<ItemStack> advancedAlchemicalChest() {
        return icon(AdvancedAlchemicalChest.getBlock(DyeColor.MAGENTA));
    }

    @WikiImage("Home/knowledge-sharing-book.png")
    @ItemRow(scale = 4)
    public static List<ItemStack> knowledgeSharingBook() {
        return icon(Items.KNOWLEDGE_SHARING_BOOK.get());
    }

    @WikiImage("Home/alchemical-collection.png")
    @ItemRow(scale = 4)
    public static List<ItemStack> alchemicalCollection() {
        Holder<Enchantment> collection = Objects.requireNonNull(Minecraft.getInstance().level).registryAccess().holderOrThrow(Enchantments.ALCHEMICAL_COLLECTION);
        return List.of(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(collection, 1)));
    }

    /*******************
     * Quality of Life *
     *******************/

    @WikiImage("Home/emc-display.png")
    @ItemRow(scale = 4)
    public static List<ItemStack> emcDisplay() {
        return icon(net.minecraft.world.item.Items.CLOCK);
    }

    @WikiImage("Home/emc-values.png")
    @ItemRow(scale = 4)
    public static List<ItemStack> emcValues() {
        return icon(PEItems.PHILOSOPHERS_STONE.asItem());
    }

    @WikiImage("Home/emc-lock.png")
    @ItemRow(scale = 4)
    public static List<ItemStack> emcLock() {
        return icon(net.minecraft.world.item.Items.TRIAL_KEY);
    }

    @WikiImage("Home/learned-tooltip.png")
    @ItemRow(scale = 4)
    public static List<ItemStack> learnedTooltip() {
        return icon(PEItems.TOME_OF_KNOWLEDGE.asItem());
    }

    @WikiImage("Home/management-commands.png")
    @ItemRow(scale = 4)
    public static List<ItemStack> managementCommands() {
        return icon(net.minecraft.world.item.Items.COMMAND_BLOCK);
    }

    /**********
     * Footer *
     **********/

    // every tier of this mod's matter, with the transmutation interface (the mod's icon) in the middle
    @WikiImage("Footer/matter.png")
    @ItemRow(scale = 2)
    public static List<ItemStack> footerMatter() {
        List<ItemStack> stacks = new ArrayList<>(Arrays.stream(Matter.VALUES).map(Matter::getMatter).filter(Objects::nonNull).map(ItemStack::new).toList());
        stacks.add(stacks.size() / 2, new ItemStack(Items.TRANSMUTATION_INTERFACE.get()));
        return stacks;
    }

    /***********
     * Helpers *
     ***********/

    private static List<ItemStack> icon(ItemLike item) {
        return List.of(new ItemStack(Objects.requireNonNull(item)));
    }
}
