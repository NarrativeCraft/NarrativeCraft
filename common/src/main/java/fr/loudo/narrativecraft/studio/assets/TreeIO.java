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

package fr.loudo.narrativecraft.studio.assets;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public class TreeIO {

    public static JsonObject serialize(Tree tree) {
        JsonObject object = new JsonObject();
        object.addProperty("name", tree.getName());
        object.addProperty("directory", tree.isDirectory());
        JsonArray child = new JsonArray();
        for (Tree subTree : tree.getChild().stream().sorted(Assets.ORDER).toList()) {
            child.add(serialize(subTree));
        }
        object.add("child", child);
        return object;
    }

    public static Tree deserialize(JsonObject object) {
        String name = object.get("name").getAsString();
        boolean directory = object.get("directory").getAsBoolean();
        Tree tree = new Tree(name, directory);
        for (JsonElement element : object.getAsJsonArray("child")) {
            tree.addChild(deserialize(element.getAsJsonObject()));
        }
        return tree;
    }
}
