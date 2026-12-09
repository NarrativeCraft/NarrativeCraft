/*
 * NarrativeCraft - Create narrative games inside Minecraft. No coding, no game engine, only text and logic.
 * Copyright (c) 2026 LOUDO and contributors
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package fr.loudo.narrativecraft.client.studio.assets;

import fr.loudo.narrativecraft.api.util.Icons;
import fr.loudo.narrativecraft.client.imgui.ImGuiRenderableClient;
import fr.loudo.narrativecraft.client.network.C2SRequestFileMove;
import fr.loudo.narrativecraft.client.network.C2SRequestFileRename;
import fr.loudo.narrativecraft.client.network.C2SRequestOpenFile;
import fr.loudo.narrativecraft.client.studio.shortcut.StudioShortcutsClient;
import fr.loudo.narrativecraft.client.studio.ui.AssetsContextMenu;
import fr.loudo.narrativecraft.platform.Services;
import fr.loudo.narrativecraft.studio.assets.Assets;
import fr.loudo.narrativecraft.studio.assets.Tree;
import imgui.ImGui;
import imgui.ImGuiIO;
import imgui.flag.ImGuiInputTextFlags;
import imgui.flag.ImGuiMouseButton;
import imgui.flag.ImGuiTreeNodeFlags;
import imgui.type.ImString;

public class AssetsClient implements ImGuiRenderableClient {

    private static final int BASE_FLAGS = ImGuiTreeNodeFlags.SpanAvailWidth | ImGuiTreeNodeFlags.DrawLinesToNodes;

    private static final int RENAME_FLAGS = ImGuiInputTextFlags.EnterReturnsTrue | ImGuiInputTextFlags.AutoSelectAll;

    private static final String PAYLOAD_TYPE = "NC_ASSET";

    private final AssetsContextMenu contextMenu = new AssetsContextMenu(this::startRename);
    private final ImString renameBuffer = new ImString(256);

    private Tree root;
    private Tree selected;
    private Tree renaming;
    private boolean focusRename;
    private String hash = "";

    @Override
    public void render(ImGuiIO io) {
        if (root == null) return;
        renderRefreshButton();
        if (ImGui.beginChild("##assets_tree")) {
            for (Tree tree : root.getChild().stream().sorted(Assets.ORDER).toList()) {
                renderTree(tree);
            }
            contextMenu.renderEmptyPopup(root);
        }
        ImGui.endChild();
        renderDropTarget(root);
    }

    private void renderRefreshButton() {
        float buttonWidth =
                ImGui.calcTextSizeX(Icons.ROTATE_LEFT) + ImGui.getStyle().getFramePaddingX() * 2;
        ImGui.setCursorPosX(ImGui.getCursorPosX() + ImGui.getContentRegionAvailX() - buttonWidth);
        if (ImGui.button(Icons.ROTATE_LEFT)) {
            StudioShortcutsClient.REFRESH.run();
        }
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
            renderTree(child);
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
