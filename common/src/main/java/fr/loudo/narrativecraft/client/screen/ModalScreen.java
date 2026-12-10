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

import fr.loudo.narrativecraft.client.imgui.ImGuiRenderableClient;
import fr.loudo.narrativecraft.util.ModTranslation;
import imgui.ImGui;
import imgui.ImGuiIO;
import imgui.ImGuiViewport;
import imgui.flag.ImGuiCond;
import imgui.flag.ImGuiWindowFlags;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public abstract class ModalScreen extends Screen implements ImGuiRenderableClient {

    private static final String POPUP_ID = "###modal";
    private static final float WIDTH = 400.0F;
    private static final int POPUP_FLAGS =
            ImGuiWindowFlags.NoResize | ImGuiWindowFlags.NoMove | ImGuiWindowFlags.NoSavedSettings;

    protected ModalScreen(Component title) {
        super(title);
    }

    /**
     * Renders the modal body, above the buttons.
     *
     * @return true if the content itself asks for confirmation (e.g. Enter pressed)
     */
    protected abstract boolean renderContent();

    protected abstract void onConfirm();

    protected boolean canConfirm() {
        return true;
    }

    @Override
    public void render(ImGuiIO io) {
        String popupId = getTitle().getString() + POPUP_ID;
        if (!ImGui.isPopupOpen(popupId)) {
            ImGui.openPopup(popupId);
        }
        ImGuiViewport viewport = ImGui.getMainViewport();
        ImGui.setNextWindowPos(viewport.getCenterX(), viewport.getCenterY(), ImGuiCond.Always, 0.5F, 0.5F);
        ImGui.setNextWindowSize(WIDTH, 0.0F);
        if (!ImGui.beginPopupModal(popupId, POPUP_FLAGS)) return;

        boolean confirmed = renderContent();
        confirmed |= renderButtons();
        if (confirmed && canConfirm()) {
            close();
            onConfirm();
        }
        ImGui.endPopup();
    }

    private boolean renderButtons() {
        String cancel = ModTranslation.message("ui.cancel").getString();
        String confirm = ModTranslation.message("ui.confirm").getString();
        float buttonsWidth = buttonWidth(cancel) + ImGui.getStyle().getItemSpacingX() + buttonWidth(confirm);
        ImGui.spacing();
        ImGui.setCursorPosX(ImGui.getCursorPosX() + ImGui.getContentRegionAvailX() - buttonsWidth);
        if (ImGui.button(cancel + "###cancel")) {
            close();
        }
        ImGui.sameLine();
        ImGui.beginDisabled(!canConfirm());
        boolean clicked = ImGui.button(confirm + "###confirm");
        ImGui.endDisabled();
        return clicked;
    }

    private static float buttonWidth(String label) {
        return ImGui.calcTextSizeX(label) + ImGui.getStyle().getFramePaddingX() * 2;
    }

    private void close() {
        ImGui.closeCurrentPopup();
        onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
