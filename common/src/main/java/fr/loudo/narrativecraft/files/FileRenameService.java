/*
 * NarrativeCraft - Create narrative games inside Minecraft. No coding, no game engine, only text and logic.
 * Copyright (c) 2026 LOUDO and contributors
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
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
