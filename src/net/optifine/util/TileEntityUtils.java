package net.optifine.util;

import net.minecraft.src.Config;
import net.minecraft.tileentity.*;
import net.minecraft.util.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.IWorldNameable;

public class TileEntityUtils {
    public static String getTileEntityName(IBlockAccess blockAccess, BlockPos blockPos) {
        TileEntity tileentity = blockAccess.getTileEntity(blockPos);
        return getTileEntityName(tileentity);
    }

    public static String getTileEntityName(TileEntity te) {
        if (!(te instanceof IWorldNameable iworldnameable)) {
            return null;
        } else {
            updateTileEntityName(te);
            return !iworldnameable.hasCustomName() ? null : iworldnameable.getName();
        }
    }

    public static void updateTileEntityName(TileEntity te) {
        BlockPos blockpos = te.getPos();
        String s = getTileEntityRawName(te);

        if (s == null) {
            String s1 = getServerTileEntityRawName(blockpos);
            s1 = Config.normalize(s1);
            setTileEntityRawName(te, s1);
        }
    }

    public static String getServerTileEntityRawName(BlockPos blockPos) {
        TileEntity tileentity = IntegratedServerUtils.getTileEntity(blockPos);
        return tileentity == null ? null : getTileEntityRawName(tileentity);
    }

    public static String getTileEntityRawName(TileEntity te) {
        if (te instanceof TileEntityBeacon beacon) {
            return beacon.customName;
        } else if (te instanceof TileEntityBrewingStand brewingStand) {
            return brewingStand.customName;
        } else if (te instanceof TileEntityEnchantmentTable enchantTable) {
            return enchantTable.customName;
        } else if (te instanceof TileEntityFurnace furnace) {
            return furnace.furnaceCustomName;
        } else if (te instanceof IWorldNameable nameable) {
            if (nameable.hasCustomName()) {
                return nameable.getName();
            }
        }

        return null;
    }

    public static void setTileEntityRawName(TileEntity te, String name) {
        if (te instanceof TileEntityBeacon beacon) {
            beacon.customName = name;
        } else if (te instanceof TileEntityBrewingStand brewingStand) {
            brewingStand.customName = name;
        } else if (te instanceof TileEntityEnchantmentTable enchantTable) {
            enchantTable.customName = name;
        } else if (te instanceof TileEntityFurnace furnace) {
            furnace.furnaceCustomName = name;
        } else if (te instanceof TileEntityChest chest) {
            chest.setCustomName(name);
        } else if (te instanceof TileEntityDispenser dispenser) {
            dispenser.setCustomName(name);
        } else if (te instanceof TileEntityHopper hopper) {
            hopper.setCustomName(name);
        }
    }
}