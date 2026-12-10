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

package fr.loudo.narrativecraft.files;

import fr.loudo.narrativecraft.NarrativeCraftMod;
import fr.loudo.narrativecraft.narrative.scene.Scene;
import fr.loudo.narrativecraft.narrative.scene.SceneIO;
import fr.loudo.narrativecraft.network.S2CSceneData;
import fr.loudo.narrativecraft.util.Util;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class FileDeletionService {

    private static final FileDeletionService INSTANCE = new FileDeletionService();

    public record Result(FileOperationStatus status, List<CustomPacketPayload> clientUpdates) {}

    private FileDeletionService() {}

    public static FileDeletionService getInstance() {
        return INSTANCE;
    }

    public Result delete(String path, boolean isDir) {
        List<CustomPacketPayload> clientUpdates = new ArrayList<>();
        File target = NarrativeFiles.resolveByRelative(path);
        if (target == null
                || !target.exists()
                || target.isDirectory() != isDir
                || target.equals(NarrativeFiles.resolveByRelative(""))) {
            return new Result(FileOperationStatus.INVALID, clientUpdates);
        }
        return new Result(deleteRecursively(target.toPath(), clientUpdates), clientUpdates);
    }

    private FileOperationStatus deleteRecursively(Path root, List<CustomPacketPayload> clientUpdates) {
        List<Path> paths;
        try (Stream<Path> walk = Files.walk(root)) {
            paths = walk.sorted(Comparator.reverseOrder()).toList();
        } catch (IOException e) {
            NarrativeCraftMod.LOGGER.error("Failed to list the content of {}", root, e);
            return FileOperationStatus.FAILED;
        }
        for (Path path : paths) {
            FileOperationStatus status = deleteEntry(path, clientUpdates);
            if (status != FileOperationStatus.SUCCESS) return status;
        }
        return FileOperationStatus.SUCCESS;
    }

    private FileOperationStatus deleteEntry(Path path, List<CustomPacketPayload> clientUpdates) {
        if (Files.isDirectory(path)) return deleteFile(path);
        return switch (Util.getFileExtension(path.getFileName().toString())) {
            case SceneFiles.FORMAT -> deleteScene(path, clientUpdates);
            default -> deleteFile(path);
        };
    }

    private FileOperationStatus deleteScene(Path path, List<CustomPacketPayload> clientUpdates) {
        Scene scene = NarrativeFiles.getInstance().getSceneFiles().restore(path);
        FileOperationStatus status = deleteFile(path);
        if (status == FileOperationStatus.SUCCESS && scene != null) {
            clientUpdates.add(new S2CSceneData(new SceneIO().write(scene).toString(), true));
        }
        return status;
    }

    private FileOperationStatus deleteFile(Path path) {
        try {
            Files.delete(path);
            return FileOperationStatus.SUCCESS;
        } catch (IOException e) {
            NarrativeCraftMod.LOGGER.error("Failed to delete {}", path, e);
            return FileOperationStatus.FAILED;
        }
    }
}
