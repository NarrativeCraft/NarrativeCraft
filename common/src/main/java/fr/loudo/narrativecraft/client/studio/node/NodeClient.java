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

package fr.loudo.narrativecraft.client.studio.node;

import fr.loudo.narrativecraft.api.studio.node.Node;
import fr.loudo.narrativecraft.api.studio.node.category.Category;
import fr.loudo.narrativecraft.api.studio.node.property.Property;
import fr.loudo.narrativecraft.client.studio.property.PropertyRenderersClient;
import imgui.ImGui;

public class NodeClient extends Node {

    private final PropertyRenderersClient propertyRenderers = new PropertyRenderersClient();

    public NodeClient(String id, String name, String description) {
        super(id, name, description);
    }

    public void renderInspector() {
        ImGui.pushID(getId());
        try {
            for (Category category : getCategories()) {
                renderCategory(category);
            }
        } finally {
            ImGui.popID();
        }
    }

    private void renderCategory(Category category) {
        ImGui.pushID(category.getId());
        try {
            for (Property<?> property : category.getProperties()) {
                propertyRenderers.render(property);
            }
            for (Category subCategory : category.getSubCategories()) {
                renderCategory(subCategory);
            }
        } finally {
            ImGui.popID();
        }
    }
}
