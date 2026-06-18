package com.magsnake.determinore.ore;

import net.minecraft.util.math.BlockPos;

public class OreMarker {
    public final BlockPos pos;
    public final OreType type;

    public OreMarker(BlockPos pos, OreType type) {
        this.pos = pos;
        this.type = type;
    }
}
