package dev.stardewvalley.farming;

import java.util.Locale;

public enum CropType {
    PARSNIP("Parsnip", 4, 35),
    POTATO("Potato", 6, 80),
    CAULIFLOWER("Cauliflower", 12, 175),
    GREEN_BEAN("Green Bean", 10, 40),
    STRAWBERRY("Strawberry", 8, 120),
    MELON("Melon", 12, 250),
    BLUEBERRY("Blueberry", 13, 50),
    PUMPKIN("Pumpkin", 13, 320),
    CRANBERRY("Cranberry", 7, 75),
    WHEAT("Wheat", 4, 25),
    CORN("Corn", 14, 50);

    private final String displayName;
    private final int growthDays;
    private final int sellPrice;

    CropType(String displayName, int growthDays, int sellPrice) {
        this.displayName = displayName;
        this.growthDays = growthDays;
        this.sellPrice = sellPrice;
    }

    public String displayName() { return displayName; }
    public int growthDays() { return growthDays; }
    public int sellPrice() { return sellPrice; }

    public static CropType fromName(String name) {
        return valueOf(name.toUpperCase(Locale.ROOT));
    }
}
