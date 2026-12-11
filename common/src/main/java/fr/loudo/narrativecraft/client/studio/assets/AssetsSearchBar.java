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

package fr.loudo.narrativecraft.client.studio.assets;

import fr.loudo.narrativecraft.api.util.Icons;
import fr.loudo.narrativecraft.util.ModTranslation;
import imgui.ImGui;
import imgui.type.ImString;

public class AssetsSearchBar {

    private final ImString buffer = new ImString(256);

    public void render(float refreshWidth) {
        String filter = getFilter();
        float reserved = refreshWidth + ImGui.getStyle().getItemSpacingX();
        if (!filter.isEmpty()) {
            reserved += ImGui.calcTextSizeX(Icons.XMARK)
                    + ImGui.getStyle().getFramePaddingX() * 2
                    + ImGui.getStyle().getItemSpacingX();
        }
        ImGui.setNextItemWidth(ImGui.getContentRegionAvailX() - reserved);
        ImGui.inputTextWithHint(
                "##assets_search",
                ModTranslation.message("studio.assets.search.placeholder").getString(),
                buffer);
        if (!filter.isEmpty()) {
            ImGui.sameLine();
            if (ImGui.button(Icons.XMARK)) {
                buffer.clear();
            }
        }
    }

    public String getFilter() {
        return buffer.get().strip().toLowerCase();
    }
}
