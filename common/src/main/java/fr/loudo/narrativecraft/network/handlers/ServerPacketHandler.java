/*
* NarrativeCraft - Create narrative games with Minecraft.
* Copyright (C) 2027 LOUDO and contributors
*
* This program is free software: you can redistribute it and/or modify
* it under the terms of the GNU General Public License as published by
* the Free Software Foundation, either version 3 of the License, or
* (at your option) any later version.
*
* This program is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
* GNU General Public License for more details.
*
* You should have received a copy of the GNU General Public License
* along with this program. If not, see <http://www.gnu.org/licenses/>.
*/

package fr.loudo.narrativecraft.network.handlers;

import com.google.common.hash.Hashing;
import com.google.gson.JsonParser;
import fr.loudo.narrativecraft.NarrativeCraftMod;
import fr.loudo.narrativecraft.client.network.*;
import fr.loudo.narrativecraft.files.FileDeletionService;
import fr.loudo.narrativecraft.files.FileRenameService;
import fr.loudo.narrativecraft.files.NarrativeFiles;
import fr.loudo.narrativecraft.files.SceneFiles;
import fr.loudo.narrativecraft.log.PlayerActionLogger;
import fr.loudo.narrativecraft.narrative.scene.Scene;
import fr.loudo.narrativecraft.network.S2CInitTree;
import fr.loudo.narrativecraft.network.S2CToast;
import fr.loudo.narrativecraft.platform.Services;
import fr.loudo.narrativecraft.registry.FileActionRegistryImpl;
import fr.loudo.narrativecraft.studio.NarrativeStudio;
import fr.loudo.narrativecraft.studio.assets.TreeIO;
import fr.loudo.narrativecraft.util.ModTranslation;
import fr.loudo.narrativecraft.util.Util;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.BiConsumer;
import net.minecraft.server.ServerTickRateManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

public class ServerPacketHandler {

    public static void freezeWorld(C2SFreezeWorld packet, ServerPlayer player) {
        if (!hasPermission(player)) return;
        ServerTickRateManager tickRateManager = player.level().getServer().tickRateManager();
        if (packet.state()) {
            if (tickRateManager.isSprinting()) tickRateManager.stopSprinting(player.createCommandSourceStack());
            if (tickRateManager.isSteppingForward()) tickRateManager.stopStepping();
        }
        tickRateManager.setFrozen(packet.state());
    }

    public static void studioToggle(C2SStudioToggle packet, ServerPlayer player) {
        if (!hasPermission(player)) return;
        if (!packet.isEntering()) {
            NarrativeStudio.getInstance().removePlayer(player);
            return;
        }
        NarrativeStudio.getInstance().addPlayer(player);
    }

    public static void requestTree(C2SRequestTree packet, ServerPlayer player) {
        if (!hasPermission(player)) return;
        String treeJson = TreeIO.serialize(
                        NarrativeFiles.getInstance().getAssets().generateTree())
                .toString();
        String assetsHash =
                Hashing.sha256().hashString(treeJson, StandardCharsets.UTF_8).toString();
        // if no files/directory name were edited server side, no need to send the tree again (saves bandwidth, mostly
        // for big projects tho but still worth adding)
        if (!assetsHash.equals(packet.assetsHash())) {
            Services.PACKET.sendToPlayer(player, new S2CInitTree(treeJson));
        }
    }

    public static void saveScene(C2SSaveScene packet, ServerPlayer player) {
        if (!hasPermission(player)) return;
        SceneFiles sceneFiles = NarrativeFiles.getInstance().getSceneFiles();
        Scene scene;
        try {
            scene = sceneFiles
                    .io()
                    .read(JsonParser.parseString(packet.sceneJson()).getAsJsonObject());
        } catch (RuntimeException e) {
            NarrativeCraftMod.LOGGER.error(
                    "Received an invalid scene from {}", player.getName().getString(), e);
            return;
        }
        File directory = NarrativeFiles.resolveByRelative(packet.directory());
        if (!NarrativeFiles.isValidName(scene.getName()) || directory == null || !directory.isDirectory()) {
            refuse(player, "save scene " + scene.getName(), packet.directory());
            return;
        }
        Path relative = packet.directory().isEmpty() ? null : Path.of(packet.directory());
        if (!sceneFiles.save(scene, relative)) return;
        NarrativeFiles.refreshTreeForPlayer(player);
    }

    public static void requestOpenFile(C2SRequestOpenFile packet, ServerPlayer player) {
        if (!hasPermission(player)) return;
        File file = NarrativeFiles.resolveByRelative(packet.path());
        if (file == null || !file.isFile()) {
            refuse(player, "open file", packet.path());
            return;
        }
        BiConsumer<ServerPlayer, String> action =
                FileActionRegistryImpl.getInstance().getAction(Util.getFileExtension(file));
        if (action == null) return;
        try {
            action.accept(player, Files.readString(file.toPath()));
        } catch (IOException e) {
            NarrativeCraftMod.LOGGER.error("Failed to open file {}!", file.getName());
        }
    }

