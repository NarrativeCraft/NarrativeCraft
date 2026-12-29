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

package fr.loudo.narrativecraft.client;

import fr.loudo.narrativecraft.api.client.NarrativeCraftClientAPI;
import fr.loudo.narrativecraft.api.client.studio.menu.NarrativeMenuRegistryClient;
import fr.loudo.narrativecraft.api.client.studio.property.PropertyRendererRegistryClient;
import fr.loudo.narrativecraft.api.client.studio.shortcut.NarrativeShortcutRegistryClient;
import fr.loudo.narrativecraft.registry.NarrativeMenuRegistryImpl;
import fr.loudo.narrativecraft.registry.NarrativeShortcutRegistryImpl;
import fr.loudo.narrativecraft.registry.PropertyRendererRegistryImpl;

public class NarrativeCraftClientAPIImpl implements NarrativeCraftClientAPI {

    @Override
    public NarrativeMenuRegistryClient menus() {
        return NarrativeMenuRegistryImpl.getInstance();
    }

    @Override
    public NarrativeShortcutRegistryClient shortcuts() {
        return NarrativeShortcutRegistryImpl.getInstance();
    }

    @Override
    public PropertyRendererRegistryClient propertyRenderers() {
        return PropertyRendererRegistryImpl.getInstance();
    }
}
