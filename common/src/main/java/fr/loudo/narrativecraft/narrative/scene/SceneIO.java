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

package fr.loudo.narrativecraft.narrative.scene;

import com.google.gson.JsonObject;
import fr.loudo.narrativecraft.api.files.FileDataIO;
import java.util.UUID;

public class SceneIO extends FileDataIO<Scene> {

    @Override
    protected int version() {
        return 1;
    }

    @Override
    protected JsonObject serialize(Scene data) {
        JsonObject object = new JsonObject();
        object.addProperty("id", data.getId().toString());
        object.addProperty("name", data.getName());
        object.add("data", SceneDataIO.serialize(data.getData()));
        return object;
    }

    @Override
    protected Scene deserialize(JsonObject object, int version) {
        UUID id = UUID.fromString(object.get("id").getAsString());
        String name = object.get("name").getAsString();
        SceneData sceneData =
                object.has("data") ? SceneDataIO.deserialize(object.getAsJsonObject("data")) : new SceneData();
        return new Scene(id, name, sceneData);
    }
}
