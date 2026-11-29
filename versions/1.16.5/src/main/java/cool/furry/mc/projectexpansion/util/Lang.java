package cool.furry.mc.projectexpansion.util;

import cool.furry.mc.projectexpansion.Main;
import moze_intel.projecte.utils.text.ILangEntry;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.IFormattableTextComponent;

@SuppressWarnings("unused")
public enum Lang implements ILangEntry {
    // Text
    WIP("text", "wip"),
    PROVIDER_ERROR("text", "provider_error"),
    SEE_WIKI("text", "see_wiki"),
    COST("text", "cost"),
    NOT_OWNER("text", "not_owner"),
    NBT_FILTER_DISABLED("text", "nbt_filter", "disabled"),
    NBT_FILTER_ENABLED("text", "nbt_filter", "enabled"),
    FAILED_TO_GET_KNOWLEDGE_PROVIDER("text", "failed_to_get_knowledge_provider"),
    LEARNED("text", "learned"),
    NOT_LEARNED("text", "not_learned"),
    ENABLED("text", "enabled"),
    DISABLED("text", "disabled"),
    COLOR("text", "color"),
    MATTER("text", "matter"),
    SUN_LEVEL("text", "sun_level"),
    SUN_BONUS("text", "sun_bonus"),
    ALCHEMICAL_COLLECTION("text", "alchemical_collection"),
    FILTER_STATUS("text", "filter_status"),
    EMC_PER_SECOND("text", "emc_per_second"),
    EMC_STORAGE("text", "emc_storage"),
    STORAGE_SIDE("text", "storage_side"),
    EMC_TRANSFER_RATE("text", "emc_transfer_rate"),
    CHARGE_RATE("text", "charge_rate"),
    RELAY_BONUS("text", "relay_bonus"),
    EMC_IMPORT_LIMIT("text", "emc_import_limit"),
    ITEM_EXPORT_LIMIT("text", "item_export_limit"),
    ITEM_IMPORT_LIMIT("text", "item_import_limit"),
    FLUID_EXPORT_LIMIT("text", "fluid_export_limit"),
    FLUID_EXPORT_EFFICIENCY("text", "fluid_export_efficiency"),
    EMC_LIMIT("text", "emc_limit"),
    OWNER("text", "owner"),
    EMC_LOCKED("text", "emc_locked"),

    // Enchantments
    ENCHANTMENT_ALCHEMICAL_COLLECTION("enchantment", "alchemical_collection"),
    ENCHANTMENT_ALCHEMIAL_COLLECTION_DESC("enchantment", "alchemical_collection", "desc"),

    // Misc
    ADVANCED_ALCHEMICAL_CHEST_TITLE("gui", "advanced_alchemical_chest", "title"),
    PREVIOUS("gui", "previous"),
    NEXT("gui", "next"),
    ITEMGROUP("itemGroup.projectexpansion"),
    ;

    private String key;
    Lang(String type, String... path) {
        this(net.minecraft.util.Util.makeDescriptionId(type, Main.rl(String.join(".", path))));
    }

    Lang(String key) {
        this.key = key;
    }

    @Override
    public String getTranslationKey() {
        return key;
    }

    public IFormattableTextComponent extend(String extension, Object... args) {
        String originalKey = this.key;
        this.key += "." + extension;
        IFormattableTextComponent component = translate(args);
        this.key = originalKey;
        return component;
    }

    public IFormattableTextComponent extendColored(String extension, TextFormatting color, Object... args) {
        String originalKey = this.key;
        this.key += "." + extension;
        IFormattableTextComponent component = translateColored(color, args);
        this.key = originalKey;
        return component;
    }

