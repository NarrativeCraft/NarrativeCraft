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
import net.minecraft.network.chat.Component;

public class ConfirmScreen extends ModalScreen {

    private final Component description;
    private final Runnable onConfirm;

    public ConfirmScreen(Component title, Component description, Runnable onConfirm) {
        super(title);
        this.description = description;
        this.onConfirm = onConfirm;
    }

    @Override
    protected boolean renderContent() {
        ImGui.textWrapped(description.getString());
        return false;
    }

    @Override
    protected void onConfirm() {
        onConfirm.run();
    }
}
