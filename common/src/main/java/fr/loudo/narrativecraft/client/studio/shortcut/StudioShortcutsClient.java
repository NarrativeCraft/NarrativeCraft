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

import fr.loudo.narrativecraft.api.client.studio.shortcut.NarrativeShortcutClient;
import fr.loudo.narrativecraft.client.network.C2SRequestTree;
import fr.loudo.narrativecraft.client.studio.NarrativeStudioClient;
import fr.loudo.narrativecraft.platform.Services;
import fr.loudo.narrativecraft.registry.NarrativeShortcutRegistryImpl;
import fr.loudo.narrativecraft.util.Util;
import imgui.flag.ImGuiKey;
import net.minecraft.resources.Identifier;

public final class StudioShortcutsClient {

    public static final NarrativeShortcutClient SAVE =
            register(Util.buildId("shortcut.save"), ImGuiKey.ImGuiMod_Ctrl | ImGuiKey.S, () -> {
                NarrativeStudioClient.getInstance().getTabsManager().save();
            });

    public static final NarrativeShortcutClient UNDO =
            register(Util.buildId("shortcut.undo"), ImGuiKey.ImGuiMod_Ctrl | ImGuiKey.Z, () -> {});
    public static final NarrativeShortcutClient REDO =
            register(Util.buildId("shortcut.redo"), ImGuiKey.ImGuiMod_Ctrl | ImGuiKey.Y, () -> {});
    public static final NarrativeShortcutClient NEW =
            register(Util.buildId("shortcut.new"), ImGuiKey.ImGuiMod_Ctrl | ImGuiKey.N, () -> {
                NarrativeStudioClient.getInstance().getTabsManager().openNew();
            });
    public static final NarrativeShortcutClient REFRESH =
            register(Util.buildId("shortcut.refresh"), ImGuiKey.ImGuiMod_Ctrl | ImGuiKey.R, () -> {
                Services.PACKET.sendToServer(new C2SRequestTree(
                        NarrativeStudioClient.getInstance().getAssets().getHash()));
            });

    private StudioShortcutsClient() {}

    private static NarrativeShortcutClient register(Identifier id, int chord, Runnable action) {
        NarrativeShortcutClient shortcut = NarrativeShortcutClient.of(id, chord, action);
        NarrativeShortcutRegistryImpl.getInstance().registerBuiltIn(shortcut);
        return shortcut;
    }

    public static void initialize() {}

    public static String hint(NarrativeShortcutClient shortcut) {
        return NarrativeShortcutRegistryImpl.getInstance().hint(shortcut.id());
    }
}
