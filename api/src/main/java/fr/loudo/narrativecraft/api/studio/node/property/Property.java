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

package fr.loudo.narrativecraft.api.studio.node.property;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * A typed value stored in a category, with a stable identifier, display name, and default value.
 * Subclasses define how the value is serialized to and loaded from JSON.
 */
public abstract class Property<T> {

    protected final String id;
    protected final T defaultValue;
    protected String name;
    protected T value;

    public Property(String id, String name, T defaultValue) {
        this.id = id;
        this.name = name;
        this.defaultValue = defaultValue;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public T getDefaultValue() {
        return defaultValue;
    }

    public T getValue() {
        return value;
    }

    public void setValue(T value) {
        this.value = value;
    }

    /**
     * Serializes the current value into a JSON object.
     */
    public abstract JsonObject save();

    /**
     * Loads the property value from a JSON element.
     */
    public abstract void load(JsonElement jsonElement);
}