    public enum Blocks implements ILangEntry {
        // Advanced Alchemical Chest
        ADVANCED_ALCHEMICAL_CHEST_COLOR_SET("advanced_alchemical_chest", "color_set"),
        ADVANCED_ALCHEMICAL_CHEST_INVALID_ITEM("advanced_alchemical_chest", "invalid_item"),
        ADVANCED_ALCHEMICAL_CHEST_COLOR("advanced_alchemical_chest", "color"),
        ADVANCED_ALCHEMICAL_CHEST_TOOLTIP("advanced_alchemical_chest", "tooltip"),

        // Collector
        COLLECTOR("collector"),
        COLLECTOR_TOOLTIP("collector", "tooltip"),
        COLLECTOR_EMC("collector", "emc"),
        COLLECTOR_STACK_EMC("collector", "stack_emc"),
        COLLECTOR_MAX_STORAGE("collector", "max_storage"),

        // EMC Link
        EMC_LINK_TOOLTIP("emc_link", "tooltip"),
        EMC_LINK_LIMIT_ITEMS("emc_link", "limit_items"),
        EMC_LINK_LIMIT_FLUIDS("emc_link", "limit_fluids"),
        EMC_LINK_FLUID_EXPORT_EFFICIENCY("emc_link", "fluid_export_efficiency"),
        EMC_LINK_LIMIT_EMC("emc_link", "limit_emc"),
        EMC_LINK_NOT_SET("emc_link", "not_set"),
        EMC_LINK_ALREADY_SET("emc_link", "already_set"),
        EMC_LINK_EMPTY_HAND("emc_link", "empty_hand"),
        EMC_LINK_CLEARED("emc_link", "cleared"),
        EMC_LINK_NOT_ENOUGH_EMC("emc_link", "not_enough_emc"),
        EMC_LINK_SET("emc_link", "set"),
        EMC_LINK_NO_EMC_VALUE("emc_link", "no_emc_value"),
        EMC_LINK_NO_EXPORT_REMAINING("emc_link", "no_export_remaining"),

        // Power Flower
        POWER_FLOWER_TOOLTIP("power_flower", "tooltip"),
        POWER_FLOWER_EMC("power_flower", "emc"),
        POWER_FLOWER_STACK_EMC("power_flower", "stack_emc"),

        // Relay
        RELAY_TOOLTIP("relay", "tooltip"),
        RELAY_BONUS("relay", "bonus"),
        RELAY_TRANSFER("relay", "transfer"),

        // Misc
        TRANSMUTATION_INTERFACE_TOOLTIP("transmutation_interface", "tooltip"),
        COMPACT_SUN_TOOLTIP("compact_sun", "tooltip"),
        COMPACT_SUN_TOOLTIP2("compact_sun", "tooltip2"),
        CONDENSER_MK3_TOOLTIP2("condenser_mk3", "tooltip"),
        ARCANE_TRANSMUTATION_TABLE_TOOLTIP("arcane_transmutation_table", "tooltip"),

        BASIC_COLLECTOR("basic_collector"),
        DARK_COLLECTOR("dark_collector"),
        RED_COLLECTOR("red_collector"),
        MAGENTA_COLLECTOR("magenta_collector"),
        PINK_COLLECTOR("pink_collector"),
        PURPLE_COLLECTOR("purple_collector"),
        VIOLET_COLLECTOR("violet_collector"),
        BLUE_COLLECTOR("blue_collector"),
        CYAN_COLLECTOR("cyan_collector"),
        GREEN_COLLECTOR("green_collector"),
        LIME_COLLECTOR("lime_collector"),
        YELLOW_COLLECTOR("yellow_collector"),
        ORANGE_COLLECTOR("orange_collector"),
        WHITE_COLLECTOR("white_collector"),
        FADING_COLLECTOR("fading_collector"),
        FINAL_COLLECTOR("final_collector"),

        // EMC Pipe
        EMC_PIPE_TOOLTIP("emc_pipe", "tooltip"),
        EMC_PIPE_TOOLTIP2("emc_pipe", "tooltip2"),

        // EMC Refinery
        EMC_REFINERY("emc_refinery"),
        EMC_REFINERY_TOOLTIP("emc_refinery", "tooltip"),

