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

import imgui.ImGui;
import imgui.flag.ImGuiKey;
import imgui.type.ImString;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;

public class TextInputScreen extends ModalScreen {

    private final Consumer<String> onConfirm;
    protected final ImString text = new ImString(256);

    public TextInputScreen(Component title, Consumer<String> onConfirm) {
        super(title);
        this.onConfirm = onConfirm;
    }

    @Override
    protected boolean renderContent() {
        boolean confirmed = renderInput();
        renderExtraSentences();
        return confirmed;
    }

    private boolean renderInput() {
        ImGui.setNextItemWidth(-1);
        if (ImGui.isWindowAppearing()) {
            ImGui.setKeyboardFocusHere();
        }
        ImGui.inputText("##text", text);
        return ImGui.isItemDeactivated()
                && (ImGui.isKeyPressed(ImGuiKey.Enter) || ImGui.isKeyPressed(ImGuiKey.KeypadEnter));
    }

    protected void renderExtraSentences() {}

    @Override
    protected boolean canConfirm() {
        return !text.get().isBlank();
    }

    @Override
    protected void onConfirm() {
        onConfirm.accept(text.get().trim());
    }
}
