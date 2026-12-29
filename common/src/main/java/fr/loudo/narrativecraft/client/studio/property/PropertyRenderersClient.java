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

package fr.loudo.narrativecraft.client.studio.property;

import fr.loudo.narrativecraft.NarrativeCraftMod;
import fr.loudo.narrativecraft.api.NarrativeCraftAPI;
import fr.loudo.narrativecraft.api.client.studio.property.PropertyRenderer;
import fr.loudo.narrativecraft.api.client.studio.property.PropertyRendererRegistryClient;
import fr.loudo.narrativecraft.api.studio.node.property.Property;
import imgui.ImGui;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

public class PropertyRenderersClient {

    private final PropertyRendererRegistryClient registry =
            NarrativeCraftAPI.client().propertyRenderers();
    private final Map<Property<?>, PropertyRenderer<?>> renderers = new IdentityHashMap<>();
    private final Set<Class<?>> warnedTypes = new HashSet<>();

    public void render(Property<?> property) {
        rendererFor(property).render();
    }

    private PropertyRenderer<?> rendererFor(Property<?> property) {
        return renderers.computeIfAbsent(property, p -> {
            PropertyRenderer<?> renderer = registry.createRenderer(p);
            if (renderer != null) {
                return renderer;
            }
            if (warnedTypes.add(p.getClass())) {
                NarrativeCraftMod.LOGGER.warn(
                        "No renderer is registered for the property type {}: rendering it read-only",
                        p.getClass().getName());
            }
            return new MissingPropertyRenderer(p);
        });
    }

    private static final class MissingPropertyRenderer extends PropertyRenderer<Property<?>> {

        private MissingPropertyRenderer(Property<?> property) {
            super(property);
        }

        @Override
        protected void renderInput() {
            ImGui.textDisabled(String.valueOf(property.getValue()));
        }
    }
}
