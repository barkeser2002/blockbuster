package mchorse.blockbuster.utils;

import mchorse.blockbuster.common.GunProps;
import mchorse.blockbuster.common.item.ItemGun;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;

/**
 * NBT utilities
 *
 * This class provides different method for working with NBT
 */
public class NBTUtils
{
    private static final NBTTagCompound[] GUN_TAGS = new NBTTagCompound[8];
    private static final GunProps[] GUN_PROPS = new GunProps[8];
    private static int gunIndex;

    public static boolean saveGunProps(ItemStack stack, NBTTagCompound tag)
    {
        if (!(stack.getItem() instanceof ItemGun))
        {
            return false;
        }

        if (!stack.hasTagCompound())
        {
            stack.setTagCompound(new NBTTagCompound());
        }

        if (stack.hasTagCompound())
        {
            stack.getTagCompound().setTag("Gun", tag);

            return true;
        }

        return false;
    }

    /**
     * Get gun properties for reading only. Parsing gun properties creates
     * every morph of the gun, which is too much to do every frame. The gun's
     * tag gets replaced every time properties are saved, so same tag means
     * same properties.
     */
    public static GunProps getCachedGunProps(ItemStack stack)
    {
        NBTTagCompound tag = stack.getItem() instanceof ItemGun ? stack.getTagCompound() : null;

        if (tag == null || !tag.hasKey("Gun", 10))
        {
            return getGunProps(stack);
        }

        NBTTagCompound gun = tag.getCompoundTag("Gun");

        synchronized (GUN_TAGS)
        {
            for (int i = 0; i < GUN_TAGS.length; i++)
            {
                if (GUN_TAGS[i] == gun)
                {
                    return GUN_PROPS[i];
                }
            }

            GunProps props = new GunProps(gun);

            GUN_TAGS[gunIndex] = gun;
            GUN_PROPS[gunIndex] = props;
            gunIndex = (gunIndex + 1) % GUN_TAGS.length;

            return props;
        }
    }

    public static GunProps getGunProps(ItemStack stack)
    {
        if (!(stack.getItem() instanceof ItemGun))
        {
            return null;
        }

        if (stack.hasTagCompound())
        {
            NBTTagCompound tag = stack.getTagCompound();

            if (tag.hasKey("Gun"))
            {
                return new GunProps(tag.getCompoundTag("Gun"));
            }
        }

        return new GunProps();
    }

    /* BlockPos */

    /**
     * Save given {@link BlockPos} into {@link NBTTagCompound} tag
     */
    public static void saveBlockPos(String key, NBTTagCompound tag, BlockPos pos)
    {
        tag.setInteger(key + "X", pos.getX());
        tag.setInteger(key + "Y", pos.getY());
        tag.setInteger(key + "Z", pos.getZ());
    }

    /**
     * Get {@link BlockPos} position from {@link NBTTagCompound} tag
     */
    public static BlockPos getBlockPos(String key, NBTTagCompound tag)
    {
        String x = key + "X";
        String y = key + "Y";
        String z = key + "Z";

        if (tag == null || !tag.hasKey(x) || !tag.hasKey(y) || !tag.hasKey(z))
        {
            return null;
        }

        return new BlockPos(tag.getInteger(x), tag.getInteger(y), tag.getInteger(z));
    }
}