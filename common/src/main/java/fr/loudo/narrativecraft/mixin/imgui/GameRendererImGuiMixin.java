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

package fr.loudo.narrativecraft.mixin.imgui;

import fr.loudo.narrativecraft.client.imgui.ImGuiClient;
import fr.loudo.narrativecraft.client.studio.layout.LayoutWindowsClient;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.GameRenderState;
import net.minecraft.client.renderer.state.WindowRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererImGuiMixin {

    @Shadow
    @Final
    private GameRenderState gameRenderState;

    @Inject(method = "render", at = @At("RETURN"))
    private void narrativecraft$renderImGui(CallbackInfo ci) {
        ImGuiClient.getInstance().renderFrame();
    }

    @Inject(method = "extractWindow", at = @At("RETURN"))
    private void narrativecraft$resizeWindowCenterStudio(CallbackInfo ci) {
        LayoutWindowsClient layout = LayoutWindowsClient.getInstance();
        if (!layout.hasGameArea()) return;
        WindowRenderState windowState = this.gameRenderState.windowRenderState;
        windowState.width = layout.getGameWidth();
        windowState.height = layout.getGameHeight();
    }
}
