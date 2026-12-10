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

package fr.loudo.narrativecraft.mixin;

import com.mojang.blaze3d.platform.Window;
import fr.loudo.narrativecraft.client.studio.layout.LayoutWindowsClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Window.class)
public class WindowMixin {

    @Shadow
    private int guiScale;

    @Shadow
    private int framebufferWidth;

    @Shadow
    private int framebufferHeight;

    @Inject(method = "getGuiScaledWidth", at = @At("HEAD"), cancellable = true)
    private void narrativecraft$studioGuiScaledWidth(CallbackInfoReturnable<Integer> cir) {
        LayoutWindowsClient layout = LayoutWindowsClient.getInstance();
        if (!layout.hasGameArea()) return;
        cir.setReturnValue((int) Math.ceil((double) layout.getGameWidth() / guiScale));
    }

    @Inject(method = "getGuiScaledHeight", at = @At("HEAD"), cancellable = true)
    private void narrativecraft$studioGuiScaledHeight(CallbackInfoReturnable<Integer> cir) {
        LayoutWindowsClient layout = LayoutWindowsClient.getInstance();
        if (!layout.hasGameArea()) return;
        cir.setReturnValue((int) Math.ceil((double) layout.getGameHeight() / guiScale));
    }

    @Redirect(
            method = "calculateScale",
            at = @At(value = "FIELD", target = "Lcom/mojang/blaze3d/platform/Window;framebufferWidth:I"))
    private int narrativecraft$studioScaleWidth(Window window) {
        LayoutWindowsClient layout = LayoutWindowsClient.getInstance();
        return layout.hasGameArea() ? layout.getGameWidth() : framebufferWidth;
    }

    @Redirect(
            method = "calculateScale",
            at = @At(value = "FIELD", target = "Lcom/mojang/blaze3d/platform/Window;framebufferHeight:I"))
    private int narrativecraft$studioScaleHeight(Window window) {
        LayoutWindowsClient layout = LayoutWindowsClient.getInstance();
        return layout.hasGameArea() ? layout.getGameHeight() : framebufferHeight;
    }
}
