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

package fr.loudo.narrativecraft.client.studio;

import fr.loudo.narrativecraft.client.imgui.ImGuiClient;
import fr.loudo.narrativecraft.client.network.C2SFreezeWorld;
import fr.loudo.narrativecraft.client.network.C2SRequestTree;
import fr.loudo.narrativecraft.client.network.C2SStudioToggle;
import fr.loudo.narrativecraft.client.studio.assets.AssetsClient;
import fr.loudo.narrativecraft.client.studio.layout.LayoutWindowsClient;
import fr.loudo.narrativecraft.client.studio.menu.NarrativeStudioMenuBarClient;
import fr.loudo.narrativecraft.client.studio.options.NarrativeStudioOptionsClient;
import fr.loudo.narrativecraft.client.studio.shortcut.NarrativeStudioShortcutsClient;
import fr.loudo.narrativecraft.client.studio.tab.TabsManagerClient;
import fr.loudo.narrativecraft.platform.Services;
import fr.loudo.narrativecraft.registry.PropertyRendererRegistryImpl;
import fr.loudo.narrativecraft.studio.assets.Tree;
import imgui.ImGui;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundChangeGameModePacket;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

public class NarrativeStudioClient {

    private static final Minecraft MINECRAFT = Minecraft.getInstance();
    private static final NarrativeStudioClient INSTANCE = new NarrativeStudioClient();

    private final NarrativeStudioCameraHandlerClient cameraHandler = new NarrativeStudioCameraHandlerClient();
    private final NarrativeStudioMenuBarClient menuBar = new NarrativeStudioMenuBarClient();
    private final NarrativeStudioShortcutsClient shortcuts = new NarrativeStudioShortcutsClient();
    private final TabsManagerClient tabsManager = new TabsManagerClient();
    private final AssetsClient assets = new AssetsClient();
    private final NarrativeStudioOptionsClient options = new NarrativeStudioOptionsClient();

    private NarrativeStudioClient() {}

    private volatile boolean isOpened;
    private volatile boolean isMoving;

    private GameType lastGameMode;

    public void toggle() {
        if (isOpened) {
            close();
        } else {
            open();
        }
    }

    /**
     * Capture the mouse and allow the camera to move
     */
    public void grabMouseAndMove() {
        if (ImGui.getIO().getWantCaptureMouse()) return;
        if (MINECRAFT.gui.screen() != null) return;
        if (isMoving) return;
        isMoving = true;
        MINECRAFT.mouseHandler.grabMouse();
        KeyMapping.setAll();
    }

    /**
     * Release the mouse from the game and disable moving the camera
     */
    public void releaseAndStopMoving() {
        if (!isMoving) return;
        isMoving = false;
        if (MINECRAFT.gui.screen() != null) return;
        MINECRAFT.mouseHandler.releaseMouse();
        KeyMapping.releaseAll();
    }

    public void moveCamera(Vec3 input, LocalPlayer player) {
        cameraHandler.moveCamera(input, player, options.getCamera().getCameraSpeed());
    }

    public void setAssetsRoot(Tree root) {
        assets.setRoot(root);
    }

    public AssetsClient getAssets() {
        return assets;
    }

    public void open() {
        if (MINECRAFT.level == null || !MINECRAFT.hasSingleplayerServer() || MINECRAFT.player == null) return;
        PropertyRendererRegistryImpl.getInstance().lock();
        MINECRAFT.gui.setScreen(null);
        isOpened = true;
        isMoving = false;
        KeyMapping.releaseAll();
        MINECRAFT.mouseHandler.releaseMouse();
        if (!MINECRAFT.gui.hud.isHidden()) {
            MINECRAFT.gui.hud.toggle();
        }
        lastGameMode = MINECRAFT.gameMode.getPlayerMode();
        MINECRAFT.player.connection.send(new ServerboundChangeGameModePacket(GameType.SPECTATOR));
        Services.PACKET.sendToServer(new C2SFreezeWorld(true));
        Services.PACKET.sendToServer(new C2SStudioToggle(true));
        Services.PACKET.sendToServer(new C2SRequestTree(assets.getHash()));
        MINECRAFT.player.setDeltaMovement(Vec3.ZERO);
        MINECRAFT.options.setCameraType(CameraType.FIRST_PERSON);
        ImGuiClient.getInstance().addOverlay(menuBar);
        ImGuiClient.getInstance().addOverlay(shortcuts);
        ImGuiClient.getInstance().addOverlay(LayoutWindowsClient.getInstance());
        ImGuiClient.getInstance().setFullWindowOutput(LayoutWindowsClient.getInstance()::drawGame);
        LayoutWindowsClient.getInstance().setGameAreaActive(true);
        if (tabsManager.getActiveTab() == null) {
            tabsManager.openNew();
        }
    }

    public void close() {
        if (MINECRAFT.player == null) return;
        reset();
        if (MINECRAFT.gui.screen() == null && MINECRAFT.level != null) {
            MINECRAFT.mouseHandler.grabMouse();
        }
        if (MINECRAFT.gui.hud.isHidden()) {
            MINECRAFT.gui.hud.toggle();
        }
        MINECRAFT.player.connection.send(new ServerboundChangeGameModePacket(lastGameMode));
        Services.PACKET.sendToServer(new C2SFreezeWorld(false));
        Services.PACKET.sendToServer(new C2SStudioToggle(false));
    }

    public void reset() {
        isOpened = false;
        isMoving = false;
        ImGuiClient.getInstance().removeOverlay(menuBar);
        ImGuiClient.getInstance().removeOverlay(shortcuts);
        ImGuiClient.getInstance().removeOverlay(LayoutWindowsClient.getInstance());
        ImGuiClient.getInstance().setFullWindowOutput(null);
        LayoutWindowsClient.getInstance().setGameAreaActive(false);
    }

    public boolean isOpened() {
        return isOpened;
    }

    public boolean isMoving() {
        return isMoving;
    }

    public NarrativeStudioCameraHandlerClient getCameraHandler() {
        return cameraHandler;
    }

    public TabsManagerClient getTabsManager() {
        return tabsManager;
    }

    public NarrativeStudioOptionsClient getOptions() {
        return options;
    }

    public static NarrativeStudioClient getInstance() {
        return INSTANCE;
    }
}