        // EMC Storage
        EMC_STORAGE_TOOLTIP("emc_storage", "tooltip"),
        EMC_STORAGE_TOOLTIP2("emc_storage", "tooltip2"),
        EMC_STORAGE_CAPACITY("emc_storage", "capacity"),
        EMC_STORAGE_RATE("emc_storage", "rate"),
        EMC_STORAGE_STORED("emc_storage", "stored"),
        EMC_STORAGE_SIDE("emc_storage", "side"),
        ;

        private String key;
        Blocks(String... path) {
            this.key = net.minecraft.util.Util.makeDescriptionId("block", Main.rl(String.join(".", path)));
        }

        @Override
        public String getTranslationKey() {
            return key;
        }

        public IFormattableTextComponent extend(String extension, Object... args) {
            String originalKey = this.key;
            this.key += "." + extension;
            IFormattableTextComponent component = translate(args);
            this.key = originalKey;
            return component;
        }

        public IFormattableTextComponent extendColored(String extension, TextFormatting color, Object... args) {
            String originalKey = this.key;
            this.key += "." + extension;
            IFormattableTextComponent component = translateColored(color, args);
            this.key = originalKey;
            return component;
        }
    }

    public enum Commands implements ILangEntry {
        // EMC
        EMC_INVALID("emc", "invalid"),
        EMC_ADD_SUCCESS("emc", "add", "success"),
        EMC_ADD_SUCCESS_SELF("emc", "add", "success_self"),
        EMC_ADD_NOTIFICATION("emc", "add", "notification"),
        EMC_REMOVE_SUCCESS("emc", "remove", "success"),
        EMC_REMOVE_SUCCESS_SELF("emc", "remove", "success_self"),
        EMC_REMOVE_NOTIFICATION("emc", "remove", "notification"),
        EMC_REMOVE_NEGATIVE("emc", "remove", "negative"),
        EMC_SET_SUCCESS("emc", "set", "success"),
        EMC_SET_SUCCESS_SELF("emc", "set", "success_self"),
        EMC_SET_NOTIFICATION("emc", "set", "notification"),
        EMC_GET_SUCCESS("emc", "get", "success"),
        EMC_GET_SUCCESS_SELF("emc", "get", "success_self"),
        EMC_TEST_SUCCESS("emc", "test", "success"),
        EMC_TEST_SUCCESS_SELF("emc", "test", "success_self"),
        EMC_TEST_FAIL("emc", "test", "fail"),
        EMC_TEST_FAIL_SELF("emc", "test", "fail_self"),

        // Knowledge
        KNOWLEDGE_INVALID("knowledge", "invalid"),
        KNOWLEDGE_CLEAR_SUCCESS("knowledge", "clear", "success"),
        KNOWLEDGE_CLEAR_SUCCESS_SELF("knowledge", "clear", "success_self"),
        KNOWLEDGE_CLEAR_FAIL("knowledge", "clear", "fail"),
        KNOWLEDGE_CLEAR_FAIL_SELF("knowledge", "clear", "fail_self"),
        KNOWLEDGE_CLEAR_NOTIFICATION("knowledge", "clear", "notification"),
        KNOWLEDGE_LEARN_SUCCESS("knowledge", "learn", "success"),
        KNOWLEDGE_LEARN_SUCCESS_SELF("knowledge", "learn", "success_self"),
        KNOWLEDGE_LEARN_FAIL("knowledge", "learn", "fail"),
        KNOWLEDGE_LEARN_FAIL_SELF("knowledge", "learn", "fail_self"),
        KNOWLEDGE_LEARN_NOTIFICATION("knowledge", "learn", "notification"),
        KNOWLEDGE_UNLEARN_SUCCESS("knowledge", "unlearn", "success"),
        KNOWLEDGE_UNLEARN_SUCCESS_SELF("knowledge", "unlearn", "success_self"),
        KNOWLEDGE_UNLEARN_FAIL("knowledge", "unlearn", "fail"),
        KNOWLEDGE_UNLEARN_FAIL_SELF("knowledge", "unlearn", "fail_self"),
        KNOWLEDGE_UNLEARN_NOTIFICATION("knowledge", "unlearn", "notification"),
        KNOWLEDGE_TEST_SUCCESS("knowledge", "test", "success"),
        KNOWLEDGE_TEST_SUCCESS_SELF("knowledge", "test", "success_self"),
        KNOWLEDGE_TEST_FAIL("knowledge", "test", "fail"),
        KNOWLEDGE_TEST_FAIL_SELF("knowledge", "test", "fail_self"),
        KNOWLEDGE_RECHECK_ADVANCEMENTS_SUCCESS("knowledge", "recheck_advancements", "success"),
        KNOWLEDGE_RECHECK_ADVANCEMENTS_SUCCESS_SELF("knowledge", "recheck_advancements", "success_self"),
        KNOWLEDGE_RECHECK_ADVANCEMENTS_FAIL("knowledge", "recheck_advancements", "fail"),
        KNOWLEDGE_RECHECK_ADVANCEMENTS_FAIL_SELF("knowledge", "recheck_advancements", "fail_self"),

