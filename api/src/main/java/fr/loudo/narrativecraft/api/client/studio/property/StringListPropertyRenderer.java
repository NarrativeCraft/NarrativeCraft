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

import fr.loudo.narrativecraft.api.studio.node.property.StringListProperty;
import imgui.ImGui;
import java.util.List;

public class StringListPropertyRenderer extends PropertyRenderer<StringListProperty> {

    public StringListPropertyRenderer(StringListProperty property) {
        super(property);
    }

    @Override
    protected void renderInput() {
        String currentValue = property.getValue();
        if (ImGui.beginCombo("##property_" + property.getId(), currentValue)) {
            List<String> values = property.getValues();
            for (int i = 0; i < values.size(); i++) {
                String value = values.get(i);
                ImGui.pushID(i);
                if (ImGui.selectable(value, value.equals(currentValue))) {
                    property.setValue(value);
                }
                ImGui.popID();
            }
            ImGui.endCombo();
        }
    }
}
