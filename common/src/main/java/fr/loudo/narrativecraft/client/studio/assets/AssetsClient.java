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

package fr.loudo.narrativecraft.client.studio.assets;

import fr.loudo.narrativecraft.api.util.Icons;
import fr.loudo.narrativecraft.client.imgui.ImGuiRenderableClient;
import fr.loudo.narrativecraft.client.network.C2SRequestFileMove;
import fr.loudo.narrativecraft.client.network.C2SRequestFileRename;
import fr.loudo.narrativecraft.client.network.C2SRequestOpenFile;
import fr.loudo.narrativecraft.client.studio.shortcut.StudioShortcutsClient;
import fr.loudo.narrativecraft.platform.Services;
import fr.loudo.narrativecraft.studio.assets.Assets;
import fr.loudo.narrativecraft.studio.assets.Tree;
import imgui.ImGui;
import imgui.ImGuiIO;
import imgui.flag.ImGuiCond;
import imgui.flag.ImGuiInputTextFlags;
import imgui.flag.ImGuiMouseButton;
import imgui.flag.ImGuiTreeNodeFlags;
import imgui.type.ImString;

public class AssetsClient implements ImGuiRenderableClient {

    private static final int BASE_FLAGS = ImGuiTreeNodeFlags.SpanAvailWidth | ImGuiTreeNodeFlags.DrawLinesToNodes;

    private static final int RENAME_FLAGS = ImGuiInputTextFlags.EnterReturnsTrue | ImGuiInputTextFlags.AutoSelectAll;

    private static final String PAYLOAD_TYPE = "NC_ASSET";

    private final AssetsContextMenu contextMenu = new AssetsContextMenu(this::startRename);
    private final AssetsSearchBar searchBar = new AssetsSearchBar();
    private final ImString renameBuffer = new ImString(256);

    private Tree root;
    private Tree selected;
    private Tree renaming;
    private boolean focusRename;
    private String hash = "";
    private String userSearch = "";

    @Override
    public void render(ImGuiIO io) {
        if (root == null) return;
        userSearch = searchBar.getFilter();
        float refreshWidth =
                ImGui.calcTextSizeX(Icons.ROTATE_LEFT) + ImGui.getStyle().getFramePaddingX() * 2;
        searchBar.render(refreshWidth);
        renderRefreshButton(refreshWidth);
        if (ImGui.beginChild("##assets_tree")) {
            ImGui.pushID(userSearch.isEmpty() ? "browse" : "search");
            for (Tree tree : root.getChild().stream().sorted(Assets.ORDER).toList()) {
                if (isVisible(tree)) {
                    renderTree(tree);
                }
            }
            ImGui.popID();
            contextMenu.renderEmptyPopup(root);
        }
        ImGui.endChild();
        renderDropTarget(root);
    }

    private void renderRefreshButton(float buttonWidth) {
        ImGui.sameLine();
        ImGui.setCursorPosX(ImGui.getCursorPosX() + ImGui.getContentRegionAvailX() - buttonWidth);
        if (ImGui.button(Icons.ROTATE_LEFT)) {
            StudioShortcutsClient.REFRESH.run();
        }
    }

    private boolean isVisible(Tree tree) {
        if (userSearch.isEmpty()) {
            return true;
        }
        if (tree.isDirectory()) {
            return tree.getName().toLowerCase().contains(userSearch)
                    || tree.getChild().stream().anyMatch(this::isVisible);
        }
        return tree.getNameWithoutExtension().toLowerCase().contains(userSearch);
    }

    private void renderTree(Tree tree) {
        int flags = BASE_FLAGS;
        if (tree.isDirectory()) {
            flags |= ImGuiTreeNodeFlags.OpenOnArrow | ImGuiTreeNodeFlags.OpenOnDoubleClick;
            if (tree.getChild().isEmpty()) {
                flags |= ImGuiTreeNodeFlags.Leaf;
            }
        } else {
            flags |= ImGuiTreeNodeFlags.Leaf | ImGuiTreeNodeFlags.NoTreePushOnOpen;
        }

        if (tree == selected) {
            flags |= ImGuiTreeNodeFlags.Selected;
        }

        boolean isRenaming = tree == renaming;
        if (isRenaming) {
            flags |= ImGuiTreeNodeFlags.AllowOverlap;
        }

        if (tree.isDirectory() && !userSearch.isEmpty()) {
            ImGui.setNextItemOpen(true, ImGuiCond.Always);
        }
        boolean open = ImGui.treeNodeEx("/" + tree.getPath(), flags, isRenaming ? "" : tree.resolveName());

        if (ImGui.beginDragDropSource()) {
            ImGui.setDragDropPayload(PAYLOAD_TYPE, tree);
            ImGui.text(tree.resolveName());
            ImGui.endDragDropSource();
        }
        if (tree.isDirectory()) {
            renderDropTarget(tree);
        }

        if (isRenaming) {
            renderRenameInput(tree);
        } else {
            renderItemInteractions(tree);
        }

        if (!open || !tree.isDirectory()) return;

        for (Tree child : tree.getChild().stream().sorted(Assets.ORDER).toList()) {
            if (isVisible(child)) {
                renderTree(child);
            }
        }
        ImGui.treePop();
    }

    private void renderDropTarget(Tree targetDir) {
        if (!ImGui.beginDragDropTarget()) return;
        Tree dropped = ImGui.acceptDragDropPayload(PAYLOAD_TYPE);
        if (dropped != null && canDrop(dropped, targetDir)) {
            Services.PACKET.sendToServer(new C2SRequestFileMove(dropped.getPath(), targetDir.getPath()));
        }
        ImGui.endDragDropTarget();
    }

    private boolean canDrop(Tree dropped, Tree target) {
        if (dropped == target || dropped.getParent() == target) return false;
        for (Tree tree = target; tree != null; tree = tree.getParent()) {
            if (tree == dropped) return false;
        }
        return true;
    }

    private void renderItemInteractions(Tree tree) {
        if ((ImGui.isItemClicked(ImGuiMouseButton.Left) || ImGui.isItemClicked(ImGuiMouseButton.Right))
                && !ImGui.isItemToggledOpen()) {
            selected = tree;
        }
        if (ImGui.isItemHovered() && ImGui.isMouseDoubleClicked(ImGuiMouseButton.Left) && !ImGui.isItemToggledOpen()) {
            Services.PACKET.sendToServer(new C2SRequestOpenFile(tree.getPath()));
        }
        contextMenu.renderItemPopup(tree);
    }

    private void renderRenameInput(Tree tree) {
        ImGui.sameLine();
        ImGui.setNextItemWidth(ImGui.getContentRegionAvailX());
        if (focusRename) {
            ImGui.setKeyboardFocusHere();
            focusRename = false;
        }
        if (ImGui.inputText("##rename", renameBuffer, RENAME_FLAGS)) {
            String newName = renameBuffer.get().strip();
            if (!newName.isEmpty() && !newName.equals(tree.getNameWithoutExtension())) {
                Services.PACKET.sendToServer(new C2SRequestFileRename(tree.getPath(), newName + tree.getExtension()));
            }
            renaming = null;
        } else if (ImGui.isItemDeactivated()) {
            renaming = null;
        }
    }

    public void startRename(Tree tree) {
        renaming = tree;
        selected = tree;
        renameBuffer.set(tree.getNameWithoutExtension());
        focusRename = true;
    }

    public Tree getRoot() {
        return root;
    }

    public void setRoot(Tree root) {
        this.root = root;
        this.renaming = null;
    }

    public String getHash() {
        return hash;
    }

    public void setHash(String hash) {
        this.hash = hash;
    }
}
