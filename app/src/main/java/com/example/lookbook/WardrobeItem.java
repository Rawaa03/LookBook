package com.example.lookbook;

/** A photographed closet piece and its local, background-removed image. */
public final class WardrobeItem {
    public final String id;
    public String category;
    public String name;
    public String color;
    public String brand;
    public final String imagePath;
    public final String placeholderIcon;

    public WardrobeItem(String id, String category, String name, String imagePath, String placeholderIcon) {
        this(id, category, name, imagePath, placeholderIcon, "", "");
    }

    public WardrobeItem(String id, String category, String name, String imagePath, String placeholderIcon, String color, String brand) {
        this.id = id;
        this.category = category;
        this.name = name;
        this.imagePath = imagePath;
        this.placeholderIcon = placeholderIcon;
        this.color = color == null ? "" : color;
        this.brand = brand == null ? "" : brand;
    }
}
