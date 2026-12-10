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

package fr.loudo.narrativecraft.api.client.studio.menu;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * A menu of the NarrativeCraft studio menu bar.
 * <p>
 * The studio opens and closes the menu, the menu only draws its items with ImGui
 * ({@code ImGui.menuItem}, submenus with {@code ImGui.beginMenu}/{@code ImGui.endMenu}...).
 */
public interface NarrativeMenuClient {

    /**
     * @return the unique id of the menu, namespaced with your mod id (e.g. {@code myaddon:tools}).
     */
    Identifier id();

    /**
     * @return the name displayed on the menu bar
     */
    Component title();

    /**
     * Draws the menu content, called every frame while the menu is open.
     * <p>
     * Never call {@code ImGui.beginMenu}/{@code ImGui.endMenu} for this menu, the studio already does it.
     * If this method throws, it logs an error and the menu is disabled until the game restarts.
     */
    void render();
}
