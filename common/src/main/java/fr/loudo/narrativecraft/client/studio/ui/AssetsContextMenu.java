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

package fr.loudo.narrativecraft.client.studio.ui;

import fr.loudo.narrativecraft.api.util.Icons;
import fr.loudo.narrativecraft.client.network.C2SRequestFileCreation;
import fr.loudo.narrativecraft.client.screen.TextInputScreen;
import fr.loudo.narrativecraft.platform.Services;
import fr.loudo.narrativecraft.studio.assets.Tree;
import fr.loudo.narrativecraft.util.ModTranslation;
import imgui.ImGui;
import imgui.flag.ImGuiPopupFlags;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class AssetsContextMenu {

    private static final String EMPTY_POPUP = "assets_ctx_empty";

    private static final int EMPTY_FLAGS = ImGuiPopupFlags.NoOpenOverItems;

    public void renderItemPopup(Tree tree) {
        if (!ImGui.beginPopupContextItem()) return;
        renderNewMenu(tree.isDirectory() ? tree : tree.getParent());
        ImGui.separator();
        ImGui.menuItem(label(Icons.PEN, "rename"));
        ImGui.separator();
        ImGui.menuItem(label(Icons.TRASH, "delete"));
        ImGui.endPopup();
    }

    public void renderEmptyPopup(Tree root) {
        if (!ImGui.beginPopupContextWindow(EMPTY_POPUP, EMPTY_FLAGS)) return;
        renderNewMenu(root);
        ImGui.separator();
        ImGui.menuItem(label(Icons.ROTATE_LEFT, "refresh"));
        ImGui.endPopup();
    }

    private void renderNewMenu(Tree dir) {
        if (!ImGui.beginMenu(label(Icons.PLUS, "new"))) return;
        if (ImGui.menuItem(label(Icons.FOLDER_PLUS, "new_folder"))) {
            Minecraft.getInstance().gui.setScreen(new TextInputScreen(Component.literal("Create folder"), (name) -> {
                Services.PACKET.sendToServer(new C2SRequestFileCreation(dir.getPath(), name, true));
            }));
        }
        if (ImGui.menuItem(label(Icons.FILE, "new_file"))) {
            Minecraft.getInstance().gui.setScreen(new TextInputScreen(Component.literal("Create file"), (name) -> {
                Services.PACKET.sendToServer(new C2SRequestFileCreation(dir.getPath(), name, false));
            }));
        }
        ImGui.endMenu();
    }

    private String label(String icon, String key) {
        return icon + " " + ModTranslation.message("studio.assets.ctx." + key).getString();
    }
}