        // Book
        BOOK_INVALID_HAND_ITEM("book", "invalid_hand_item"),
        BOOK_FAILED_TO_GET_CAPABILITY("book", "failed_to_get_capability"),
        BOOK_EMPTY("book", "empty"),
        BOOK_CLICK_TO_COPY("book", "click_to_copy"),
        BOOK_BOUND_TO_PLAYER("book", "bound_to_player"),
        BOOK_LIST_LOCATION("book", "list", "location"),
        BOOK_CLEAR_ITEMSTACK_SUCCESS("book", "clear", "itemstack_success"),
        BOOK_CLEAR_PLAYER_SUCCESS("book", "clear", "player_success"),
        BOOK_CLEAR_PLAYER_SUCCESS_SELF("book", "clear", "player_success_self"),
        BOOK_CLEAR_PLAYER_NOTIFICATION("book", "clear", "player_notification"),
        BOOK_REMOVE_INVALID_LOCATION("book", "remove", "invalid_location"),
        BOOK_REMOVE_INTERNAL_LOCATION("book", "remove", "internal_location"),
        BOOK_REMOVE_ITEMSTACK_SUCCESS("book", "remove", "itemstack_success"),
        BOOK_REMOVE_PLAYER_SUCCESS("book", "remove", "player_success"),
        BOOK_REMOVE_PLAYER_SUCCESS_SELF("book", "remove", "player_success_self"),
        BOOK_REMOVE_PLAYER_NOTIFICATION("book", "remove", "player_notification"),
        BOOK_REMOVE_BACKUP("book", "remove", "backup"),
        BOOK_REMOVE_BACKUP_INFO("book", "remove", "backup_info"),
        BOOK_ADD_DUPLICATE_NAME("book", "add", "duplicate_name"),
        BOOK_ADD_INVALID_NAME("book", "add", "invalid_name"),
        BOOK_ADD_ITEMSTACK_SUCCESS("book", "add", "itemstack_success"),
        BOOK_ADD_PLAYER_SUCCESS("book", "add", "player_success"),
        BOOK_ADD_PLAYER_SUCCESS_SELF("book", "add", "player_success_self"),
        BOOK_ADD_PLAYER_NOTIFICATION("book", "add", "player_notification"),
        BOOK_REINDEX_ITEMSTACK_SUCCESS("book", "reindex", "itemstack_success"),
        BOOK_REINDEX_PLAYER_SUCCESS("book", "reindex", "player_success"),
        BOOK_REINDEX_PLAYER_SUCCESS_SELF("book", "reindex", "player_success_self"),
        BOOK_REINDEX_PLAYER_NOTIFICATION("book", "reindex", "player_notification"),

