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
