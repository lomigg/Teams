package com.bltz.bltzTeams.commands.subcommands;

import com.bltz.bltzTeams.BltzTeams;
import com.bltz.bltzTeams.commands.SubCommand;
import com.bltz.bltzTeams.models.Team;
import org.bukkit.entity.Player;

public class PointsCommand extends SubCommand {

    public PointsCommand(BltzTeams plugin) {
        super(plugin);
    }

    @Override
    public String getName() {
        return "points";
    }

    @Override
    public void execute(Player player, String[] args) {
        Team team = plugin.getTeamManager().getTeamByPlayer(player.getUniqueId());
        if (team == null) {
            plugin.getMessageUtils().sendMsg(player, "not-in-team");
            return;
        }
        int rank = plugin.getTeamManager().getTeamsByPoints().indexOf(team) + 1;
        plugin.getMessageUtils().sendMsg(player, "points-show",
                "%team%", team.getName(),
                "%points%", String.valueOf(team.getPoints()),
                "%rank%", String.valueOf(rank));
    }
}
