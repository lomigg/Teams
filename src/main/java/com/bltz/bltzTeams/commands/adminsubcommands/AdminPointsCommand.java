package com.bltz.bltzTeams.commands.adminsubcommands;

import com.bltz.bltzTeams.BltzTeams;
import com.bltz.bltzTeams.commands.AdminSubCommand;
import com.bltz.bltzTeams.models.Team;
import org.bukkit.entity.Player;

public class AdminPointsCommand extends AdminSubCommand {

    public AdminPointsCommand(BltzTeams plugin) {
        super(plugin);
    }

    @Override
    public String getName() {
        return "points";
    }

    @Override
    public void execute(Player player, String[] args) {
        if (args.length < 2) {
            plugin.getMessageUtils().sendMsg(player, "usage-admin-points");
            return;
        }
        Team team = plugin.getTeamManager().getTeamByName(args[0]);
        if (team == null) {
            plugin.getMessageUtils().sendMsg(player, "team-not-found", "%team%", args[0]);
            return;
        }

        long amount;
        try {
            amount = Long.parseLong(args[1]);
        } catch (NumberFormatException e) {
            plugin.getMessageUtils().sendMsg(player, "usage-admin-points");
            return;
        }
        plugin.getTeamManager().addPoints(team, amount);
        plugin.getMessageUtils().sendMsg(player, "admin-points-success",
                "%team%", team.getName(), "%points%", String.valueOf(team.getPoints()));
    }
}