        // dumpfuelmap
        DUMP_FUEL_MAP_FUEL("dumpfuelmap", "fuel"),
        DUMP_FUEL_MAP_EMC("dumpfuelmap", "emc"),
        DUMP_FUEL_MAP_INDEX("dumpfuelmap", "index"),

        // setowner
        SET_OWNER_SUCCESS("set_owner", "success"),
        SET_OWNER_FAILURE("set_owner", "failure"),

        // reloademc
        RELOADING_EMC("reloading_emc"),
        RELOAD_NOTICE("reload", "notice"),
        RELOAD_EMC_WARNING("reload_emc", "warning"),
        RELOAD_EMC_SUCCESS("reload_emc", "success"),

        // Misc
        CONSOLE("console"),
        PLAYER_ONLY("player_only"),
        ;

        private String key;
        Commands(String... path) {
            this.key = net.minecraft.util.Util.makeDescriptionId("command", Main.rl(String.join(".", path)));
        }

        @Override
        public String getTranslationKey() {
            return key;
        }

        public IFormattableTextComponent extend(String extension, Object... args) {
            String originalKey = this.key;
            this.key += "." + extension;
            IFormattableTextComponent component = translate(args);
            this.key = originalKey;
            return component;
        }

        public IFormattableTextComponent extendColored(String extension, TextFormatting color, Object... args) {
            String originalKey = this.key;
            this.key += "." + extension;
            IFormattableTextComponent component = translateColored(color, args);
            this.key = originalKey;
            return component;
        }
    }

    public enum Items implements ILangEntry {
        // Misc
        COMRESSED_COLLECTOR_TOOLTIP("compressed_collector", "tooltip"),
        ALCHEMICAL_BOOK_TOOLTIP("alchemical_book", "tooltip"),
        ALCHEMICAL_BOOK_TOOLTIP_BASIC("alchemical_book", "tooltip_basic"),
        ALCHEMICAL_BOOK_TOOLTIP_ADVANCED("alchemical_book", "tooltip_advanced"),
        ALCHEMICAL_BOOK_TOOLTIP_MASTER("alchemical_book", "tooltip_master"),
        ALCHEMICAL_BOOK_TOOLTIP_ARCANE("alchemical_book", "tooltip_arcane"),
        ALCHEMICAL_BOOK_TOOLTIP_ACROSS_DIMENSIONS("alchemical_book", "tooltip_across_dimensions"),
        ALCHEMICAL_BOOK_TOOLTIP_BIND("alchemical_book", "tooltip_bind"),
        ALCHEMICAL_BOOK_BOUND_TO("alchemical_book", "bound_to"),
        ALCHEMICAL_BOOK_OWNER_NOT_ONLINE("alchemical_book", "owner_not_online"),

        // Matter Upgrader
        MATTER_UPGRADER_TOOLTIP("matter_upgrader", "tooltip"),
        MATTER_UPGRADER_TOOLTIP2("matter_upgrader", "tooltip2"),
        MATTER_UPGRADER_TOOLTIP_CREATIVE("matter_upgrader", "tooltip_creative"),
        MATTER_UPGRADER_NOT_OWNER("matter_upgrader", "not_owner"),
        MATTER_UPGRADER_MAX_UPGRADE("matter_upgrader", "max_upgrade"),
        MATTER_UPGRADER_NOT_LEARNED("matter_upgrader", "not_learned"),
        MATTER_UPGRADER_NOT_ENOUGH_EMC("matter_upgrader", "not_enough_emc"),
        MATTER_UPGRADER_DONE("matter_upgrader", "done"),
        MATTER_UPGRADER_DONE_CREATIVE("matter_upgrader", "done_creative"),

