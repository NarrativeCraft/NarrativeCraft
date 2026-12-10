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

import fr.loudo.narrativecraft.api.registry.FileActionRegistry;
import fr.loudo.narrativecraft.files.SceneFiles;
import fr.loudo.narrativecraft.network.S2COpenScene;
import fr.loudo.narrativecraft.platform.Services;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import net.minecraft.server.level.ServerPlayer;

public class FileActionRegistryImpl implements FileActionRegistry {

    private static final FileActionRegistryImpl INSTANCE = new FileActionRegistryImpl();

    private final Map<String, BiConsumer<ServerPlayer, String>> actions = new HashMap<>();

    public static void initialize() {
        INSTANCE.register(SceneFiles.FORMAT, (player, data) -> {
            Services.PACKET.sendToPlayer(player, new S2COpenScene(data));
        });
    }

    private FileActionRegistryImpl() {}

    @Override
    public synchronized void register(String extension, BiConsumer<ServerPlayer, String> action) {
        Objects.requireNonNull(extension, "extension");
        Objects.requireNonNull(action, "action");
        if (actions.putIfAbsent(extension.toLowerCase(), action) != null) {
            throw new IllegalArgumentException(
                    "An action is already registered for the extension " + extension.toLowerCase());
        }
    }

    /**
     * Returns the action registered for this extension, or {@code null} if there is none.
     */
    public synchronized BiConsumer<ServerPlayer, String> getAction(String extension) {
        return actions.get(extension.toLowerCase());
    }

    public static FileActionRegistryImpl getInstance() {
        return INSTANCE;
    }
}
