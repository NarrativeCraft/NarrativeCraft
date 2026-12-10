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

package fr.loudo.narrativecraft.files;

import fr.loudo.narrativecraft.studio.assets.Tree;
import java.io.File;

public class AssetsFile {

    private final File narrativeFolder;

    public AssetsFile(File narrativeFolder) {
        this.narrativeFolder = narrativeFolder;
    }

    public Tree generateTree() {
        return generateTree(narrativeFolder);
    }

    private Tree generateTree(File file) {
        Tree tree = new Tree(file.getName(), file.isDirectory());
        File[] files = file.listFiles();
        if (files != null) {
            for (File subFile : files) {
                tree.addChild(generateTree(subFile));
            }
        }
        return tree;
    }
}
