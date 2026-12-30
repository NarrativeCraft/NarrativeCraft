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

package fr.loudo.narrativecraft.api.studio.node.category;

import java.util.function.Supplier;
import net.minecraft.resources.Identifier;

/**
 * Registry of category factories, keyed by category identifier.
 */
public interface CategoryRegistry {

    /**
     * Registers the factory used to create categories with the given identifier.
     *
     * @throws IllegalArgumentException if the identifier is already registered
     */
    void register(Identifier id, Supplier<? extends Category> factory);

    /**
     * Creates a new category using the factory registered for the given identifier.
     *
     * @throws IllegalArgumentException if no category is registered for the identifier
     */
    Category create(Identifier id);
}
