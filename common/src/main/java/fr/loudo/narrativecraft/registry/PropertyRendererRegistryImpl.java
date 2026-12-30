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

package fr.loudo.narrativecraft.registry;

import fr.loudo.narrativecraft.api.client.studio.property.IntPropertyRenderer;
import fr.loudo.narrativecraft.api.client.studio.property.PropertyRenderer;
import fr.loudo.narrativecraft.api.client.studio.property.PropertyRendererFactory;
import fr.loudo.narrativecraft.api.client.studio.property.PropertyRendererRegistryClient;
import fr.loudo.narrativecraft.api.client.studio.property.StringListPropertyRenderer;
import fr.loudo.narrativecraft.api.client.studio.property.StringPropertyRenderer;
import fr.loudo.narrativecraft.api.studio.node.property.FloatProperty;
import fr.loudo.narrativecraft.api.studio.node.property.IntProperty;
import fr.loudo.narrativecraft.api.studio.node.property.Property;
import fr.loudo.narrativecraft.api.studio.node.property.StringListProperty;
import fr.loudo.narrativecraft.api.studio.node.property.StringProperty;
import fr.loudo.narrativecraft.client.studio.property.FloatPropertyRenderer;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

public class PropertyRendererRegistryImpl implements PropertyRendererRegistryClient {

    private static final PropertyRendererRegistryImpl INSTANCE = new PropertyRendererRegistryImpl();

    private final Map<Class<? extends Property<?>>, PropertyRendererFactory<?>> renderers = new HashMap<>();
    private boolean locked;

    private PropertyRendererRegistryImpl() {}

    public static void initialize() {
        INSTANCE.register(FloatProperty.class, FloatPropertyRenderer::new);
        INSTANCE.register(StringProperty.class, StringPropertyRenderer::new);
        INSTANCE.register(IntProperty.class, IntPropertyRenderer::new);
        INSTANCE.register(StringListProperty.class, StringListPropertyRenderer::new);
    }

    @Override
    public synchronized <P extends Property<?>> void register(
            Class<P> propertyType, PropertyRendererFactory<P> factory) {
        add(propertyType, factory);
    }

    private <P extends Property<?>> void add(Class<P> propertyType, PropertyRendererFactory<P> factory) {
        Objects.requireNonNull(propertyType, "propertyType");
        Objects.requireNonNull(factory, "factory");
        if (locked) {
            throw new IllegalStateException("Cannot register a renderer for " + propertyType.getName()
                    + ": property renderers must be registered before the studio opens");
        }
        if (renderers.putIfAbsent(propertyType, factory) != null) {
            throw new IllegalArgumentException(
                    "A renderer is already registered for the property " + propertyType.getName());
        }
    }

    @Override
    @Nullable
    public synchronized PropertyRenderer<?> createRenderer(Property<?> property) {
        Objects.requireNonNull(property, "property");
        for (Class<?> type = property.getClass(); type != null; type = type.getSuperclass()) {
            PropertyRendererFactory<?> factory = renderers.get(type);
            if (factory != null) {
                return create(factory, property);
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private static PropertyRenderer<?> create(PropertyRendererFactory<?> factory, Property<?> property) {
        return ((PropertyRendererFactory<Property<?>>) factory).create(property);
    }

    /**
     * Locks the registry, renderers must be registered before the studio opens.
     */
    public synchronized void lock() {
        locked = true;
    }

    public static PropertyRendererRegistryImpl getInstance() {
        return INSTANCE;
    }
}
