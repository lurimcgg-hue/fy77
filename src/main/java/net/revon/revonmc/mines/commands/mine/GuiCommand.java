package net.revon.revonmc.mines.commands.mine;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.command.SubCommand;
import net.revon.revonmc.mines.utils.message.Message;

public class GuiCommand extends SubCommand {

    public GuiCommand(RevonMines plugin) {
        super(plugin, "gui", Message.GUI_USAGE, Message.GUI_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.executes(ctx -> {
            // TODO: Port menu system from legacy
            Message.GUI_DISABLED.send(player(ctx));
            return Command.SINGLE_SUCCESS;
        });
    }
}
