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

import fr.loudo.narrativecraft.api.studio.node.property.Property;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.resources.Identifier;

/**
 * A uniquely identified group of properties that can contain nested categories.
 *
 * <p>Subclasses populate their properties and nested categories through the protected mutators.
 */
public abstract class Category {

    private final Identifier id;
    private final String name;
    private final List<Category> subCategories = new ArrayList<>();
    private final List<Property<?>> properties = new ArrayList<>();

    public Category(Identifier id, String name) {
        this.id = id;
        this.name = name;
    }

    public Identifier getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /**
     * Returns an unmodifiable view of the direct subcategories.
     */
    public List<Category> getSubCategories() {
        return Collections.unmodifiableList(subCategories);
    }

    /**
     * Returns an unmodifiable view of the properties.
     */
    public List<Property<?>> getProperties() {
        return Collections.unmodifiableList(properties);
    }

    protected void addSubCategory(Category subCategory) {
        subCategories.add(subCategory);
    }

    protected void removeSubCategory(Category subCategory) {
        subCategories.remove(subCategory);
    }

    protected void addProperty(Property<?> property) {
        properties.add(property);
    }

    protected void removeProperty(Property<?> property) {
        properties.remove(property);
    }

    /**
     * Returns the first direct subcategory of the requested type, or {@code null} if none exists.
     */
    public <T extends Category> T findSubCategory(Class<T> categoryType) {
        for (Category subCategory : subCategories) {
            if (categoryType.isInstance(subCategory)) {
                return categoryType.cast(subCategory);
            }
        }
        return null;
    }

    /**
     * Returns the property with the given ID and requested type, or {@code null} if none exists.
     */
    public <T extends Property<?>> T findProperty(String id, Class<T> propertyType) {
        for (Property<?> property : properties) {
            if (property.getId().equals(id) && propertyType.isInstance(property)) {
                return propertyType.cast(property);
            }
        }
        return null;
    }
}
