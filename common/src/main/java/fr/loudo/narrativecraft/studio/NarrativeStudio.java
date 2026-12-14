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

package fr.loudo.narrativecraft.studio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;

public class NarrativeStudio {

    public static final int PACKET_MAX_SIZE = 5_242_880;

    public static final NarrativeStudio INSTANCE = new NarrativeStudio();

    private final List<ServerPlayer> players = new ArrayList<>();

    private NarrativeStudio() {}

    public void addPlayer(ServerPlayer player) {
        players.add(player);
    }

    public void removePlayer(ServerPlayer player) {
        players.remove(player);
    }

    public List<ServerPlayer> getPlayers() {
        return Collections.unmodifiableList(players);
    }

    public static NarrativeStudio getInstance() {
        return INSTANCE;
    }
}
