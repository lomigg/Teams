package com.bltz.bltzTeams.commands.subcommands;

import com.bltz.bltzTeams.BltzTeams;
import com.bltz.bltzTeams.commands.SubCommand;
import com.bltz.bltzTeams.models.Team;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.UUID;

public class MembersCommand extends SubCommand {

    public MembersCommand(BltzTeams plugin) {
        super(plugin);
    }

    @Override
    public String getName() {
        return "members";
    }

    @Override
    public void execute(Player player, String[] args) {
        if (args.length < 1) {
            plugin.getMessageUtils().sendMsg(player, "usage-members");
            return;
        }
        Team team = plugin.getTeamManager().getTeamByName(args[0]);
        if (team == null) {
            plugin.getMessageUtils().sendMsg(player, "team-not-found", "%team%", args[0]);
            return;
        }

        plugin.getMessageUtils().sendMsg(player, "members-header", "%team%", team.getName());
        for (UUID memberId : team.getMembers()) {
            OfflinePlayer member = Bukkit.getOfflinePlayer(memberId);
            String name = member.getName() != null ? member.getName() : memberId.toString();
            String role = team.isOwner(memberId) ? "[Owner]" : "[Member]";
            plugin.getMessageUtils().send(player, plugin.getMessageUtils().getRaw("members-entry",
                    "%player%", name, "%role%", role));
        }
    }
}
