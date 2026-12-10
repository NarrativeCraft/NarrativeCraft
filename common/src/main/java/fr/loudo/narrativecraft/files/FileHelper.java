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

import fr.loudo.narrativecraft.NarrativeCraftMod;
import java.io.File;
import java.io.IOException;
import java.net.URI;

public class FileHelper {

    public static File createDirectory(File parent, String name) {
        File directory = new File(parent, name);
        if (!directory.exists()) {
            if (!directory.mkdir()) {
                NarrativeCraftMod.LOGGER.error("Failed to create directory {}", name);
                return null;
            }
        }
        return directory;
    }

    public static File createFile(File parent, String name) {
        return createFile(new File(parent, name));
    }

    public static File createFile(URI uri) {
        return createFile(new File(uri));
    }

    private static File createFile(File file) {
        if (!file.exists()) {
            try {
                if (!file.createNewFile()) {
                    NarrativeCraftMod.LOGGER.error("Failed to create file {}!", file.getAbsolutePath());
                    return null;
                }
            } catch (IOException e) {
                NarrativeCraftMod.LOGGER.error("Failed to create file {}", file.getAbsolutePath(), e);
                return null;
            }
        }
        return file;
    }

    public static boolean deleteDirectory(File directoryToBeDeleted) {
        File[] allContents = directoryToBeDeleted.listFiles();
        if (allContents != null) {
            for (File file : allContents) {
                deleteDirectory(file);
            }
        }
        return directoryToBeDeleted.delete();
    }
}
