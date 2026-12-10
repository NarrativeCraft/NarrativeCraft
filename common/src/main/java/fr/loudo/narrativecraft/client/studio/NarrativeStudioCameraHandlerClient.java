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

package fr.loudo.narrativecraft.client.studio;

import fr.loudo.narrativecraft.mixin.accessor.EntityAccessor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;

public class NarrativeStudioCameraHandlerClient {

    public void moveCamera(Vec3 input, LocalPlayer player, float speed) {
        int vertical = 0;
        if (player.input.keyPresses.jump()) vertical++;
        if (player.input.keyPresses.shift()) vertical--;

        Vec3 movement = EntityAccessor.getInputVector(
                new Vec3(input.x, vertical, input.z), player.getAbilities().getFlyingSpeed() * speed, player.getYRot());
        player.move(MoverType.SELF, movement);
        player.setDeltaMovement(Vec3.ZERO);
        player.resetFallDistance();
    }
}
