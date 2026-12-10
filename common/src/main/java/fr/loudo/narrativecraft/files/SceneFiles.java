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

import com.google.gson.*;
import fr.loudo.narrativecraft.NarrativeCraftMod;
import fr.loudo.narrativecraft.api.files.FileData;
import fr.loudo.narrativecraft.api.files.FileDataIO;
import fr.loudo.narrativecraft.narrative.scene.Scene;
import fr.loudo.narrativecraft.narrative.scene.SceneIO;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.annotation.Nullable;

public class SceneFiles implements FileData<Scene> {

    public static final String FORMAT = ".nc_scene";

    private final File narrativeFolder;

    public SceneFiles(File narrativeFolder) {
        this.narrativeFolder = narrativeFolder;
    }

    public boolean save(Scene scene, @Nullable Path path) {
        return write(scene, sceneFile(scene, path));
    }

    public boolean write(Scene scene, File file) {
        Gson gson = new Gson();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            gson.toJson(io().write(scene), writer);
        } catch (JsonIOException | IOException e) {
            NarrativeCraftMod.LOGGER.error("Failed to save scene {}", file, e);
            return false;
        }
        return true;
    }

    public Scene restore(Path path) {
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            return io().read(json);
        } catch (IOException | JsonParseException | IllegalStateException e) {
            NarrativeCraftMod.LOGGER.error("Failed to read scene {}", path, e);
            return null;
        }
    }

    private File sceneFile(String sceneName, @Nullable Path path) {
        String fileName = sceneName + FORMAT;
        String relative = path == null ? fileName : path.resolve(fileName).toString();
        return FileHelper.createFile(narrativeFolder, relative);
    }

    private File sceneFile(Scene scene, @Nullable Path path) {
        return sceneFile(scene.getName(), path);
    }

    @Override
    public FileDataIO<Scene> io() {
        return new SceneIO();
    }
}
