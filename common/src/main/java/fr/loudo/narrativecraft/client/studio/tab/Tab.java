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

package fr.loudo.narrativecraft.client.studio.tab;

import fr.loudo.narrativecraft.client.studio.session.StudioSessionClient;
import fr.loudo.narrativecraft.narrative.scene.Scene;

public class Tab {

    private final Scene scene;
    private final StudioSessionClient session = new StudioSessionClient();
    private String path;
    private boolean isSaved;

    public Tab(Scene scene, boolean isSaved) {
        this.scene = scene;
        this.isSaved = isSaved;
    }

    public Scene getScene() {
        return scene;
    }

    public StudioSessionClient getSession() {
        return session;
    }

    public boolean isSaved() {
        return isSaved;
    }

    public void setSaved(boolean saved) {
        isSaved = saved;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }
}
