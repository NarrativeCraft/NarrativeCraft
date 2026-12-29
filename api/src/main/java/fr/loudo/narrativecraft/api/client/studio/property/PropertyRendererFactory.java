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

package fr.loudo.narrativecraft.api.client.studio.property;

import fr.loudo.narrativecraft.api.studio.node.property.Property;

/**
 * Creates the renderer of a property.
 * <p>
 * A new renderer is created for each property instance, so it can hold its own
 * ImGui state such as input buffers.
 *
 * @param <P> type of the property rendered
 */
@FunctionalInterface
public interface PropertyRendererFactory<P extends Property<?>> {

    /**
     * @param property property to render
     * @return a new renderer for this property
     */
    PropertyRenderer<P> create(P property);
}
