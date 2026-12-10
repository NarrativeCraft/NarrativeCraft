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

package fr.loudo.narrativecraft.api.registry;

import java.util.function.BiConsumer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Registry of the actions executed on the server when a file of the assets tree is clicked on the client,
 * by file extension.
 */
public interface FileActionRegistry {

    /**
     * Register the action executed on the server when a file with this extension is clicked in the assets tree.
     *
     * @param extension file extension, with its leading dot (e.g. {@code ".nc_scene"})
     * @param action action to execute, receiving the path of the clicked file
     * @throws IllegalArgumentException if an action is already registered for this extension
     */
    void register(String extension, BiConsumer<ServerPlayer, String> action);
}