    public static void requestFileCreation(C2SRequestFileCreation packet, ServerPlayer player) {
        if (!hasPermission(player)) return;
        String relativePath = packet.parent() + "/" + packet.name();
        File parent = NarrativeFiles.resolveByRelative(packet.parent());
        String kind = packet.isDir() ? "folder" : "file";
        if (!NarrativeFiles.isValidName(packet.name()) || parent == null || !parent.isDirectory()) {
            refuse(player, "create " + (packet.isDir() ? "directory" : "file"), relativePath);
            toastError(player, "studio.assets.create_failed.invalid", packet.name());
            return;
        }
        File file = new File(parent, packet.name());
        if (file.exists()) {
            toastError(player, "studio.assets.already_exists." + kind, packet.name());
            return;
        }

        boolean created;
        if (packet.isDir()) {
            created = file.mkdir();
            if (created) {
                PlayerActionLogger.log(player, "Created directory {}", relativePath);
            }
        } else {
            try {
                created = file.createNewFile();
            } catch (IOException e) {
                NarrativeCraftMod.LOGGER.error("Failed to create file {}!", file.getName());
                created = false;
            }
        }
        if (!created) {
            toastError(player, "studio.assets.create_failed." + kind, packet.name());
            return;
        }

        NarrativeFiles.refreshTreeForPlayer(player);
    }

    public static void requestFileRename(C2SRequestFileRename packet, ServerPlayer player) {
        if (!hasPermission(player)) return;

        File source = NarrativeFiles.resolveByRelative(packet.path());
        String kind = source != null && source.isDirectory() ? "folder" : "file";
        FileRenameService.Result result = FileRenameService.getInstance().rename(packet.path(), packet.newName());
        switch (result.status()) {
            case SUCCESS -> {
                PlayerActionLogger.log(player, "Renamed {} to {}", packet.path(), packet.newName());
                if (result.clientUpdate() != null) {
                    Services.PACKET.sendToPlayer(player, result.clientUpdate());
                }
                NarrativeFiles.refreshTreeForPlayer(player);
            }
            case INVALID -> {
                refuse(player, "rename to " + packet.newName(), packet.path());
                toastError(player, "studio.assets.rename_failed.invalid", packet.newName());
            }
            case EXTENSION_CHANGED -> toastError(player, "studio.assets.rename_failed.extension", packet.newName());
            case ALREADY_EXISTS -> toastError(player, "studio.assets.already_exists." + kind, packet.newName());
            case FAILED -> toastError(player, "studio.assets.rename_failed." + kind, packet.newName());
        }
    }

    public static void requestFileMove(C2SRequestFileMove packet, ServerPlayer player) {
        if (!hasPermission(player)) return;

        File source = NarrativeFiles.resolveByRelative(packet.sourcePath());
        File target = NarrativeFiles.resolveByRelative(packet.targetDirPath());
        String kind = source != null && source.isDirectory() ? "folder" : "file";
        if (source == null
                || !source.exists()
                || target == null
                || !target.isDirectory()
                || !NarrativeFiles.isValidName(source.getName())) {
            refuse(player, "move", packet.sourcePath());
            toastError(player, "studio.assets.move_failed.invalid", packet.sourcePath());
            return;
        }
        Path from = source.toPath();
        Path to = target.toPath().resolve(source.getName());
        if (to.startsWith(from)) {
            refuse(player, "move into itself", packet.sourcePath());
            return;
        }
        try {
            Files.move(from, to);
        } catch (FileAlreadyExistsException e) {
            toastError(player, "studio.assets.already_exists." + kind, source.getName());
            return;
        } catch (IOException e) {
            NarrativeCraftMod.LOGGER.error("Failed to move {} to {}", from, to, e);
            toastError(player, "studio.assets.move_failed." + kind, source.getName());
            return;
        }
        PlayerActionLogger.log(player, "Moved {} to {}", packet.sourcePath(), packet.targetDirPath());
        NarrativeFiles.refreshTreeForPlayer(player);
    }

    public static void requestFileDeletion(C2SRequestFileDeletion packet, ServerPlayer player) {
        if (!hasPermission(player)) return;

        String kind = packet.isDir() ? "folder" : "file";
        FileDeletionService.Result result = FileDeletionService.getInstance().delete(packet.path(), packet.isDir());
        result.clientUpdates().forEach(update -> Services.PACKET.sendToPlayer(player, update));
        switch (result.status()) {
            case SUCCESS -> PlayerActionLogger.log(player, "Deleted {}", packet.path());
            case INVALID -> {
                refuse(player, "delete", packet.path());
                toastError(player, "studio.assets.delete_failed.invalid", packet.path());
            }
            case FAILED -> toastError(player, "studio.assets.delete_failed." + kind, packet.path());
        }
        NarrativeFiles.refreshTreeForPlayer(player);
    }

    private static void toastError(ServerPlayer player, String translationKey, Object... args) {
        Services.PACKET.sendToPlayer(player, S2CToast.error(ModTranslation.message(translationKey, args)));
    }

    private static boolean hasPermission(ServerPlayer player) {
        if (player.permissions().hasPermission(Permissions.COMMANDS_MODERATOR)) return true;
        return false;
    }

    private static void refuse(ServerPlayer player, String action, String path) {
        NarrativeCraftMod.LOGGER.warn(
                "Refused to {} for {}: invalid path {}",
                action,
                player.getName().getString(),
                path);
    }
}