        // Misc
        FINAL_STAR_SHARD_TOOLTIP("final_star_shard", "tooltip"),
        FINAL_STAR_TOOLTIP("final_star", "tooltip"),
        INFINITE_FUEL_TOOLTIP("infinite_fuel", "tooltip"),
        INFINITE_FUEL_NOT_ENOUGH_EMC("infinite_fuel", "not_enough_emc"),
        INFINITE_STEAK_TOOLTIP("infinite_steak", "tooltip"),
        INFINITE_STEAK_NOT_ENOUGH_EMC("infinite_steak", "not_enough_emc"),
        KNOWLEDGE_SHARING_BOOK_SELECTED("knowledge_sharing_book", "selected"),
        KNOWLEDGE_SHARING_BOOK_STORED("knowledge_sharing_book", "stored"),
        KNOWLEDGE_SHARING_BOOK_SELF("knowledge_sharing_book", "self"),
        KNOWLEDGE_SHARING_BOOK_LEARNED("knowledge_sharing_book", "learned"),
        KNOWLEDGE_SHARING_BOOK_LEARNED_OVER_100("knowledge_sharing_book", "learned_over_100"),
        KNOWLEDGE_SHARING_BOOK_LEARNED_TOTAL("knowledge_sharing_book", "learned_total"),
        KNOWLEDGE_SHARING_BOOK_NO_NEW_KNOWLEDGE("knowledge_sharing_book", "no_new_knowledge"),
        KNOWLEDGE_SHARING_BOOK_NO_OWNER("knowledge_sharing_book", "no_owner"),

        // Alchemical Book
        ALCHEMICAL_BOOK_ERROR("alchemical_book", "error"),
        ALCHEMICAL_BOOK_CREATE_FAILED("alchemical_book", "create_failed"),
        ALCHEMICAL_BOOK_DELETE_FAILED("alchemical_book", "delete_failed"),
        ALCHEMICAL_BOOK_TELEPORT_FAILED("alchemical_book", "teleport_failed"),
        ALCHEMICAL_BOOK_NO_LONGER_BOUND("alchemical_book", "no_longer_bound"),
        ALCHEMICAL_BOOK_NOW_BOUND("alchemical_book", "now_bound"),
        ALCHEMICAL_BOOK_CORRUPTED("alchemical_book", "corrupted"),
        ALCHEMICAL_BOOK_NOT_ENOUGH_EMC("alchemical_book", "not_enough_emc"),

        ARCANE_TRANSMUTATION_TABLET_TOOLTIP("arcane_transmutation_tablet", "tooltip"),

        // Pipes
        WRENCH_TOOLTIP("wrench", "tooltip"),
        PIPE_UPGRADE_RATE("pipe_upgrade", "rate"),
        PIPE_UPGRADE_UNLOCKS("pipe_upgrade", "unlocks"),
        PIPE_UPGRADE_CONFIGURED("pipe_upgrade", "configured"),
        ;

        private String key;

        Items(String... path) {
            this.key = net.minecraft.util.Util.makeDescriptionId("item", Main.rl(String.join(".", path)));
        }

        @Override
        public String getTranslationKey() {
            return key;
        }

        public IFormattableTextComponent extend(String extension, Object... args) {
            String originalKey = this.key;
            this.key += "." + extension;
            IFormattableTextComponent component = translate(args);
            this.key = originalKey;
            return component;
        }

        public IFormattableTextComponent extendColored(String extension, TextFormatting color, Object... args) {
            String originalKey = this.key;
            this.key += "." + extension;
            IFormattableTextComponent component = translateColored(color, args);
            this.key = originalKey;
            return component;
        }
    }

