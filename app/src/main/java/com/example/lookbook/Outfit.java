package com.example.lookbook;

import java.util.ArrayList;
import java.util.List;

/** A saved combination of closet item IDs. */
public final class Outfit {
    public final String id;
    public String name;
    public String style;
    public final ArrayList<String> itemIds;

    public Outfit(String id, String name, List<String> itemIds) {
        this(id, name, "Casual", itemIds);
    }

    public Outfit(String id, String name, String style, List<String> itemIds) {
        this.id = id;
        this.name = name;
        this.style = style == null ? "Casual" : style;
        this.itemIds = new ArrayList<>(itemIds);
    }
}
