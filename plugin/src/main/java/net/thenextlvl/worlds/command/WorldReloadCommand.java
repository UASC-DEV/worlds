package net.thenextlvl.worlds.command;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.thenextlvl.worlds.WorldsPlugin;
import net.thenextlvl.worlds.command.brigadier.SimpleCommand;
import org.jspecify.annotations.NullMarked;

@NullMarked
final class WorldReloadCommand extends SimpleCommand {
    private WorldReloadCommand(final WorldsPlugin plugin) {
        super(plugin, "reload", "worlds.command.reload");
    }

    public static ArgumentBuilder<CommandSourceStack, ?> create(final WorldsPlugin plugin) {
        final var command = new WorldReloadCommand(plugin);
        return command.create().executes(command);
    }

    @Override
    public int run(final CommandContext<CommandSourceStack> context) {
        plugin.portalLinks().reload();
        plugin.bundle().sendMessage(context.getSource().getSender(), "world.reload");
        return SINGLE_SUCCESS;
    }
}
