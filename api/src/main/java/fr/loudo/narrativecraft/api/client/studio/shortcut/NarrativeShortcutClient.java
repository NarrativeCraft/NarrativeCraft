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

package fr.loudo.narrativecraft.api.client.studio.shortcut;

import java.util.Objects;
import net.minecraft.resources.Identifier;

/**
 * A keyboard shortcut of the NarrativeCraft studio, triggered wherever the focus is in the studio.
 * <p>
 * A text field being edited keeps the shortcuts it uses itself (e.g. {@code Ctrl+Z} undoes the typing).
 */
public interface NarrativeShortcutClient {

    /**
     * @return the unique id of the shortcut, namespaced with your mod id (e.g. {@code myaddon:export}).
     */
    Identifier id();

    /**
     * @return the ImGui key chord: a key combined with its modifiers,
     * e.g. {@code ImGuiKey.ImGuiMod_Ctrl | ImGuiKey.N}
     */
    int chord();

    /**
     * Called once when the shortcut is pressed.
     * <p>
     * If this method throws, it logs an error and the shortcut is disabled until the game restarts.
     */
    void run();

    /**
     * Creates a shortcut running {@code action} when pressed.
     */
    static NarrativeShortcutClient of(Identifier id, int chord, Runnable action) {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(action, "action");
        return new NarrativeShortcutClient() {
            @Override
            public Identifier id() {
                return id;
            }

            @Override
            public int chord() {
                return chord;
            }

            @Override
            public void run() {
                action.run();
            }
        };
    }
}
