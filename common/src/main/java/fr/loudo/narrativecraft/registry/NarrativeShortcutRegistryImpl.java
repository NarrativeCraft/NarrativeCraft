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

package fr.loudo.narrativecraft.registry;

import fr.loudo.narrativecraft.NarrativeCraftMod;
import fr.loudo.narrativecraft.api.client.studio.shortcut.NarrativeShortcutClient;
import fr.loudo.narrativecraft.api.client.studio.shortcut.NarrativeShortcutRegistryClient;
import imgui.ImGui;
import imgui.flag.ImGuiKey;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public class NarrativeShortcutRegistryImpl implements NarrativeShortcutRegistryClient {

    private static final NarrativeShortcutRegistryImpl INSTANCE = new NarrativeShortcutRegistryImpl();

    private final Map<Identifier, NarrativeShortcutClient> shortcuts = new LinkedHashMap<>();
    private final Map<Identifier, String> hints = new HashMap<>();
    private boolean frozen;

    private NarrativeShortcutRegistryImpl() {}

    @Override
    public synchronized void register(NarrativeShortcutClient shortcut) {
        Objects.requireNonNull(shortcut, "shortcut");
        Identifier id = Objects.requireNonNull(shortcut.id(), "shortcut id");
        if (id.getNamespace().equals(NarrativeCraftMod.MOD_ID)) {
            throw new IllegalArgumentException(
                    "Cannot register shortcut " + id + ": the namespace " + NarrativeCraftMod.MOD_ID + " is reserved");
        }
        add(shortcut);
    }

    /**
     * Registers a NarrativeCraft shortcut.
     */
    public synchronized void registerBuiltIn(NarrativeShortcutClient shortcut) {
        add(shortcut);
    }

    private void add(NarrativeShortcutClient shortcut) {
        Identifier id = shortcut.id();
        int chord = shortcut.chord();
        if (frozen) {
            throw new IllegalStateException(
                    "Cannot register shortcut " + id + ": shortcuts must be registered before the studio opens");
        }
        if (shortcuts.containsKey(id)) {
            throw new IllegalArgumentException("A shortcut with the id " + id + " is already registered");
        }
        if ((chord & ~ImGuiKey.ImGuiMod_Mask_) == ImGuiKey.None) {
            throw new IllegalArgumentException("Cannot register shortcut " + id + ": its chord has no key");
        }
        for (NarrativeShortcutClient other : shortcuts.values()) {
            if (other.chord() == chord) {
                throw new IllegalArgumentException(
                        "Cannot register shortcut " + id + ": its chord is already used by " + other.id());
            }
        }
        shortcuts.put(id, shortcut);
    }

    @Override
    public synchronized @Nullable String hint(Identifier id) {
        NarrativeShortcutClient shortcut = shortcuts.get(id);
        if (shortcut == null) return null;
        if (ImGui.getCurrentContext().isNotValidPtr()) {
            throw new IllegalStateException("Cannot get the hint of shortcut " + id + ": ImGui is not initialized yet");
        }
        return hints.computeIfAbsent(id, key -> chordName(shortcut.chord()));
    }

    /**
     * Locks the registry, then returns the shortcuts in registration order.
     */
    public synchronized List<NarrativeShortcutClient> freeze() {
        frozen = true;
        return List.copyOf(shortcuts.values());
    }

    // imgui-java does not bind ImGui::GetKeyChordName
    private static String chordName(int chord) {
        StringBuilder name = new StringBuilder();
        if ((chord & ImGuiKey.ImGuiMod_Ctrl) != 0) name.append("Ctrl+");
        if ((chord & ImGuiKey.ImGuiMod_Shift) != 0) name.append("Shift+");
        if ((chord & ImGuiKey.ImGuiMod_Alt) != 0) name.append("Alt+");
        if ((chord & ImGuiKey.ImGuiMod_Super) != 0) name.append("Super+");
        return name.append(ImGui.getKeyName(chord & ~ImGuiKey.ImGuiMod_Mask_)).toString();
    }

    public static NarrativeShortcutRegistryImpl getInstance() {
        return INSTANCE;
    }
}
