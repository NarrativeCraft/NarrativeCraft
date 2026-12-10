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

import fr.loudo.narrativecraft.client.keys.ModKeysClient;
import fr.loudo.narrativecraft.events.IFabricEvent;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;

public class OnRegisterKeyMappingsEventFabricClient implements IFabricEvent {

    @Override
    public void register() {
        KeyMapping.Category.register(ModKeysClient.CATEGORY.id());
        ModKeysClient.KEYS.forEach(KeyMappingHelper::registerKeyMapping);
    }
}
