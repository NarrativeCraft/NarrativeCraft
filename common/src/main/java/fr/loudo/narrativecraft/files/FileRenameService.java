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
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.annotation.Nullable;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class FileRenameService {

    private static final FileRenameService INSTANCE = new FileRenameService();

    public record Result(
            FileOperationStatus status, @Nullable CustomPacketPayload clientUpdate) {
        private static Result of(FileOperationStatus status) {
            return new Result(status, null);
        }
    }

    private FileRenameService() {}

    public static FileRenameService getInstance() {
        return INSTANCE;
    }

    public Result rename(String path, String newName) {
        if (path.isEmpty() || !NarrativeFiles.isValidName(newName)) return Result.of(FileOperationStatus.INVALID);
        File source = NarrativeFiles.resolveByRelative(path);
        if (source == null || !source.exists()) return Result.of(FileOperationStatus.INVALID);
        if (source.getName().equals(newName)) return Result.of(FileOperationStatus.SUCCESS);

        Path from = source.toPath();
        Path to = from.resolveSibling(newName);
        if (source.isDirectory()) return Result.of(move(from, to));

        String extension = Util.getFileExtension(source);
        if (!extension.equals(Util.getFileExtension(newName))) return Result.of(FileOperationStatus.EXTENSION_CHANGED);

        return switch (extension) {
            case SceneFiles.FORMAT -> renameScene(from, to);
            default -> Result.of(move(from, to));
        };
    }

    private Result renameScene(Path from, Path to) {
        String sceneName = baseName(to);
        if (sceneName.isEmpty()) return Result.of(FileOperationStatus.INVALID);

        SceneFiles sceneFiles = NarrativeFiles.getInstance().getSceneFiles();
        Scene scene = sceneFiles.restore(from);
        if (scene == null) return Result.of(FileOperationStatus.FAILED);

        FileOperationStatus status = move(from, to);
        if (status != FileOperationStatus.SUCCESS) return Result.of(status);

        scene.setName(sceneName);
        if (!sceneFiles.write(scene, to.toFile())) {
            rollback(from, to);
            return Result.of(FileOperationStatus.FAILED);
        }
        return new Result(
                FileOperationStatus.SUCCESS,
                new S2CSceneData(new SceneIO().write(scene).toString(), false));
    }

    private String baseName(Path file) {
        String name = file.getFileName().toString();
        return name.substring(0, name.length() - Util.getFileExtension(name).length());
    }

    private FileOperationStatus move(Path from, Path to) {
        try {
            if (Files.exists(to) && Files.isSameFile(from, to)) {
                Path temp = from.resolveSibling(from.getFileName() + ".temp");
                Files.move(from, temp);
                Files.move(temp, to);
            } else {
                Files.move(from, to);
            }
            return FileOperationStatus.SUCCESS;
        } catch (FileAlreadyExistsException e) {
            return FileOperationStatus.ALREADY_EXISTS;
        } catch (IOException e) {
            NarrativeCraftMod.LOGGER.error("Failed to rename {} to {}", from, to.getFileName(), e);
            return FileOperationStatus.FAILED;
        }
    }

    private void rollback(Path from, Path to) {
        try {
            Files.move(to, from);
        } catch (IOException e) {
            NarrativeCraftMod.LOGGER.error("Failed to roll back the rename of {} to {}", from, to, e);
        }
    }
}
