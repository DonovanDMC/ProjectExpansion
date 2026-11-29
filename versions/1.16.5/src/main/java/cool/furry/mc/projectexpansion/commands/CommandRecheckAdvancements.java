package cool.furry.mc.projectexpansion.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import cool.furry.mc.projectexpansion.util.Lang;
import cool.furry.mc.projectexpansion.util.Util;
import moze_intel.projecte.api.ItemInfo;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.command.arguments.EntityArgument;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

// items learned without ever being in an inventory slot (like crafts burned straight from the cursor) didn't count for advancements
public class CommandRecheckAdvancements {
    public static LiteralArgumentBuilder<CommandSource> getArguments() {
        return Commands.literal("recheckadvancements")
            .requires(Permissions.KNOWLEDGE_RECHECK_ADVANCEMENTS)
            .executes(ctx -> execute(ctx, ctx.getSource().getPlayerOrException()))
            .then(Commands.argument("player", EntityArgument.player())
                .executes(ctx -> execute(ctx, EntityArgument.getPlayer(ctx, "player")))
            );
    }

    private static int execute(CommandContext<CommandSource> ctx, ServerPlayerEntity player) {
        CommandSource source = ctx.getSource();
        boolean isSelf = source.getEntity() instanceof ServerPlayerEntity && source.getEntity().getUUID().equals(player.getUUID());
        @Nullable IKnowledgeProvider provider = Util.getKnowledgeProvider(player);
        if (provider == null) {
            source.sendFailure(Lang.FAILED_TO_GET_KNOWLEDGE_PROVIDER.translateColored(TextFormatting.RED, player.getDisplayName()));
            return 0;
        }
        // copied, as granting an advancement can run rewards that change the knowledge
        List<ItemInfo> knowledge = new ArrayList<>(provider.getKnowledge());
        if (knowledge.isEmpty()) {
            if (isSelf) source.sendFailure(Lang.Commands.KNOWLEDGE_RECHECK_ADVANCEMENTS_FAIL_SELF.translateColored(TextFormatting.RED));
            else source.sendFailure(Lang.Commands.KNOWLEDGE_RECHECK_ADVANCEMENTS_FAIL.translateColored(TextFormatting.RED, player.getDisplayName()));
            return 0;
        }

        int before = completedAdvancements(player);
        for (ItemInfo info : knowledge) {
            ItemStack stack = info.createStack();
            if (!stack.isEmpty()) CriteriaTriggers.INVENTORY_CHANGED.trigger(player, player.inventory, stack);
        }
        int completed = completedAdvancements(player) - before;

        StringTextComponent items = new StringTextComponent(String.valueOf(knowledge.size()));
        StringTextComponent advancements = new StringTextComponent(String.valueOf(completed));
        if (isSelf) source.sendSuccess(Lang.Commands.KNOWLEDGE_RECHECK_ADVANCEMENTS_SUCCESS_SELF.translateColored(TextFormatting.GREEN, items, advancements), false);
        else source.sendSuccess(Lang.Commands.KNOWLEDGE_RECHECK_ADVANCEMENTS_SUCCESS.translateColored(TextFormatting.GREEN, items, player.getDisplayName(), advancements), true);
        return completed;
    }

    private static int completedAdvancements(ServerPlayerEntity player) {
        int count = 0;
        for (Advancement advancement : player.server.getAdvancements().getAllAdvancements()) {
            // recipe unlocks are advancements too, but without a display
            if (advancement.getDisplay() != null && player.getAdvancements().getOrStartProgress(advancement).isDone()) count++;
        }
        return count;
    }
}
