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
import fr.loudo.narrativecraft.api.client.studio.menu.NarrativeMenuClient;
import fr.loudo.narrativecraft.api.client.studio.menu.NarrativeMenuRegistryClient;
import fr.loudo.narrativecraft.client.studio.menu.EditMenu;
import fr.loudo.narrativecraft.client.studio.menu.FileMenu;
import fr.loudo.narrativecraft.client.studio.menu.HelpMenu;
import fr.loudo.narrativecraft.client.studio.menu.WindowsMenu;
import java.util.*;
import net.minecraft.resources.Identifier;

public class NarrativeMenuRegistryImpl implements NarrativeMenuRegistryClient {

    private static final NarrativeMenuRegistryImpl INSTANCE = new NarrativeMenuRegistryImpl();

    private final Map<Identifier, NarrativeMenuClient> builtInMenus = new LinkedHashMap<>();
    private final Map<Identifier, NarrativeMenuClient> addonMenus = new LinkedHashMap<>();
    private boolean frozen;

    private NarrativeMenuRegistryImpl() {}

    public static void initialize() {
        INSTANCE.registerBuiltIn(new FileMenu());
        INSTANCE.registerBuiltIn(new EditMenu());
        INSTANCE.registerBuiltIn(new WindowsMenu());
        INSTANCE.registerBuiltIn(new HelpMenu());
    }

    @Override
    public synchronized void register(NarrativeMenuClient menu) {
        Objects.requireNonNull(menu, "menu");
        Identifier id = Objects.requireNonNull(menu.id(), "menu id");
        if (id.getNamespace().equals(NarrativeCraftMod.MOD_ID)) {
            throw new IllegalArgumentException(
                    "Cannot register menu " + id + ": the namespace " + NarrativeCraftMod.MOD_ID + " is reserved");
        }
        add(addonMenus, menu);
    }

    /**
     * Registers a NarrativeCraft menu, listed before every addon menu.
     */
    public synchronized void registerBuiltIn(NarrativeMenuClient menu) {
        add(builtInMenus, menu);
    }

    private void add(Map<Identifier, NarrativeMenuClient> menus, NarrativeMenuClient menu) {
        Identifier id = menu.id();
        if (frozen) {
            throw new IllegalStateException(
                    "Cannot register menu " + id + ": menus must be registered before the studio opens");
        }
        if (builtInMenus.containsKey(id) || addonMenus.containsKey(id)) {
            throw new IllegalArgumentException("A menu with the id " + id + " is already registered");
        }
        menus.put(id, menu);
    }

    /**
     * Locks the registry, then returns the built-in menus followed by the addon menus, in registration order.
     */
    public synchronized List<NarrativeMenuClient> freeze() {
        frozen = true;
        List<NarrativeMenuClient> menus = new ArrayList<>(builtInMenus.values());
        menus.addAll(addonMenus.values());
        return List.copyOf(menus);
    }

    public static NarrativeMenuRegistryImpl getInstance() {
        return INSTANCE;
    }
}
