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
import fr.loudo.narrativecraft.studio.NarrativeStudio;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class PacketRegisterFabric {

    public static void serverRegister() {
        PayloadTypeRegistry.serverboundPlay()
                .register(
                        fr.loudo.narrativecraft.client.network.C2SFreezeWorld.TYPE,
                        fr.loudo.narrativecraft.client.network.C2SFreezeWorld.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(
                C2SFreezeWorld.TYPE, (packet, context) -> ServerPacketHandler.freezeWorld(packet, context.player()));

        PayloadTypeRegistry.serverboundPlay().register(C2SStudioToggle.TYPE, C2SStudioToggle.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(
                C2SStudioToggle.TYPE, (packet, context) -> ServerPacketHandler.studioToggle(packet, context.player()));

        PayloadTypeRegistry.serverboundPlay().register(C2SRequestTree.TYPE, C2SRequestTree.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(
                C2SRequestTree.TYPE, (packet, context) -> ServerPacketHandler.requestTree(packet, context.player()));

        PayloadTypeRegistry.serverboundPlay().register(C2SRequestOpenFile.TYPE, C2SRequestOpenFile.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(
                C2SRequestOpenFile.TYPE,
                (packet, context) -> ServerPacketHandler.requestOpenFile(packet, context.player()));

        PayloadTypeRegistry.serverboundPlay()
                .register(C2SRequestFileCreation.TYPE, C2SRequestFileCreation.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(
                C2SRequestFileCreation.TYPE,
                (packet, context) -> ServerPacketHandler.requestFileCreation(packet, context.player()));

        PayloadTypeRegistry.serverboundPlay().register(C2SRequestFileRename.TYPE, C2SRequestFileRename.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(
                C2SRequestFileRename.TYPE,
                (packet, context) -> ServerPacketHandler.requestFileRename(packet, context.player()));

        PayloadTypeRegistry.serverboundPlay().register(C2SRequestFileMove.TYPE, C2SRequestFileMove.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(
                C2SRequestFileMove.TYPE,
                (packet, context) -> ServerPacketHandler.requestFileMove(packet, context.player()));

        PayloadTypeRegistry.serverboundPlay()
                .register(C2SRequestFileDeletion.TYPE, C2SRequestFileDeletion.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(
                C2SRequestFileDeletion.TYPE,
                (packet, context) -> ServerPacketHandler.requestFileDeletion(packet, context.player()));

        PayloadTypeRegistry.serverboundPlay()
                .registerLarge(C2SSaveScene.TYPE, C2SSaveScene.STREAM_CODEC, NarrativeStudio.PACKET_MAX_SIZE);
        ServerPlayNetworking.registerGlobalReceiver(
                C2SSaveScene.TYPE, (packet, context) -> ServerPacketHandler.saveScene(packet, context.player()));

        PayloadTypeRegistry.clientboundPlay()
                .registerLarge(S2CInitTree.TYPE, S2CInitTree.STREAM_CODEC, NarrativeStudio.PACKET_MAX_SIZE);
        PayloadTypeRegistry.clientboundPlay()
                .registerLarge(S2COpenScene.TYPE, S2COpenScene.STREAM_CODEC, NarrativeStudio.PACKET_MAX_SIZE);
        PayloadTypeRegistry.clientboundPlay()
                .registerLarge(S2CSceneData.TYPE, S2CSceneData.STREAM_CODEC, NarrativeStudio.PACKET_MAX_SIZE);
        PayloadTypeRegistry.clientboundPlay().register(S2CToast.TYPE, S2CToast.STREAM_CODEC);
    }

    public static void clientRegister() {
        ClientPlayNetworking.registerGlobalReceiver(
                S2CInitTree.TYPE, (packet, context) -> ClientPacketHandler.initTree(packet));
        ClientPlayNetworking.registerGlobalReceiver(
                S2COpenScene.TYPE, (packet, context) -> ClientPacketHandler.openScene(packet));
        ClientPlayNetworking.registerGlobalReceiver(
                S2CSceneData.TYPE, (packet, context) -> ClientPacketHandler.sceneData(packet));
        ClientPlayNetworking.registerGlobalReceiver(
                S2CToast.TYPE, (packet, context) -> ClientPacketHandler.toast(packet));
    }
}
