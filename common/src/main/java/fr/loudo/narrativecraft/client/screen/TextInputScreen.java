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

import fr.loudo.narrativecraft.client.imgui.ImGuiRenderableClient;
import fr.loudo.narrativecraft.util.ModTranslation;
import imgui.ImGui;
import imgui.ImGuiIO;
import imgui.ImGuiViewport;
import imgui.flag.ImGuiCond;
import imgui.flag.ImGuiKey;
import imgui.flag.ImGuiWindowFlags;
import imgui.type.ImString;
import java.util.function.Consumer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class TextInputScreen extends Screen implements ImGuiRenderableClient {

    private static final String POPUP_ID = "###text_input";
    private static final float WIDTH = 400.0F;
    private static final int POPUP_FLAGS =
            ImGuiWindowFlags.NoResize | ImGuiWindowFlags.NoMove | ImGuiWindowFlags.NoSavedSettings;

    private final Consumer<String> onConfirm;
    protected final ImString text = new ImString(256);

    public TextInputScreen(Component title, Consumer<String> onConfirm) {
        super(title);
        this.onConfirm = onConfirm;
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

        boolean confirmed = renderInput();
        renderExtraSentences();
        confirmed |= renderButtons();
        if (confirmed && isTextValid()) {
            close();
            onConfirm.accept(text.get().trim());
        }
        ImGui.endPopup();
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
        ImGui.beginDisabled(!isTextValid());
        boolean clicked = ImGui.button(confirm + "###confirm");
        ImGui.endDisabled();
        return clicked;
    }

    protected boolean isTextValid() {
        return !text.get().isBlank();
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
