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

package fr.loudo.narrativecraft.client.studio.ui;

import fr.loudo.narrativecraft.api.util.Icons;
import fr.loudo.narrativecraft.client.imgui.ImGuiClient;
import fr.loudo.narrativecraft.client.imgui.ImGuiRenderableClient;
import imgui.ImDrawList;
import imgui.ImGui;
import imgui.ImGuiIO;
import imgui.ImGuiViewport;
import imgui.flag.ImGuiCond;
import imgui.flag.ImGuiWindowFlags;

public final class ToastClient implements ImGuiRenderableClient {

    public static final long DEFAULT_DURATION_MS = 5_000L;

    private static final ToastClient INSTANCE = new ToastClient();
    private static final float MARGIN = 12.0F;
    private static final float LINE_HEIGHT = 3.0F;
    private static final float MAX_TEXT_WIDTH_IN_FONT_SIZE = 25.0F;
    private static final int WINDOW_FLAGS = ImGuiWindowFlags.NoDecoration
            | ImGuiWindowFlags.AlwaysAutoResize
            | ImGuiWindowFlags.NoSavedSettings
            | ImGuiWindowFlags.NoFocusOnAppearing
            | ImGuiWindowFlags.NoNav
            | ImGuiWindowFlags.NoMove
            | ImGuiWindowFlags.NoDocking;

    private String message;
    private int color;
    private long expiresAt;

    private ToastClient() {}

    public static void show(String message, int color) {
        show(message, color, DEFAULT_DURATION_MS);
    }

    public static void show(String message, int color, long durationMs) {
        INSTANCE.message = message;
        INSTANCE.color = color;
        INSTANCE.expiresAt = System.currentTimeMillis() + durationMs;
        ImGuiClient.getInstance().addOverlay(INSTANCE);
    }

    public static void close() {
        ImGuiClient.getInstance().removeOverlay(INSTANCE);
    }

    @Override
    public void render(ImGuiIO io) {
        if (System.currentTimeMillis() >= expiresAt) {
            close();
            return;
        }
        ImGuiViewport viewport = ImGui.getMainViewport();
        ImGui.setNextWindowPos(
                viewport.getWorkPosX() + viewport.getWorkSizeX() - MARGIN,
                viewport.getWorkPosY() + viewport.getWorkSizeY() - MARGIN,
                ImGuiCond.Always,
                1.0F,
                1.0F);
        if (ImGui.begin("##toast", WINDOW_FLAGS)) {
            // Keeps the toast over the other windows even after one of them was focused
            imgui.internal.ImGui.bringWindowToDisplayFront(imgui.internal.ImGui.getCurrentWindow());

            ImGui.pushTextWrapPos(ImGui.getFontSize() * MAX_TEXT_WIDTH_IN_FONT_SIZE);
            ImGui.textColored(color, message);
            ImGui.popTextWrapPos();
            ImGui.sameLine();
            if (ImGui.smallButton(Icons.XMARK + "##toast_close")) {
                close();
            }

            // Drawn last so the line takes the final width of the window
            ImDrawList drawList = ImGui.getWindowDrawList();
            float x = ImGui.getWindowPosX();
            float y = ImGui.getWindowPosY();
            float width = ImGui.getWindowWidth();
            // The window draw list clips to the inner rect (inside the padding), which would cut the line
            drawList.pushClipRect(x, y, x + width, y + LINE_HEIGHT, false);
            drawList.addRectFilled(x, y, x + width, y + LINE_HEIGHT, color);
            drawList.popClipRect();
        }
        ImGui.end();
    }
}
