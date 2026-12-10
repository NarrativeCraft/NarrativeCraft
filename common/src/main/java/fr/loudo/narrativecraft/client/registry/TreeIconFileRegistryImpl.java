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

package fr.loudo.narrativecraft.client.registry;

import fr.loudo.narrativecraft.api.client.studio.assets.TreeIconFileRegistry;
import fr.loudo.narrativecraft.api.util.Icons;
import fr.loudo.narrativecraft.files.SceneFiles;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class TreeIconFileRegistryImpl implements TreeIconFileRegistry {

    private static final TreeIconFileRegistryImpl INSTANCE = new TreeIconFileRegistryImpl();

    private final Map<String, String> icons = new HashMap<>();

    private TreeIconFileRegistryImpl() {}

    public static void initialize() {
        INSTANCE.register(SceneFiles.FORMAT, Icons.CLAPPERBOARD);
    }

    @Override
    public synchronized void register(String extension, String icon) {
        Objects.requireNonNull(extension, "extension");
        Objects.requireNonNull(icon, "icon");
        if (icons.putIfAbsent(extension.toLowerCase(), icon) != null) {
            throw new IllegalArgumentException(
                    "An icon is already registered for the extension " + extension.toLowerCase());
        }
    }

    /**
     * Returns the icon registered for this extension, or {@code null} if there is none.
     */
    public synchronized String getIcon(String extension) {
        return icons.get(extension);
    }

    public static TreeIconFileRegistryImpl getInstance() {
        return INSTANCE;
    }
}
