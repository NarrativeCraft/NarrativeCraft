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

import fr.loudo.narrativecraft.api.studio.node.property.StringProperty;
import imgui.ImGui;
import imgui.type.ImString;

public class StringPropertyRenderer extends PropertyRenderer<StringProperty> {

    private final ImString input;

    public StringPropertyRenderer(StringProperty property) {
        super(property);
        this.input = new ImString(property.getValue());
        this.input.inputData.isResizable = true;
    }

    @Override
    protected void renderInput() {
        if (ImGui.inputText("##property_" + property.getId(), input)) {
            property.setValue(input.get());
        }
    }
}
