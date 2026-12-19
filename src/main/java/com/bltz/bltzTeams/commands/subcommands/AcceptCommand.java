package com.bltz.bltzTeams.commands.subcommands;

import com.bltz.bltzTeams.BltzTeams;
import com.bltz.bltzTeams.commands.SubCommand;
import com.bltz.bltzTeams.models.Team;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;

public class AcceptCommand extends SubCommand {

    public AcceptCommand(BltzTeams plugin) {
        super(plugin);
    }

    @Override
    public String getName() {
        return "accept";
    }

    @Override
    public void execute(Player player, String[] args) {
        String teamName = args.length > 0 ? args[0] : null;
        if (teamName == null) {
            Map<UUID, Long> invites = plugin.getInviteManager().getInvites(player.getUniqueId());
            if (invites.isEmpty()) {
                plugin.getMessageUtils().sendMsg(player, "not-invited");
                return;
            }
            UUID teamId = invites.keySet().iterator().next();
            Team team = plugin.getTeamManager().getTeamById(teamId);
            if (team == null) {
                plugin.getInviteManager().removeInvite(player.getUniqueId(), teamId);
                plugin.getMessageUtils().sendMsg(player, "not-invited");
                return;
            }
            teamName = team.getName();
        }
        new JoinCommand(plugin).execute(player, new String[]{teamName});
    }
}
