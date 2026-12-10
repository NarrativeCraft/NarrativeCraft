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

/**
 * Registry of the studio menu bar, use it to add your own {@link NarrativeMenuClient}.
 * <p>
 * Register your menus during your client initialization: the registry is locked
 * the first time the studio opens.
 */
public interface NarrativeMenuRegistryClient {

    /**
     * Register your menu. It is listed in the menu bar after the NarrativeCraft menus, in registration order.
     *
     * @param menu menu to register
     * @throws IllegalArgumentException if a menu with the same id is already registered,
     * or if its id uses the {@code narrativecraft} namespace
     * @throws IllegalStateException if the studio has already been opened
     */
    void register(NarrativeMenuClient menu);
}
