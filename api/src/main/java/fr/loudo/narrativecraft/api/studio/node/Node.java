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

package fr.loudo.narrativecraft.api.studio.node;

import fr.loudo.narrativecraft.api.studio.node.category.Category;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Node {

    private final String id;
    private final String name;
    private final String description;
    private final List<Category> categories = new ArrayList<>();

    public Node(String id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    protected void addCategory(Category category) {
        categories.add(category);
    }

    protected void removeCategory(Category category) {
        categories.remove(category);
    }

    public <T extends Category> T findCategory(Class<T> categoryType) {
        for (Category category : categories) {
            if (categoryType.isInstance(category)) {
                return categoryType.cast(category);
            }
        }
        return null;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public List<Category> getCategories() {
        return Collections.unmodifiableList(categories);
    }
}
