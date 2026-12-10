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

package fr.loudo.narrativecraft.client.keys;

import com.mojang.blaze3d.platform.InputConstants;
import fr.loudo.narrativecraft.NarrativeCraftMod;
import fr.loudo.narrativecraft.util.Util;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;

public class ModKeysClient {

    public static final List<KeyMapping> KEYS = new ArrayList<>();

    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Util.buildId("main"));

    public static final KeyMapping STUDIO_TOGGLE = registerKey("key.studio_toggle", InputConstants.KEY_F8);

    public static KeyMapping registerKey(String name, int keysym) {
        KeyMapping key = new KeyMapping(NarrativeCraftMod.MOD_ID + "." + name, keysym, CATEGORY);
        KEYS.add(key);
        return key;
    }
}
