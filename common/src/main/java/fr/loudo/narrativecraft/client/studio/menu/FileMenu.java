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

package fr.loudo.narrativecraft.client.studio.menu;

import fr.loudo.narrativecraft.api.client.studio.menu.NarrativeMenuClient;
import fr.loudo.narrativecraft.client.studio.NarrativeStudioClient;
import fr.loudo.narrativecraft.client.studio.shortcut.StudioShortcutsClient;
import fr.loudo.narrativecraft.util.ModTranslation;
import fr.loudo.narrativecraft.util.Util;
import imgui.ImGui;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class FileMenu implements NarrativeMenuClient {
    @Override
    public Identifier id() {
        return Util.buildId("menu.file");
    }

    @Override
    public Component title() {
        return ModTranslation.message("studio.menu.file");
    }

    @Override
    public void render() {
        if (ImGui.menuItem(
                ModTranslation.message("ui.save").getString(),
                StudioShortcutsClient.hint(StudioShortcutsClient.SAVE))) {
            StudioShortcutsClient.SAVE.run();
        }
        ImGui.menuItem(ModTranslation.message("studio.menu.file.export").getString());
        ImGui.menuItem(ModTranslation.message("studio.menu.file.settings").getString());
        if (ImGui.menuItem(
                ModTranslation.message("studio.menu.file.close_studio").getString())) {
            NarrativeStudioClient.getInstance().close();
        }
    }
}
