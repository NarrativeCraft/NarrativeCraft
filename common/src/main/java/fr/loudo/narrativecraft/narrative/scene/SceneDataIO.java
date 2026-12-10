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

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import fr.loudo.narrativecraft.util.Position;

public class SceneDataIO {

    private static final Gson GSON = new GsonBuilder().create();

    public static JsonObject serialize(SceneData data) {
        JsonObject object = new JsonObject();
        object.add("lastPos", GSON.toJsonTree(data.getLastPos()));
        return object;
    }

    public static SceneData deserialize(JsonObject object) {
        SceneData data = new SceneData();
        data.setLastPos(GSON.fromJson(object.get("lastPos"), Position.class));
        return data;
    }
}
