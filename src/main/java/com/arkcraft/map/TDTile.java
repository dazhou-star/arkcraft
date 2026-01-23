package com.arkcraft.map;

import net.minecraft.core.BlockPos;

public class TDTile {

    /** 单位地块坐标 */
    public final TilePos pos;

    /** 单位地块中心方块（世界坐标） */
    public final BlockPos center;

    /** 中心方块高度 */
    public final int centerY;

    /** 地块类型 */
    public TileType type = TileType.INVALID;

    /** 是否满足部署条件 */
    public boolean deployable = false;

    /** 是否已被占用 */
    public boolean occupied = false;

    public TDTile(TilePos pos, BlockPos center, int centerY) {
        this.pos = pos;
        this.center = center;
        this.centerY = centerY;
    }
}
