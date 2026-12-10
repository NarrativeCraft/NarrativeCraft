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

package fr.loudo.narrativecraft.client.network;

import fr.loudo.narrativecraft.util.Util;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record C2SRequestFileRename(String path, String newName) implements CustomPacketPayload {

    public static final Type<C2SRequestFileRename> TYPE = new Type<>(Util.buildId("request_file_rename"));

    public static final StreamCodec<ByteBuf, C2SRequestFileRename> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            C2SRequestFileRename::path,
            ByteBufCodecs.STRING_UTF8,
            C2SRequestFileRename::newName,
            C2SRequestFileRename::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
