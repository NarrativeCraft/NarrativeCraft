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

import fr.loudo.narrativecraft.network.S2CInitTree;
import fr.loudo.narrativecraft.platform.Services;
import fr.loudo.narrativecraft.studio.assets.TreeIO;
import java.io.File;
import java.io.IOException;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerPlayer;

public class NarrativeFiles {

    public static final String DEFAULT_FORMAT = ".json";

    private static final NarrativeFiles INSTANCE = new NarrativeFiles();

    private File narrativeFolder;
    private SceneFiles sceneFiles;
    private AssetsFile assetsFile;

    @Nullable
    public static File resolveByRelative(String relativePath) {
        if (relativePath.indexOf('\0') >= 0) return null;
        try {
            File root = INSTANCE.narrativeFolder.getCanonicalFile();
            File target = new File(root, relativePath).getCanonicalFile();
            return target.toPath().startsWith(root.toPath()) ? target : null;
        } catch (IOException e) {
            return null;
        }
    }

    public static boolean isValidName(String name) {
        return !name.isBlank()
                && !name.equals(".")
                && !name.equals("..")
                && name.chars().noneMatch(c -> c == '/' || c == '\\' || c == '\0');
    }

    /**
     * Refresh the assets tree for a player while in studio mode
     * @param player the player to refresh the tree
     */
    public static void refreshTreeForPlayer(ServerPlayer player) {
        Services.PACKET.sendToPlayer(
                player,
                new S2CInitTree(TreeIO.serialize(
                                NarrativeFiles.getInstance().getAssets().generateTree())
                        .toString()));
    }

    private NarrativeFiles() {}

    public void init(File worldDirectory) {
        narrativeFolder = FileHelper.createDirectory(worldDirectory, "narrativecraft");
        sceneFiles = new SceneFiles(narrativeFolder);
        assetsFile = new AssetsFile(narrativeFolder);
    }

    public File getNarrativeFolder() {
        return narrativeFolder;
    }

    public SceneFiles getSceneFiles() {
        return sceneFiles;
    }

    public AssetsFile getAssets() {
        return assetsFile;
    }

    public static NarrativeFiles getInstance() {
        return INSTANCE;
    }
}
