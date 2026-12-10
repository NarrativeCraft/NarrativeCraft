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

package fr.loudo.narrativecraft.client.network.handlers;

import com.google.common.hash.Hashing;
import com.google.gson.JsonParser;
import fr.loudo.narrativecraft.client.studio.NarrativeStudioClient;
import fr.loudo.narrativecraft.client.studio.tab.Tab;
import fr.loudo.narrativecraft.client.studio.tab.TabsManagerClient;
import fr.loudo.narrativecraft.client.studio.ui.DefaultTheme;
import fr.loudo.narrativecraft.client.studio.ui.ToastClient;
import fr.loudo.narrativecraft.narrative.scene.Scene;
import fr.loudo.narrativecraft.narrative.scene.SceneIO;
import fr.loudo.narrativecraft.network.S2CInitTree;
import fr.loudo.narrativecraft.network.S2COpenScene;
import fr.loudo.narrativecraft.network.S2CSceneData;
import fr.loudo.narrativecraft.network.S2CToast;
import fr.loudo.narrativecraft.studio.assets.TreeIO;
import java.nio.charset.StandardCharsets;

public class ClientPacketHandler {

    public static void initTree(S2CInitTree packet) {
        String assetsHash = Hashing.sha256()
                .hashString(packet.treeJson(), StandardCharsets.UTF_8)
                .toString();
        NarrativeStudioClient.getInstance().getAssets().setHash(assetsHash);
        NarrativeStudioClient.getInstance()
                .setAssetsRoot(TreeIO.deserialize(
                        JsonParser.parseString(packet.treeJson()).getAsJsonObject()));
    }

    public static void openScene(S2COpenScene packet) {
        Scene scene = new SceneIO().read(JsonParser.parseString(packet.data()).getAsJsonObject());
        if (scene == null) return;

        NarrativeStudioClient.getInstance().getTabsManager().open(scene);
    }

    public static void sceneData(S2CSceneData packet) {
        Scene incoming =
                new SceneIO().read(JsonParser.parseString(packet.sceneJson()).getAsJsonObject());
        if (incoming == null) return;

        TabsManagerClient tabsManager = NarrativeStudioClient.getInstance().getTabsManager();
        Tab tab = tabsManager.getTabByScene(incoming.getId());
        if (tab == null) return;

        if (packet.wasDeleted()) {
            tabsManager.remove(tab);
            return;
        }

        Scene scene = tab.getScene();
        scene.setName(incoming.getName());
        scene.getData().setLastPos(incoming.getData().getLastPos());
    }

    public static void toast(S2CToast packet) {
        int color = switch (packet.toastType()) {
            case ERROR -> DefaultTheme.ERROR;
        };
        ToastClient.show(packet.message().getString(), color);
    }
}
