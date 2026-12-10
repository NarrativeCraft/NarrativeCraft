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

package fr.loudo.narrativecraft.api.client.studio.assets;

/**
 * Registry of the icons displayed next to the files of the assets tree, by file extension.
 */
public interface TreeIconFileRegistry {

    /**
     * Register the icon displayed for the files with this extension.
     *
     * @param extension file extension, with its leading dot (e.g. {@code ".nc_scene"})
     * @param icon icon from {@link fr.loudo.narrativecraft.api.util.Icons}
     * @throws IllegalArgumentException if an icon is already registered for this extension
     */
    void register(String extension, String icon);
}
