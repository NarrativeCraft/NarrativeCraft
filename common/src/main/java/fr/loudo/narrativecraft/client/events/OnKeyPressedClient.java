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

package fr.loudo.narrativecraft.client.events;

import com.mojang.blaze3d.platform.InputConstants;
import fr.loudo.narrativecraft.client.keys.ModKeysClient;
import fr.loudo.narrativecraft.client.studio.NarrativeStudioClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.server.permissions.Permissions;

public class OnKeyPressedClient {
    public static void onPressPre(long handle, int action, KeyEvent event) {
        NarrativeStudioClient studio = NarrativeStudioClient.getInstance();
        if (action == 1
                && ModKeysClient.STUDIO_TOGGLE.matches(event)
                && Minecraft.getInstance().player.permissions().hasPermission(Permissions.COMMANDS_MODERATOR)) {
            NarrativeStudioClient.getInstance().toggle();
        }
        if (action == 1
                && InputConstants.KEY_ESCAPE == event.key()
                && studio.isMoving()
                && !studio.getOptions().getCamera().isHoldToMove()) {
            NarrativeStudioClient.getInstance().releaseAndStopMoving();
        }
    }
}
