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

package fr.loudo.narrativecraft.util;

import net.minecraft.world.entity.Entity;

public record Position(double x, double y, double z, float xRot, float yRot) {

    public static Position of(Entity entity) {
        return new Position(entity.getX(), entity.getY(), entity.getZ(), entity.getXRot(), entity.getYRot());
    }

    public void applyTo(Entity entity) {
        entity.snapTo(x, y, z, yRot, xRot);
    }
}
