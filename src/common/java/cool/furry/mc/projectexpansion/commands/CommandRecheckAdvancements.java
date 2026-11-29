package cool.furry.mc.projectexpansion.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import cool.furry.mc.projectexpansion.util.Lang;
import cool.furry.mc.projectexpansion.util.Platform;
import cool.furry.mc.projectexpansion.util.Util;
import moze_intel.projecte.api.ItemInfo;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

// items learned without ever being in an inventory slot (like crafts burned straight from the cursor) didn't count for advancements
public class CommandRecheckAdvancements {
    public static LiteralArgumentBuilder<CommandSourceStack> getArguments() {
        return Commands.literal("recheckadvancements")
            .requires(Permissions.KNOWLEDGE_RECHECK_ADVANCEMENTS)
            .executes(ctx -> execute(ctx, ctx.getSource().getPlayerOrException()))
            .then(Commands.argument("player", EntityArgument.player())
                .executes(ctx -> execute(ctx, EntityArgument.getPlayer(ctx, "player")))
            );
    }

    private static int execute(CommandContext<CommandSourceStack> ctx, ServerPlayer player) {
        CommandSourceStack source = ctx.getSource();
        boolean isSelf = source.getEntity() instanceof ServerPlayer self && self.getUUID().equals(player.getUUID());
        @Nullable IKnowledgeProvider provider = Util.getKnowledgeProvider(player);
        if (provider == null) {
            source.sendFailure(Lang.FAILED_TO_GET_KNOWLEDGE_PROVIDER.translateColored(ChatFormatting.RED, player.getDisplayName()));
            return 0;
        }
        // copied, as granting an advancement can run rewards that change the knowledge
        List<ItemInfo> knowledge = new ArrayList<>(provider.getKnowledge());
        if (knowledge.isEmpty()) {
            if (isSelf) source.sendFailure(Lang.Commands.KNOWLEDGE_RECHECK_ADVANCEMENTS_FAIL_SELF.translateColored(ChatFormatting.RED));
            else source.sendFailure(Lang.Commands.KNOWLEDGE_RECHECK_ADVANCEMENTS_FAIL.translateColored(ChatFormatting.RED, player.getDisplayName()));
            return 0;
        }

        int before = completedAdvancements(player);
        for (ItemInfo info : knowledge) {
            ItemStack stack = info.createStack();
            if (!stack.isEmpty()) CriteriaTriggers.INVENTORY_CHANGED.trigger(player, player.getInventory(), stack);
        }
        int completed = completedAdvancements(player) - before;

        if (isSelf) Platform.sendSuccess(source, () -> Lang.Commands.KNOWLEDGE_RECHECK_ADVANCEMENTS_SUCCESS_SELF.translateColored(ChatFormatting.GREEN, Platform.literal(String.valueOf(knowledge.size())), Platform.literal(String.valueOf(completed))), false);
        else Platform.sendSuccess(source, () -> Lang.Commands.KNOWLEDGE_RECHECK_ADVANCEMENTS_SUCCESS.translateColored(ChatFormatting.GREEN, Platform.literal(String.valueOf(knowledge.size())), player.getDisplayName(), Platform.literal(String.valueOf(completed))), true);
        return completed;
    }

    private static int completedAdvancements(ServerPlayer player) {
        int count = 0;
        // Advancement before 1.20.2, AdvancementHolder after
        for (var advancement : player.server.getAdvancements().getAllAdvancements()) {
            if (Platform.hasDisplay(advancement) && player.getAdvancements().getOrStartProgress(advancement).isDone()) count++;
        }
        return count;
    }
}
