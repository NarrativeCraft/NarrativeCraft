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

import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/**
 * Registry of the studio keyboard shortcuts, use it to add your own {@link NarrativeShortcutClient}.
 * <p>
 * Register your shortcuts during your client initialization: the registry is locked
 * the first time the studio opens.
 */
public interface NarrativeShortcutRegistryClient {

    /**
     * Register your shortcut.
     *
     * @param shortcut shortcut to register
     * @throws IllegalArgumentException if a shortcut with the same id or the same chord is already registered,
     * if its chord has no key, or if its id uses the {@code narrativecraft} namespace
     * @throws IllegalStateException if the studio has already been opened
     */
    void register(NarrativeShortcutClient shortcut);

    /**
     * Text to display next to a menu item triggering the same action,
     * e.g. {@code ImGui.menuItem(label, shortcuts.hint(id))}.
     * <p>
     * Call it while rendering the studio: the key names come from ImGui.
     *
     * @param id id of a registered shortcut
     * @return the chord as text (e.g. {@code Ctrl+Shift+N}), or null if no shortcut has this id
     * @throws IllegalStateException if ImGui is not initialized yet
     */
    @Nullable
    String hint(Identifier id);
}
