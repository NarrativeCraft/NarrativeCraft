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
import fr.loudo.narrativecraft.client.events.OnGrabClient;
import fr.loudo.narrativecraft.client.events.OnMouseClickClient;
import fr.loudo.narrativecraft.client.studio.layout.LayoutWindowsClient;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {

    @Inject(method = "onButton", at = @At("RETURN"))
    private void narrativecraft$onMouseClickPost(
            long handle, MouseButtonInfo rawButtonInfo, int action, CallbackInfo ci) {
        OnMouseClickClient.onClickPost(handle, rawButtonInfo, action);
    }

    @Inject(method = "grabMouse", at = @At("HEAD"), cancellable = true)
    private void narrativecraft$onGrabPre(CallbackInfo ci) {
        if (OnGrabClient.onGrabPre()) {
            ci.cancel();
        }
    }

    @Inject(method = "getScaledXPos(Lcom/mojang/blaze3d/platform/Window;D)D", at = @At("HEAD"), cancellable = true)
    private static void narrativecraft$studioScaledXPos(Window window, double x, CallbackInfoReturnable<Double> cir) {
        LayoutWindowsClient layout = LayoutWindowsClient.getInstance();
        if (!layout.hasGameArea()) return;
        double framebufferX = x * window.getWidth() / window.getScreenWidth();
        cir.setReturnValue((framebufferX - layout.getGameX()) / window.getGuiScale());
    }

    @Inject(method = "getScaledYPos(Lcom/mojang/blaze3d/platform/Window;D)D", at = @At("HEAD"), cancellable = true)
    private static void narrativecraft$studioScaledYPos(Window window, double y, CallbackInfoReturnable<Double> cir) {
        LayoutWindowsClient layout = LayoutWindowsClient.getInstance();
        if (!layout.hasGameArea()) return;
        double framebufferY = y * window.getHeight() / window.getScreenHeight();
        cir.setReturnValue((framebufferY - layout.getGameY()) / window.getGuiScale());
    }
}
