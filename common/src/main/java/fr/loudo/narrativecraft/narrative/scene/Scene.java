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

package fr.loudo.narrativecraft.narrative.scene;

import fr.loudo.narrativecraft.util.ModTranslation;
import java.util.UUID;

public class Scene {

    public static Scene createNew() {
        return new Scene(UUID.randomUUID(), "", new SceneData());
    }

    private final UUID id;
    private final SceneData data;
    private String name;

    public Scene(UUID id, String name, SceneData data) {
        this.id = id;
        this.name = name;
        this.data = data;
    }

    public boolean isNew() {
        return name.isEmpty();
    }

    public UUID getId() {
        return id;
    }

    public String getTabName() {
        return name.isEmpty() ? ModTranslation.message("studio.tabs.empty").getString() : name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public SceneData getData() {
        return data;
    }
}
