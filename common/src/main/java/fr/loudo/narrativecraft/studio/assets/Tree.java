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

package fr.loudo.narrativecraft.studio.assets;

import fr.loudo.narrativecraft.api.util.Icons;
import fr.loudo.narrativecraft.client.registry.TreeIconFileRegistryImpl;
import fr.loudo.narrativecraft.util.Util;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Tree {

    private final String name;
    private final boolean directory;
    private final List<Tree> child = new ArrayList<>();
    private Tree parent;

    public Tree(String name, boolean directory) {
        this.name = name;
        this.directory = directory;
    }

    public void addChild(Tree tree) {
        if (!directory) {
            throw new IllegalStateException("Cannot add a child to file " + getPath());
        }
        for (Tree ancestor = this; ancestor != null; ancestor = ancestor.parent) {
            if (ancestor == tree) {
                throw new IllegalArgumentException("Cannot move " + tree.getPath() + " inside itself");
            }
        }
        if (tree.parent != null) {
            tree.parent.removeChild(tree);
        }
        child.add(tree);
        tree.parent = this;
    }

    public boolean removeChild(Tree tree) {
        if (!child.remove(tree)) {
            return false;
        }
        tree.parent = null;
        return true;
    }

    public boolean removeChild(String name) {
        for (Tree tree : child) {
            if (tree.name.equals(name)) {
                return removeChild(tree);
            }
        }
        return false;
    }

    public String getPath() {
        if (parent == null) {
            return "";
        }
        String parentPath = parent.getPath();
        return parentPath.isEmpty() ? name : parentPath + "/" + name;
    }

    public String getName() {
        return name;
    }

    public String getNameWithoutExtension() {
        return name.substring(0, name.length() - getExtension().length());
    }

    public String getExtension() {
        return directory ? "" : Util.getFileExtension(name);
    }

    public String resolveName() {
        String icon;
        if (directory) {
            icon = Icons.FOLDER;
        } else {
            icon = TreeIconFileRegistryImpl.getInstance().getIcon(Util.getFileExtension(name));
        }
        return (icon != null ? icon : Icons.FILE) + " " + name;
    }

    public boolean isDirectory() {
        return directory;
    }

    public String getKind() {
        return directory ? "folder" : "file";
    }

    public Tree getParent() {
        return parent;
    }

    public List<Tree> getChild() {
        return Collections.unmodifiableList(child);
    }
}
