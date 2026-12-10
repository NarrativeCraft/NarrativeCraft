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

import fr.loudo.narrativecraft.NarrativeCraftMod;
import fr.loudo.narrativecraft.api.client.studio.menu.NarrativeMenuClient;
import fr.loudo.narrativecraft.api.util.NarrativeCraftAPIUtil;
import fr.loudo.narrativecraft.client.imgui.ImGuiRenderableClient;
import fr.loudo.narrativecraft.client.studio.NarrativeStudioClient;
import fr.loudo.narrativecraft.registry.NarrativeMenuRegistryImpl;
import imgui.ImGui;
import imgui.ImGuiIO;
import imgui.flag.ImGuiCol;
import java.util.ArrayList;
import java.util.List;

public class NarrativeStudioMenuBarClient implements ImGuiRenderableClient {

    private final List<MenuState> menus = new ArrayList<>();
    private boolean loaded;

    @Override
    public void render(ImGuiIO io) {
        if (!loaded) {
            loadMenus();
        }
        if (!ImGui.beginMainMenuBar()) return;
        ImGui.textColored(ImGui.getColorU32(ImGuiCol.CheckMark), NarrativeCraftMod.MOD_NAME);
        for (MenuState state : menus) {
            renderMenu(state);
        }
        ImGui.endMainMenuBar();
        NarrativeStudioClient.getInstance().getTabsManager().renderTabsBar();
    }

    private void loadMenus() {
        loaded = true;
        for (NarrativeMenuClient menu : NarrativeMenuRegistryImpl.getInstance().freeze()) {
            menus.add(new MenuState(menu));
        }
    }

    private void renderMenu(MenuState state) {
        if (!ImGui.beginMenu(state.label(), !state.disabled)) return;
        try {
            state.menu.render();
        } catch (Exception | LinkageError e) {
            NarrativeCraftMod.LOGGER.error(
                    "Menu {} crashed and is disabled until the game restarts", state.menu.id(), e);
            state.disabled = true;
        } finally {
            ImGui.endMenu();
        }
    }

    private static final class MenuState {
        private final NarrativeMenuClient menu;
        private boolean disabled;

        private MenuState(NarrativeMenuClient menu) {
            this.menu = menu;
        }

        private String label() {
            return NarrativeCraftAPIUtil.imGuiLabel(
                    menu.title().getString(), menu.id().toString());
        }
    }
}
