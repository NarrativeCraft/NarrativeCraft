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

import fr.loudo.narrativecraft.NarrativeCraftMod;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class ModTranslation {
    public static MutableComponent message(String path, Object... args) {
        return Component.translatable(NarrativeCraftMod.MOD_ID + "." + path, args);
    }
}
