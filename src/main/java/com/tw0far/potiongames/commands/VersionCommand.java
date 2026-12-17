package com.tw0far.potiongames.commands;

import com.tw0far.potiongames.PotionGamesX;
import com.tw0far.potiongames.models.Messages;
import com.tw0far.potiongames.util.PluginVersion;
import com.tw0far.potiongames.util.UpdateChecker;
import com.tw0far.potiongames.util.UpdateInstaller;
import org.bukkit.command.CommandSender;

/**
 * /pg version [download] - Show version info, check for updates and optionally
 * download the update into plugins/update.
 */
public class VersionCommand implements ICommand {
    private final PotionGamesX plugin;

    public VersionCommand(PotionGamesX plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getName() {
        return "version";
    }

    @Override
    public String getPermission() {
        return "pg.version";
    }


    @Override
    public boolean execute(CommandSender sender, String[] args) {
        String currentVersion = plugin.getPluginMeta().getVersion();
        sender.sendMessage(Messages.VersionCurrent(currentVersion));
        boolean downloadRequested = args.length >= 2 && args[1].equalsIgnoreCase("download");
        if (args.length >= 2 && !downloadRequested) {
            sender.sendMessage(Messages.CommandHelpText("version"));
            return true;
        }
        UpdateChecker checker = new UpdateChecker(plugin);
        checker.getRelease(release -> {
            if (release == null) {
                sender.sendMessage(Messages.UpdateCheckerError());
                return;
            }
            if (!PluginVersion.isNewer(release.tag(), currentVersion)) {
                sender.sendMessage(Messages.UpdateNotAvailable());
                return;
            }
            sender.sendMessage(Messages.UpdateAvailable(currentVersion, release.tag()));
            if (release.downloadUrl() != null) {
                sender.sendMessage(Messages.UpdateLink(release.downloadUrl()));
            }
            if (!downloadRequested) {
                if (release.downloadUrl() != null) {
                    sender.sendMessage(Messages.UpdateDownloadHint());
                }
                return;
            }
            if (release.downloadUrl() == null) {
                sender.sendMessage(Messages.UpdateDownloadFailed(Messages.UpdateNoDownloadText()));
                return;
            }
            checker.download(release, result -> {
                if (result.ok()) {
                    sender.sendMessage(Messages.UpdateDownloaded(release.tag()));
                } else if (result.status() == UpdateInstaller.Status.CHECKSUM_MISMATCH) {
                    sender.sendMessage(Messages.UpdateChecksumMismatch());
                } else {
                    sender.sendMessage(Messages.UpdateDownloadFailed(
                        result.detail() == null ? result.status().name() : result.detail()));
                }
            });
        });
        return true;
    }

    @Override
    public String getUsage() {
        return Messages.CommandHelpText("version");
    }
}
