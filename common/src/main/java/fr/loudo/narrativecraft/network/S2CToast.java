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

import fr.loudo.narrativecraft.studio.ToastType;
import fr.loudo.narrativecraft.util.Util;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record S2CToast(Component message, ToastType toastType) implements CustomPacketPayload {

    public static final Type<S2CToast> TYPE = new Type<>(Util.buildId("toast"));

    public static final StreamCodec<ByteBuf, S2CToast> STREAM_CODEC = StreamCodec.composite(
            ComponentSerialization.TRUSTED_CONTEXT_FREE_STREAM_CODEC,
            S2CToast::message,
            ByteBufCodecs.VAR_INT.map(id -> ToastType.values()[id], ToastType::ordinal),
            S2CToast::toastType,
            S2CToast::new);

    public static S2CToast error(Component message) {
        return new S2CToast(message, ToastType.ERROR);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
