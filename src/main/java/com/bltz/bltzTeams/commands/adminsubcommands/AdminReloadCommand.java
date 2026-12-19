package com.bltz.bltzTeams.commands.adminsubcommands;

import com.bltz.bltzTeams.BltzTeams;
import com.bltz.bltzTeams.commands.AdminSubCommand;
import org.bukkit.entity.Player;

public class AdminReloadCommand extends AdminSubCommand {

    public AdminReloadCommand(BltzTeams plugin) {
        super(plugin);
    }

    @Override
    public String getName() {
        return "reload";
    }

    @Override
    public void execute(Player player, String[] args) {
        try {
            plugin.reloadPlugin();
            plugin.getMessageUtils().sendMsg(player, "reload-success");
        } catch (RuntimeException e) {
            plugin.getLogger().severe("Reload failed: " + e.getMessage());
            plugin.getMessageUtils().sendMsg(player, "reload-failed");
        }
    }
}
