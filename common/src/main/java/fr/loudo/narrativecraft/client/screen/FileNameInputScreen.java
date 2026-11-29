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
    protected boolean isTextValid() {
        return findExisting() == null && super.isTextValid();
    }

    @Override
    protected void renderExtraSentences() {
        Tree existing = findExisting();
        if (existing == null) return;
        String key = existing.isDirectory() ? "folder" : "file";
        String message = ModTranslation.message(
                        "studio.assets.already_exists." + key, text.get().trim())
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
