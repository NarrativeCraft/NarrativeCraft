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

package fr.loudo.narrativecraft.api.studio.node.category;

import fr.loudo.narrativecraft.api.NarrativeCraftAPI;
import fr.loudo.narrativecraft.api.studio.node.property.FloatProperty;
import net.minecraft.resources.Identifier;

public class PositionCategory extends Category {

    public PositionCategory() {
        super(
                Identifier.fromNamespaceAndPath(NarrativeCraftAPI.MOD_ID, "node.category.position"),
                "narrativecraft.studio.category.position");
        addProperty(new FloatProperty("x", "X", 0.0f));
        addProperty(new FloatProperty("y", "Y", 0.0f));
        addProperty(new FloatProperty("z", "Z", 0.0f));
    }
}
