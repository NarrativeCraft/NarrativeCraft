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
import org.jspecify.annotations.Nullable;

/**
 * Registry of the studio property renderers, use it to set how your own
 * {@link Property} types are displayed in the inspector.
 * <p>
 * Register your renderers during your client initialization: the registry is locked
 * the first time the studio opens.
 */
public interface PropertyRendererRegistryClient {

    /**
     * Registers the renderer factory of a property type.
     * <p>
     * Uses the closest registered type of the class hierarchy, so registering a
     * renderer for {@link Property} also covers every property type without its own
     * renderer.
     *
     * @param propertyType type of the property to render
     * @param factory factory creating a renderer for each property of this type
     * @param <P> type of the property rendered
     * @throws IllegalArgumentException if a renderer is already registered for this property type
     * @throws IllegalStateException if the studio has already been opened
     */
    <P extends Property<?>> void register(Class<P> propertyType, PropertyRendererFactory<P> factory);

    /**
     * Creates the renderer of a property, using the factory of its exact type or of
     * its closest registered superclass.
     *
     * @param property property to render
     * @return a new renderer for this property, or {@code null} if no renderer is registered for its type
     */
    @Nullable
    PropertyRenderer<?> createRenderer(Property<?> property);
}
