package com.bltz.bltzTeams.commands.subcommands;

import com.bltz.bltzTeams.BltzTeams;
import com.bltz.bltzTeams.commands.SubCommand;
import com.bltz.bltzTeams.models.Team;
import org.bukkit.entity.Player;

import java.util.List;

public class TopCommand extends SubCommand {

    public TopCommand(BltzTeams plugin) {
        super(plugin);
    }

    @Override
    public String getName() {
        return "top";
    }

    @Override
    public void execute(Player player, String[] args) {
        int limit = 10;
        if (args.length > 0) {
            try {
                limit = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                plugin.getMessageUtils().sendMsg(player, "usage-top");
                return;
            }
        }
        limit = Math.max(1, Math.min(limit, 10));

        List<Team> teams = plugin.getTeamManager().getTeamsByPoints();
        if (teams.isEmpty()) {
            plugin.getMessageUtils().sendMsg(player, "top-empty");
            return;
        }
        plugin.getMessageUtils().sendMsg(player, "top-header");
        for (int i = 0; i < Math.min(limit, teams.size()); i++) {
            Team team = teams.get(i);
            plugin.getMessageUtils().send(player, plugin.getMessageUtils().getRaw("top-entry",
                    "%rank%", String.valueOf(i + 1),
                    "%team%", team.getName(),
                    "%points%", String.valueOf(team.getPoints()),
                    "%members%", String.valueOf(team.getMemberCount())));
        }
    }
}
