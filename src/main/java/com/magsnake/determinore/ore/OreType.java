package com.magsnake.determinore.ore;

import net.minecraft.world.dimension.DimensionTypes;

public enum OreType {
	DIAMOND("diamond", 0x00FFFF, DimensionTypes.OVERWORLD_ID.toString()),
	REDSTONE("redstone", 0xFF0000, DimensionTypes.OVERWORLD_ID.toString()),
	GOLD("gold", 0xFFD700, DimensionTypes.OVERWORLD_ID.toString()),
	IRON("iron", 0xD2B48C, DimensionTypes.OVERWORLD_ID.toString()),
	EMERALD("emerald", 0x50C878, DimensionTypes.OVERWORLD_ID.toString()),
	LAPIS("lapis", 0x0000FF, DimensionTypes.OVERWORLD_ID.toString()),
	COAL("coal", 0x2F4F4F, DimensionTypes.OVERWORLD_ID.toString()),
	COPPER("copper", 0xB87333, DimensionTypes.OVERWORLD_ID.toString()),
	ANCIENT_DEBRIS("ancient_debris", 0x8B4513, DimensionTypes.THE_NETHER_ID.toString());

    private final String id;
    private final int color;
    private final String dimension;

    OreType(String id, int color, String dimension) {
        this.id = id;
        this.color = color;
        this.dimension = dimension;
    }

    public String getId() {
        return id;
    }

    public int getColor() {
        return color;
    }

    public String getDimension() {
        return dimension;
    }

    public static OreType fromId(String id) {
        for (OreType type : values()) {
            if (type.id.equals(id)) return type;
        }
        return null;
    }
}
