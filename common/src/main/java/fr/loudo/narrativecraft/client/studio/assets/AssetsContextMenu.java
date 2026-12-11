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
import fr.loudo.narrativecraft.client.network.C2SRequestFileCreation;
import fr.loudo.narrativecraft.client.network.C2SRequestFileDeletion;
import fr.loudo.narrativecraft.client.screen.ConfirmScreen;
import fr.loudo.narrativecraft.client.screen.FileNameInputScreen;
import fr.loudo.narrativecraft.platform.Services;
import fr.loudo.narrativecraft.studio.assets.Tree;
import fr.loudo.narrativecraft.util.ModTranslation;
import imgui.ImGui;
import imgui.flag.ImGuiPopupFlags;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;

public class AssetsContextMenu {

    private static final String EMPTY_POPUP = "assets_ctx_empty";

    private static final int EMPTY_FLAGS = ImGuiPopupFlags.NoOpenOverItems;

    private final Consumer<Tree> onRename;

    public AssetsContextMenu(Consumer<Tree> onRename) {
        this.onRename = onRename;
    }

    public void renderItemPopup(Tree tree) {
        if (!ImGui.beginPopupContextItem()) return;
        renderNewMenu(tree.isDirectory() ? tree : tree.getParent());
        ImGui.separator();
        if (ImGui.menuItem(label(Icons.PEN, "rename"))) {
            onRename.accept(tree);
        }
        ImGui.separator();
        if (ImGui.menuItem(label(Icons.TRASH, "delete"))) {
            openDeleteConfirmation(tree);
        }
        ImGui.endPopup();
    }

    private void openDeleteConfirmation(Tree tree) {
        Minecraft.getInstance()
                .gui
                .setScreen(new ConfirmScreen(
                        ModTranslation.message("studio.assets.modal.delete.title." + tree.getKind()),
                        ModTranslation.message(
                                "studio.assets.modal.delete.description." + tree.getKind(), tree.getName()),
                        () -> Services.PACKET.sendToServer(
                                new C2SRequestFileDeletion(tree.getPath(), tree.isDirectory()))));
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
            Minecraft.getInstance()
                    .gui
                    .setScreen(new FileNameInputScreen(
                            ModTranslation.message("studio.assets.modal.create_folder"), dir, (name) -> {
                                Services.PACKET.sendToServer(new C2SRequestFileCreation(dir.getPath(), name, true));
                            }));
        }
        ImGui.endMenu();
    }

    private String label(String icon, String key) {
        return icon + " " + ModTranslation.message("studio.assets.ctx." + key).getString();
    }
}
