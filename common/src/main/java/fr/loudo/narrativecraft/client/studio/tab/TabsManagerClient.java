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

package fr.loudo.narrativecraft.client.studio.tab;

import fr.loudo.narrativecraft.api.util.NarrativeCraftAPIUtil;
import fr.loudo.narrativecraft.client.network.C2SSaveScene;
import fr.loudo.narrativecraft.client.screen.SaveAsSceneScreen;
import fr.loudo.narrativecraft.narrative.scene.Scene;
import fr.loudo.narrativecraft.narrative.scene.SceneIO;
import fr.loudo.narrativecraft.platform.Services;
import imgui.ImGui;
import imgui.ImGuiViewport;
import imgui.flag.ImGuiStyleVar;
import imgui.flag.ImGuiTabBarFlags;
import imgui.flag.ImGuiTabItemFlags;
import imgui.flag.ImGuiWindowFlags;
import imgui.type.ImBoolean;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public class TabsManagerClient {

    private static final Minecraft MINECRAFT = Minecraft.getInstance();

    private static final int TABS_BAR_FLAGS = ImGuiWindowFlags.NoDecoration
            | ImGuiWindowFlags.NoMove
            | ImGuiWindowFlags.NoSavedSettings
            | ImGuiWindowFlags.NoDocking
            | ImGuiWindowFlags.MenuBar;

    private final List<Tab> tabs = new ArrayList<>();
    private Tab activeTab;
    private boolean focusActiveTab;
    private float tabsWidth;

    public void renderTabsBar() {
        ImGuiViewport viewport = ImGui.getMainViewport();
        float height = ImGui.getFrameHeight();
        ImGui.setNextWindowPos(viewport.getWorkPosX(), viewport.getWorkPosY());
        ImGui.setNextWindowSize(viewport.getWorkSizeX(), height);
        ImGui.setNextWindowViewport(viewport.getID());
        ImGui.pushStyleVar(ImGuiStyleVar.WindowRounding, 0);
        ImGui.pushStyleVar(ImGuiStyleVar.WindowBorderSize, 0);
        ImGui.pushStyleVar(ImGuiStyleVar.WindowMinSize, 0, 0);
        boolean visible = ImGui.begin("##tabs_bar", TABS_BAR_FLAGS);
        ImGui.popStyleVar(3);
        if (visible && ImGui.beginMenuBar()) {
            renderTabs();
            ImGui.endMenuBar();
        }
        ImGui.end();
        viewport.setWorkPos(viewport.getWorkPosX(), viewport.getWorkPosY() + height);
        viewport.setWorkSize(viewport.getWorkSizeX(), viewport.getWorkSizeY() - height);
    }

    private void renderTabs() {
        float startX = Math.max(ImGui.getCursorPosX(), (ImGui.getWindowWidth() - tabsWidth) * 0.5f);
        ImGui.setCursorPosX(startX);
        if (!ImGui.beginTabBar("##scenes", ImGuiTabBarFlags.Reorderable | ImGuiTabBarFlags.FittingPolicyScroll)) {
            return;
        }
        float maxX = ImGui.getWindowPosX() + startX;
        boolean focusing = focusActiveTab;
        for (Tab tab : List.copyOf(tabs)) {
            ImBoolean open = new ImBoolean(true);
            int flags = tab.isSaved() ? ImGuiTabItemFlags.None : ImGuiTabItemFlags.UnsavedDocument;
            if (focusActiveTab && tab.equals(activeTab)) {
                flags |= ImGuiTabItemFlags.SetSelected;
                focusActiveTab = false;
            }
            Scene scene = tab.getScene();
            if (ImGui.beginTabItem(
                    NarrativeCraftAPIUtil.imGuiLabel(
                            scene.getTabName(), scene.getId().toString()),
                    open,
                    flags)) {
                if (!focusing) {
                    switchTo(tab);
                }
                ImGui.endTabItem();
            }
            maxX = Math.max(maxX, ImGui.getItemRectMaxX());
            if (!open.get()) {
                close(tab);
            }
        }
        tabsWidth = maxX - ImGui.getWindowPosX() - startX;
        ImGui.endTabBar();
    }

    public void open(Scene scene) {
        Tab tab = getTabByScene(scene);
        if (tab == null) {
            tab = new Tab(scene, !scene.isNew());
            tabs.add(tab);
        }
        tab.getSession().setPosition(scene.getData().getLastPos());
        switchTo(tab);
        focusActiveTab = true;
    }

    public void saveAs(String directory, String name) {
        if (activeTab == null) return;
        activeTab.getScene().setName(name);
        activeTab.setPath(directory);
        sendSave(activeTab);
    }

    public void save() {
        if (activeTab == null) return;
        if (activeTab.isSaved()) return;
        if (activeTab.getPath() == null) {
            MINECRAFT.gui.setScreen(new SaveAsSceneScreen());
            return;
        }
        sendSave(activeTab);
    }

    private void sendSave(Tab tab) {
        String sceneJson = new SceneIO().write(tab.getScene()).toString();
        Services.PACKET.sendToServer(new C2SSaveScene(tab.getPath(), sceneJson));
        tab.setSaved(true);
    }

    private void switchTo(Tab tab) {
        if (Objects.equals(tab, activeTab)) return;
        LocalPlayer player = MINECRAFT.player;
        if (activeTab != null && player != null) {
            activeTab.getSession().capture(player);
        }
        activeTab = tab;
        if (tab != null && player != null) {
            tab.getSession().restore(player);
        }
    }

    public void openNew() {
        open(Scene.createNew());
    }

    public void close(Scene scene) {
        Tab tab = getTabByScene(scene);
        if (tab == null) return;
        close(tab);
    }

    public void close(Tab tab) {
        if (tab.equals(activeTab)) {
            activeTab = null;
        }
        if (!tab.isSaved()) {
            // TODO: show confirmation popin
        }
        tabs.remove(tab);
    }

    public void remove(Tab tab) {
        int index = tabs.indexOf(tab);
        if (index < 0) return;
        tabs.remove(index);
        if (!tab.equals(activeTab)) return;
        activeTab = null;
        if (tabs.isEmpty()) return;
        switchTo(tabs.get(Math.min(index, tabs.size() - 1)));
        focusActiveTab = true;
    }

    public Tab getTabByScene(UUID id) {
        for (Tab tab : tabs) {
            if (id.equals(tab.getScene().getId())) {
                return tab;
            }
        }
        return null;
    }

    public Tab getTabByScene(Scene scene) {
        for (Tab tab : tabs) {
            if (tab.getScene().getId().equals(scene.getId())) {
                return tab;
            }
        }
        return null;
    }

    public Tab getActiveTab() {
        return activeTab;
    }

    public void setActiveTab(Tab activeTab) {
        switchTo(activeTab);
    }

    public List<Tab> getTabs() {
        return tabs;
    }

    public List<Tab> getUnsavedTabs() {
        return tabs.stream().filter(tab -> !tab.isSaved()).toList();
    }
}
