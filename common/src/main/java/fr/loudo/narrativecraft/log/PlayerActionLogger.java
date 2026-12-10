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

package fr.loudo.narrativecraft.log;

import fr.loudo.narrativecraft.NarrativeCraftMod;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.helpers.MessageFormatter;

public final class PlayerActionLogger {

    private static final Logger LOGGER = LoggerFactory.getLogger(NarrativeCraftMod.MOD_NAME + "/PlayerAction");

    private PlayerActionLogger() {}

    /**
     * @param player the player who made the action
     * @param message the action, with SLF4J {@code {}} placeholders
     * @param args the placeholders values
     */
    public static void log(ServerPlayer player, String message, Object... args) {
        if (!LOGGER.isInfoEnabled()) return;
        LOGGER.info(
                "[{} ({})] {}",
                player.getName().getString(),
                player.getStringUUID(),
                MessageFormatter.arrayFormat(message, args).getMessage());
    }
}
