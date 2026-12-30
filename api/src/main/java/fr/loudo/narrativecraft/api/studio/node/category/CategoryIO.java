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

package fr.loudo.narrativecraft.api.studio.node.category;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import fr.loudo.narrativecraft.api.NarrativeCraftAPI;
import fr.loudo.narrativecraft.api.studio.node.property.Property;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.Identifier;

// TODO: Make this typesafe
/**
 * Serializes categories and their properties to JSON and deserializes JSON into new category instances.
 */
public class CategoryIO {

    /**
     * Serializes a category, its properties, and all of its subcategories.
     */
    public JsonObject serialize(Category category) {
        JsonObject object = new JsonObject();
        object.addProperty("id", category.getId().toString());

        JsonObject properties = new JsonObject();
        for (Property<?> property : category.getProperties()) {
            JsonObject saved = property.save().getAsJsonObject();
            for (Map.Entry<String, JsonElement> entry : saved.entrySet()) {
                properties.add(entry.getKey(), entry.getValue());
            }
        }
        object.add("properties", properties);

        JsonArray subCategories = new JsonArray();
        for (Category subCategory : category.getSubCategories()) {
            subCategories.add(serialize(subCategory));
        }
        object.add("subCategories", subCategories);
        return object;
    }

    /**
     * Creates a category through the category registry and loads its properties and subcategories.
     *
     * <p>If the JSON contains a {@code subCategories} array, the category's default subcategories
     * are replaced by those from the array.
     */
    public Category deserialize(JsonObject object) {
        Identifier id = Identifier.parse(object.get("id").getAsString());
        Category category = NarrativeCraftAPI.server().categories().create(id);

        JsonObject properties = object.getAsJsonObject("properties");
        if (properties != null) {
            for (Property<?> property : category.getProperties()) {
                JsonElement value = properties.get(property.getId());
                if (value != null) {
                    property.load(value);
                }
            }
        }

        JsonArray subCategories = object.getAsJsonArray("subCategories");
        if (subCategories != null) {
            for (Category subCategory : List.copyOf(category.getSubCategories())) {
                category.removeSubCategory(subCategory);
            }
            for (JsonElement element : subCategories) {
                category.addSubCategory(deserialize(element.getAsJsonObject()));
            }
        }
        return category;
    }
}
