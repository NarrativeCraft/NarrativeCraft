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

package fr.loudo.narrativecraft.client.screen;

import fr.loudo.narrativecraft.client.studio.ui.DefaultTheme;
import fr.loudo.narrativecraft.studio.assets.Tree;
import fr.loudo.narrativecraft.util.ModTranslation;
import imgui.ImGui;
import imgui.flag.ImGuiCol;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;

public class FileNameInputScreen extends TextInputScreen {

    private final Tree tree;

    public FileNameInputScreen(Component title, Tree tree, Consumer<String> onConfirm) {
        super(title, onConfirm);
        this.tree = tree;
    }

    @Override
    protected boolean canConfirm() {
        return findExisting() == null && super.canConfirm();
    }

    @Override
    protected void renderExtraSentences() {
        Tree existing = findExisting();
        if (existing == null) return;
        String message = ModTranslation.message(
                        "studio.assets.already_exists." + existing.getKind(),
                        text.get().trim())
                .getString();
        ImGui.pushStyleColor(ImGuiCol.Text, DefaultTheme.ERROR);
        ImGui.textWrapped(message);
        ImGui.popStyleColor();
    }

    private Tree findExisting() {
        String name = text.get().trim();
        for (Tree child : tree.getChild()) {
            if (child.getName().equalsIgnoreCase(name)) {
                return child;
            }
        }
        return null;
    }
}
