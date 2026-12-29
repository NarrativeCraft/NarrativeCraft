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

package fr.loudo.narrativecraft.api.client;

import fr.loudo.narrativecraft.api.client.studio.menu.NarrativeMenuRegistryClient;
import fr.loudo.narrativecraft.api.client.studio.property.PropertyRendererRegistryClient;
import fr.loudo.narrativecraft.api.client.studio.shortcut.NarrativeShortcutRegistryClient;

/**
 * Client side entry point of the NarrativeCraft API, get it with
 * {@link fr.loudo.narrativecraft.api.NarrativeCraftAPI#client()}.
 */
public interface NarrativeCraftClientAPI {

    /**
     * @return the registry where to register your studio menu bar menus
     */
    NarrativeMenuRegistryClient menus();

    /**
     * @return the registry where to register your studio keyboard shortcuts
     */
    NarrativeShortcutRegistryClient shortcuts();

    /**
     * @return the registry where to register your property renderers, used to display
     * your own property types in the studio inspector
     */
    PropertyRendererRegistryClient propertyRenderers();
}
