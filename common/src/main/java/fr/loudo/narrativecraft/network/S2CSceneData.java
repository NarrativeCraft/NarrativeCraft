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

package fr.loudo.narrativecraft.network;

import fr.loudo.narrativecraft.studio.NarrativeStudio;
import fr.loudo.narrativecraft.util.Util;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record S2CSceneData(String sceneJson, boolean wasDeleted) implements CustomPacketPayload {

    public static final Type<S2CSceneData> TYPE = new Type<>(Util.buildId("scene_data"));

    public static final StreamCodec<ByteBuf, S2CSceneData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(NarrativeStudio.PACKET_MAX_SIZE),
            S2CSceneData::sceneJson,
            ByteBufCodecs.BOOL,
            S2CSceneData::wasDeleted,
            S2CSceneData::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
