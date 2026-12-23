package mchorse.blockbuster.client.render.tileentity;

import java.util.IdentityHashMap;
import mchorse.blockbuster.ClientProxy;
import mchorse.blockbuster.common.tileentity.TileEntityModel;
import mchorse.mclib.utils.MatrixUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.vecmath.Matrix4f;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Model block's TEISR
 * 
 * This class is responsible for rendering model blocks in inventory
 */
@SideOnly(Side.CLIENT)
public class TileEntityModelItemStackRenderer extends TileEntityItemStackRenderer
{
    /**
     * Default tile entity model
     */
    public TileEntityModel def;

    /**
     * A cache of model TEs
     */
    public static final Map<NBTTagCompound, TEModel> models = new HashMap<NBTTagCompound, TEModel>();

    /**
     * Same models by tag's identity. Looking up in {@link #models} calculates
     * the hash of the whole tag (including the morph) every time. It's
     * cleared every tick, because tags can be changed in place.
     */
    private static final IdentityHashMap<NBTTagCompound, TEModel> frameCache = new IdentityHashMap<NBTTagCompound, TEModel>();

    private static boolean isRendering;

    public static void clearFrameCache()
    {
        frameCache.clear();
    }

    public static boolean isRendering()
    {
        return isRendering;
    }

    @Override
    public void renderByItem(ItemStack stack, float partialTicks)
    {
        /* Thank you Mojang, very cool! */
        partialTicks = Minecraft.getMinecraft().getRenderPartialTicks();

        if (this.def == null)
        {
            this.def = new TileEntityModel();
        }

        NBTTagCompound tag = stack.getTagCompound();

        if (tag != null)
        {
            TEModel model = frameCache.get(tag);

            if (model == null)
            {
                model = models.get(tag);
            }

            if (model == null)
            {
                TileEntityModel te = new TileEntityModel();
                te.readFromNBT(tag.getCompoundTag("BlockEntityTag"));

                model = new TEModel(te);
                /* Copied, because the hash of the key must never change */
                models.put(tag.copy(), model);
            }

            frameCache.put(tag, model);
            
            /*
             * timer in ticks when to remove items that are not rendered anymore
             * 5 should be enough to ensure that even with very low fps the model doesn't get removed unnecessarily
             */
            model.timer = 5;
            this.renderModel(model.model, partialTicks);

            return;
        }

        this.renderModel(this.def, partialTicks);
    }

    public void renderModel(TileEntityModel model, float partialTicks)
    {
        isRendering = true;

        try
        {
            ClientProxy.modelRenderer.render(model, 0, 0, 0, partialTicks, 0, 0);
        }
        finally
        {
            isRendering = false;
        }

        Minecraft mc = Minecraft.getMinecraft();
        TextureManager manager = mc.getTextureManager();

        manager.bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        mc.getTextureMapBlocks().setBlurMipmapDirect(false, true);
        mc.getTextureMapBlocks().setBlurMipmap(false, false);
    }

    /**
     * {@link TileEntityModel} wrapper class
     * 
     * This class allows to hold timer for unloading purpose (so objects 
     * won't get stuck in the map forever, which might cause memory 
     * leak) 
     */
    public static class TEModel
    {
        public int timer = 20;
        public TileEntityModel model;

        public TEModel(TileEntityModel model)
        {
            this.model = model;
        }
    }
}