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

package fr.loudo.narrativecraft.client.studio.shortcut;

import fr.loudo.narrativecraft.NarrativeCraftMod;
import fr.loudo.narrativecraft.api.client.studio.shortcut.NarrativeShortcutClient;
import fr.loudo.narrativecraft.client.imgui.ImGuiRenderableClient;
import fr.loudo.narrativecraft.registry.NarrativeShortcutRegistryImpl;
import imgui.ImGui;
import imgui.ImGuiIO;
import java.util.ArrayList;
import java.util.List;

public class NarrativeStudioShortcutsClient implements ImGuiRenderableClient {

    // ImGuiInputFlags_RouteGlobal, imgui-java has no ImGuiInputFlags class
    private static final int ROUTE_GLOBAL = 1 << 12;

    private final List<ShortcutState> shortcuts = new ArrayList<>();
    private boolean loaded;

    @Override
    public void render(ImGuiIO io) {
        if (!loaded) {
            loadShortcuts();
        }
        for (ShortcutState state : shortcuts) {
            if (state.disabled || !ImGui.shortcut(state.shortcut.chord(), ROUTE_GLOBAL)) continue;
            try {
                state.shortcut.run();
            } catch (Exception | LinkageError e) {
                NarrativeCraftMod.LOGGER.error(
                        "Shortcut {} crashed and is disabled until the game restarts", state.shortcut.id(), e);
                state.disabled = true;
            }
        }
    }

    private void loadShortcuts() {
        loaded = true;
        for (NarrativeShortcutClient shortcut :
                NarrativeShortcutRegistryImpl.getInstance().freeze()) {
            shortcuts.add(new ShortcutState(shortcut));
        }
    }

    private static final class ShortcutState {
        private final NarrativeShortcutClient shortcut;
        private boolean disabled;

        private ShortcutState(NarrativeShortcutClient shortcut) {
            this.shortcut = shortcut;
        }
    }
}
