package com.bltz.bltzTeams.commands.subcommands;

import com.bltz.bltzTeams.BltzTeams;
import com.bltz.bltzTeams.commands.SubCommand;
import com.bltz.bltzTeams.models.Team;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ListCommand extends SubCommand {

    public ListCommand(BltzTeams plugin) {
        super(plugin);
    }

    @Override
    public String getName() {
        return "list";
    }

    @Override
    public void execute(Player player, String[] args) {
        int page = 1;
        if (args.length > 0) {
            try {
                page = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                plugin.getMessageUtils().sendMsg(player, "usage-list");
                return;
            }
        }
        if (page < 1) {
            plugin.getMessageUtils().sendMsg(player, "usage-list");
            return;
        }

        List<Team> teams = new ArrayList<>(plugin.getTeamManager().getAllTeams());
        teams.sort(Comparator.comparing(Team::getName, String.CASE_INSENSITIVE_ORDER));
        if (teams.isEmpty()) {
            plugin.getMessageUtils().sendMsg(player, "list-empty");
            return;
        }

        int pageSize = 10;
        int totalPages = (int) Math.ceil((double) teams.size() / pageSize);
        if (page > totalPages) page = totalPages;
        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, teams.size());

        plugin.getMessageUtils().sendMsg(player, "list-header",
                "%page%", String.valueOf(page), "%pages%", String.valueOf(totalPages));
        for (int i = start; i < end; i++) {
            Team team = teams.get(i);
            plugin.getMessageUtils().send(player, plugin.getMessageUtils().getRaw("list-entry",
                    "%rank%", String.valueOf(i + 1),
                    "%team%", team.getName(),
                    "%owner%", team.getOwnerName(),
                    "%members%", String.valueOf(team.getMemberCount()),
                    "%points%", String.valueOf(team.getPoints())));
        }
    }
}
