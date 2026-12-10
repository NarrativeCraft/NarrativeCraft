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

import fr.loudo.narrativecraft.client.network.C2SFreezeWorld;
import fr.loudo.narrativecraft.client.network.C2SRequestFileCreation;
import fr.loudo.narrativecraft.client.network.C2SRequestFileDeletion;
import fr.loudo.narrativecraft.client.network.C2SRequestFileMove;
import fr.loudo.narrativecraft.client.network.C2SRequestFileRename;
import fr.loudo.narrativecraft.client.network.C2SRequestOpenFile;
import fr.loudo.narrativecraft.client.network.C2SRequestTree;
import fr.loudo.narrativecraft.client.network.C2SSaveScene;
import fr.loudo.narrativecraft.client.network.C2SStudioToggle;
import fr.loudo.narrativecraft.client.network.handlers.ClientPacketHandler;
import fr.loudo.narrativecraft.network.handlers.ServerPacketHandler;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class ServerPacketRegisterNeoForge {

    public static void register(PayloadRegistrar registrar) {
        registrar.playToServer(
                fr.loudo.narrativecraft.client.network.C2SFreezeWorld.TYPE,
                C2SFreezeWorld.STREAM_CODEC,
                (packet, context) -> ServerPacketHandler.freezeWorld(packet, (ServerPlayer) context.player()));
        registrar.playToServer(
                C2SStudioToggle.TYPE,
                C2SStudioToggle.STREAM_CODEC,
                (packet, context) -> ServerPacketHandler.studioToggle(packet, (ServerPlayer) context.player()));
        registrar.playToServer(
                C2SRequestTree.TYPE,
                C2SRequestTree.STREAM_CODEC,
                (packet, context) -> ServerPacketHandler.requestTree(packet, (ServerPlayer) context.player()));
        registrar.playToServer(
                C2SRequestOpenFile.TYPE,
                C2SRequestOpenFile.STREAM_CODEC,
                (packet, context) -> ServerPacketHandler.requestOpenFile(packet, (ServerPlayer) context.player()));
        registrar.playToServer(
                C2SRequestFileCreation.TYPE,
                C2SRequestFileCreation.STREAM_CODEC,
                (packet, context) -> ServerPacketHandler.requestFileCreation(packet, (ServerPlayer) context.player()));
        registrar.playToServer(
                C2SRequestFileRename.TYPE,
                C2SRequestFileRename.STREAM_CODEC,
                (packet, context) -> ServerPacketHandler.requestFileRename(packet, (ServerPlayer) context.player()));
        registrar.playToServer(
                C2SRequestFileMove.TYPE,
                C2SRequestFileMove.STREAM_CODEC,
                (packet, context) -> ServerPacketHandler.requestFileMove(packet, (ServerPlayer) context.player()));
        registrar.playToServer(
                C2SRequestFileDeletion.TYPE,
                C2SRequestFileDeletion.STREAM_CODEC,
                (packet, context) -> ServerPacketHandler.requestFileDeletion(packet, (ServerPlayer) context.player()));
        registrar.playToServer(
                C2SSaveScene.TYPE,
                C2SSaveScene.STREAM_CODEC,
                (packet, context) -> ServerPacketHandler.saveScene(packet, (ServerPlayer) context.player()));
        registrar.playToClient(
                S2CInitTree.TYPE, S2CInitTree.STREAM_CODEC, (packet, context) -> ClientPacketHandler.initTree(packet));
        registrar.playToClient(
                S2COpenScene.TYPE,
                S2COpenScene.STREAM_CODEC,
                (packet, context) -> ClientPacketHandler.openScene(packet));
        registrar.playToClient(
                S2CSceneData.TYPE,
                S2CSceneData.STREAM_CODEC,
                (packet, context) -> ClientPacketHandler.sceneData(packet));
        registrar.playToClient(
                S2CToast.TYPE, S2CToast.STREAM_CODEC, (packet, context) -> ClientPacketHandler.toast(packet));
    }
}
