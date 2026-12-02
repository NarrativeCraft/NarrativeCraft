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
