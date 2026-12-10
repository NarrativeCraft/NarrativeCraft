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
