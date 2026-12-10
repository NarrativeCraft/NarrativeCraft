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

package fr.loudo.narrativecraft.api;

import fr.loudo.narrativecraft.api.client.NarrativeCraftClientAPI;
import java.util.ServiceLoader;

public class NarrativeCraftAPI {

    public static final Integer VERSION = 1;

    /**
     * Only call it on the client.
     *
     * @return the client side API
     */
    public static NarrativeCraftClientAPI client() {
        return ClientHolder.INSTANCE;
    }

    private static final class ClientHolder {
        private static final NarrativeCraftClientAPI INSTANCE = ServiceLoader.load(NarrativeCraftClientAPI.class)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No NarrativeCraft client API implementation found"));
    }
}
