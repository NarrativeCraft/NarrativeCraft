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

import java.io.IOException;
import java.nio.file.Path;
import javax.annotation.Nullable;

/**
 * Saves and restores a type of data to and from its file on disk.
 * <p>
 * This class only handles the file side (where the file is, reading, writing).
 * Converting the data to JSON and back is done by its {@link #io()}.
 *
 * @param <T> type of the data stored in the file
 */
public interface FileData<T> {

    /**
     * Writes the data to its file, creating it if it doesn't exist yet.
     *
     * @param target data to save
     * @param path folder where to save the file, or {@code null} to save it at its default location
     * @return {@code true} if the file was written, {@code false} if it failed
     * @throws IOException if writing the file failed and the implementation doesn't handle it itself
     */
    boolean save(T target, @Nullable Path path) throws IOException;

    /**
     * Reads the data back from a file written by {@link #save}.
     *
     * @param path path of the file to read
     * @return the data read from the file, or {@code null} if the file couldn't be read or parsed
     */
    T restore(Path path);

    /**
     * @return the serializer converting the data to the JSON stored in the file and back
     */
    FileDataIO<T> io();
}
