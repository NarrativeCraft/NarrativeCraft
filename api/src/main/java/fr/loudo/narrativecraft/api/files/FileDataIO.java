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

package fr.loudo.narrativecraft.api.files;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

/**
 * Versioned JSON serializer of a type of data, used by {@link FileData}.
 * <p>
 * Every JSON written gets a {@value #VERSION_KEY} key holding the current {@link #version()}.
 * When reading, this version is given to {@link #deserialize} so old files can still be loaded
 * after the format changes: bump {@link #version()} and handle the older versions there.
 *
 * @param <T> type of the data to serialize
 */
public abstract class FileDataIO<T> {

    /**
     * Key of the format version in the JSON, reserved: {@link #serialize} must not use it.
     */
    public static final String VERSION_KEY = "version";

    /**
     * @return the current format version, to increase every time the JSON format changes
     */
    protected abstract int version();

    /**
     * Converts the data to JSON, in the current format.
     *
     * @param data data to convert
     * @return the JSON of the data, without the {@value #VERSION_KEY} key
     */
    protected abstract JsonObject serialize(T data);

    /**
     * Converts back JSON written by {@link #serialize}, in the current format or an older one.
     *
     * @param object JSON to convert, still containing the {@value #VERSION_KEY} key
     * @param version format version of the JSON, never higher than {@link #version()}
     * @return the data read from the JSON
     */
    protected abstract T deserialize(JsonObject object, int version);

    /**
     * Converts the data to JSON and adds the {@value #VERSION_KEY} key in first position.
     *
     * @param data data to convert
     * @return the JSON to write to the file
     * @throws IllegalStateException if {@link #serialize} used the reserved {@value #VERSION_KEY} key
     */
    public final JsonObject write(T data) {
        JsonObject content = serialize(data);
        if (content.has(VERSION_KEY)) {
            throw new IllegalStateException("\"" + VERSION_KEY + "\" is a reserved key");
        }
        JsonObject root = new JsonObject();
        root.addProperty(VERSION_KEY, version());
        content.entrySet().forEach(e -> root.add(e.getKey(), e.getValue()));
        return root;
    }

    /**
     * Checks the {@value #VERSION_KEY} key of the JSON then converts it back with {@link #deserialize}.
     *
     * @param json JSON read from the file
     * @return the data read from the JSON
     * @throws JsonParseException if the {@value #VERSION_KEY} key is missing, or if the file was written
     *     by a newer format version than {@link #version()}
     */
    public final T read(JsonObject json) {
        if (!json.has(VERSION_KEY)) {
            throw new JsonParseException("Missing \"" + VERSION_KEY + "\" key");
        }
        int fileVersion = json.get(VERSION_KEY).getAsInt();
        if (fileVersion > version()) {
            throw new JsonParseException("File version " + fileVersion + " is newer than supported " + version());
        }
        return deserialize(json, fileVersion);
    }
}
