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

package fr.loudo.narrativecraft.client.studio.session;

import fr.loudo.narrativecraft.util.Position;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

public class StudioSessionClient {

    private Position position;

    public void capture(LocalPlayer player) {
        position = Position.of(player);
    }

    public void restore(LocalPlayer player) {
        if (position == null) return;
        position.applyTo(player);
        player.setDeltaMovement(Vec3.ZERO);
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }
}
