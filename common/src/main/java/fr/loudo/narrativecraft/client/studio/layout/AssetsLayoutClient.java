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

package fr.loudo.narrativecraft.client.studio.layout;

import fr.loudo.narrativecraft.api.util.NarrativeCraftAPIUtil;
import fr.loudo.narrativecraft.client.studio.NarrativeStudioClient;
import fr.loudo.narrativecraft.util.ModTranslation;
import imgui.ImGui;
import imgui.ImGuiIO;
import imgui.type.ImBoolean;

public class AssetsLayoutClient implements LayoutWindowClient {

    private final ImBoolean visible = new ImBoolean(true);

    @Override
    public void render(ImGuiIO io) {
        if (ImGui.begin(NarrativeCraftAPIUtil.imGuiLabel(title(), id()))) {
            NarrativeStudioClient.getInstance().getAssets().render(io);
        }
        ImGui.end();
    }

    @Override
    public String id() {
        return "###assets";
    }

    @Override
    public String title() {
        return ModTranslation.message("studio.layout.assets").getString();
    }

    @Override
    public boolean isVisible() {
        return visible.get();
    }

    @Override
    public void setVisible(boolean visible) {
        this.visible.set(visible);
    }
}