    public enum GUI implements ILangEntry {
        // Alchemical Book
        ALCHEMICAL_BOOK("alchemical_book"),
        ALCHEMICAL_BOOK_CLOSE("alchemical_book", "close"),
        ALCHEMICAL_BOOK_DELETE("alchemical_book", "delete"),
        ALCHEMICAL_BOOK_CREATE("alchemical_book", "create"),
        ALCHEMICAL_BOOK_BACK("alchemical_book", "back"),
        ALCHEMICAL_BOOK_COST("alchemical_book", "cost"),
        ALCHEMICAL_BOOK_DISTANCE("alchemical_book", "distance"),
        ALCHEMICAL_BOOK_DIMENSION("alchemical_book", "dimension"),
        ALCHEMICAL_BOOK_NO_BACK_LOCATION("alchemical_book", "no_back_location"),

        // Arcane Transmutation Tablet
        ARCANE_TRANSMUTATION_TABLE("arcane_transmutation_table"),
        ARCANE_TRANSMUTATION_TABLET("arcane_transmutation_tablet"),
        ARCANE_TRANSMUTATION_TABLET_LOCK("arcane_transmutation_tablet", "lock"),
        ARCANE_TRANSMUTATION_TABLET_CONSUME("arcane_transmutation_tablet", "consume"),
        ARCANE_TRANSMUTATION_TABLET_UNLEARN("arcane_transmutation_tablet", "unlearn"),
        ARCANE_TRANSMUTATION_TABLET_LEARNED("arcane_transmutation_tablet", "learned"),
        ARCANE_TRANSMUTATION_TABLET_UNLEARNED("arcane_transmutation_tablet", "unlearned"),
        ARCANE_TRANSMUTATION_TABLET_ROTATE("arcane_transmutation_tablet", "rotate"),
        ARCANE_TRANSMUTATION_TABLET_ROTATE_CLOCKWISE("arcane_transmutation_tablet", "rotate", "clockwise"),
        ARCANE_TRANSMUTATION_TABLET_ROTATE_COUNTER_CLOCKWISE("arcane_transmutation_tablet", "rotate", "counter_clockwise"),
        ARCANE_TRANSMUTATION_TABLET_BALANCE("arcane_transmutation_tablet", "balance"),
        ARCANE_TRANSMUTATION_TABLET_SPREAD("arcane_transmutation_tablet", "spread"),
        ARCANE_TRANSMUTATION_TABLET_SEARCH_TYPE("arcane_transmutation_tablet", "search_type"),
        ARCANE_TRANSMUTATION_TABLET_SEARCH_TYPE_NORMAL("arcane_transmutation_tablet", "search_type", "normal"),
        ARCANE_TRANSMUTATION_TABLET_SEARCH_TYPE_AUTOSELECTED("arcane_transmutation_tablet", "search_type", "autoselected"),
        ARCANE_TRANSMUTATION_TABLET_SEARCH_TYPE_SYNC("arcane_transmutation_tablet", "search_type", "sync"),
        ARCANE_TRANSMUTATION_TABLET_SEARCH_TYPE_AUTOSELECTED_SYNC("arcane_transmutation_tablet", "search_type", "autoselected_sync"),
        ARCANE_TRANSMUTATION_TABLET_CLEAR("arcane_transmutation_tablet", "clear"),
        ARCANE_TRANSMUTATION_TABLET_CLEAR_FORCE("arcane_transmutation_tablet", "clear", "force"),
        ARCANE_TRANSMUTATION_TABLET_GHOST("arcane_transmutation_tablet", "ghost"),
        ARCANE_TRANSMUTATION_TABLET_CANNOT_AFFORD("arcane_transmutation_tablet", "cannot_afford"),
        ARCANE_TRANSMUTATION_TABLET_TRANSFER_EMC_REQUIRED("arcane_transmutation_tablet", "transfer", "emc_required"),
        ARCANE_TRANSMUTATION_TABLET_TRANSFER_EMC_MISSING("arcane_transmutation_tablet", "transfer", "emc_missing"),
        ARCANE_TRANSMUTATION_TABLET_TRANSFER_EXCLUDED("arcane_transmutation_tablet", "transfer", "excluded"),
        ARCANE_TRANSMUTATION_TABLET_TRANSFER_NOT_LEARNED("arcane_transmutation_tablet", "transfer", "not_learned"),

        // EMC Pipe
        EMC_PIPE("emc_pipe"),
        EMC_PIPE_RATE("emc_pipe", "rate"),
        EMC_PIPE_REDSTONE("emc_pipe", "redstone"),
        EMC_PIPE_DISTRIBUTION("emc_pipe", "distribution"),
        EMC_PIPE_LOCKED("emc_pipe", "locked"),

        // Power Flower
        POWER_FLOWER_STORED("power_flower", "stored"),
        POWER_FLOWER_MODE("power_flower", "mode"),

        // EMC Refinery
        EMC_REFINERY_STORED("emc_refinery", "stored"),
        EMC_REFINERY_COST("emc_refinery", "cost"),
        EMC_REFINERY_TIME("emc_refinery", "time"),
        REFINING("refining"),

        // EMC Display Editor
        EMC_DISPLAY_EDITOR("emc_display_editor"),
        EMC_DISPLAY_EDITOR_HELP("emc_display_editor", "help"),
        EMC_DISPLAY_EDITOR_RESET("emc_display_editor", "reset"),
        EMC_DISPLAY_EDITOR_EDIT("emc_display_editor", "edit"),
        ;

        private String key;

        GUI(String... path) {
            this.key = net.minecraft.util.Util.makeDescriptionId("gui", Main.rl(String.join(".", path)));
        }

        @Override
        public String getTranslationKey() {
            return key;
        }

        public IFormattableTextComponent extend(String extension, Object... args) {
            String originalKey = this.key;
            this.key += "." + extension;
            IFormattableTextComponent component = translate(args);
            this.key = originalKey;
            return component;
        }

        public IFormattableTextComponent extendColored(String extension, TextFormatting color, Object... args) {
            String originalKey = this.key;
            this.key += "." + extension;
            IFormattableTextComponent component = translateColored(color, args);
            this.key = originalKey;
            return component;
        }
    }

    public enum Configuration implements ILangEntry {
        SEARCH_TYPE_NORMAL("search_type", "normal"),
        SEARCH_TYPE_NORMAL_AUTOFOCUS("search_type", "normal_autofocus"),
        SEARCH_TYPE_SYNC("search_type", "sync"),
        SEARCH_TYPE_SYNC_AUTOFOCUS("search_type", "sync_autofocus"),
        EMC_DISPLAY_POSITION_TOP_LEFT("emc_display_position", "top_left"),
        EMC_DISPLAY_POSITION_TOP_RIGHT("emc_display_position", "top_right"),
        EMC_DISPLAY_POSITION_BOTTOM_LEFT("emc_display_position", "bottom_left"),
        EMC_DISPLAY_POSITION_BOTTOM_RIGHT("emc_display_position", "bottom_right"),
        EDIT_OTHERS_ALCHEMICAL_BOOKS_DISABLED("edit_others_alchemical_books", "disabled"),
        EDIT_OTHERS_ALCHEMICAL_BOOKS_OP_ONLY("edit_others_alchemical_books", "op_only"),
        EDIT_OTHERS_ALCHEMICAL_BOOKS_ENABLED("edit_others_alchemical_books", "enabled"),
        ;

        private String key;

        Configuration(String... path) {
            this.key = net.minecraft.util.Util.makeDescriptionId("configuration", Main.rl(String.join(".", path)));
        }

        @Override
        public String getTranslationKey() {
            return key;
        }

        public IFormattableTextComponent extend(String extension, Object... args) {
            String originalKey = this.key;
            this.key += "." + extension;
            IFormattableTextComponent component = translate(args);
            this.key = originalKey;
            return component;
        }

        public IFormattableTextComponent extendColored(String extension, TextFormatting color, Object... args) {
            String originalKey = this.key;
            this.key += "." + extension;
            IFormattableTextComponent component = translateColored(color, args);
            this.key = originalKey;
            return component;
        }
    }
}
