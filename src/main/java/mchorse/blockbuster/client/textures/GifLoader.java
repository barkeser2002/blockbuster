package mchorse.blockbuster.client.textures;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import at.dhyan.open_imaging.GifDecoder.GifImage;
import mchorse.blockbuster.utils.mclib.GifFolder;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * GIF loader
 *
 * Decodes GIF's frames in the background, so the game doesn't freeze, and
 * uploads them on the client thread afterwards. Until that, the first frame
 * is displayed. Decoded frames are released once they are in the video memory.
 */
@SideOnly(Side.CLIENT)
public class GifLoader
{
    /**
     * GIFs that are being decoded or uploaded
     */
    private static final Set<ResourceLocation> PENDING = Collections.newSetFromMap(new ConcurrentHashMap<ResourceLocation, Boolean>());

    /**
     * Images which are used by the background thread (only client thread
     * accesses it)
     */
    private static final Map<GifImage, Integer> DECODING = new IdentityHashMap<GifImage, Integer>();

    /**
     * Images which may have decoded frames in the memory (only client thread
     * accesses it)
     */
    private static final Set<GifImage> USED = Collections.newSetFromMap(new IdentityHashMap<GifImage, Boolean>());

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor((task) ->
    {
        Thread thread = new Thread(task, "Blockbuster GIF decoder");

        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY);

        return thread;
    });

    public static void load(ResourceLocation location, GifFolder gif)
    {
        if (GifProcessThread.THREADS.containsKey(location) || !PENDING.add(location))
        {
            return;
        }

        /* Textures can be requested from another thread (multi-skins) */
        Minecraft.getMinecraft().addScheduledTask(() ->
        {
            DECODING.merge(gif.gif, 1, Integer::sum);
            EXECUTOR.execute(() -> decode(location, gif));
        });
    }

    private static void decode(ResourceLocation location, GifFolder gif)
    {
        try
        {
            for (int i = 0, c = gif.gif.getFrameCount(); i < c; i++)
            {
                gif.gif.getFrame(i);
            }
        }
        catch (Throwable e)
        {
            /* The same error is going to be handled during uploading */
        }

        Minecraft.getMinecraft().addScheduledTask(() -> upload(location, gif));
    }

    private static void upload(ResourceLocation location, GifFolder gif)
    {
        try
        {
            GifProcessThread.create(location, gif);
        }
        finally
        {
            PENDING.remove(location);
            DECODING.computeIfPresent(gif.gif, (key, count) -> count > 1 ? count - 1 : null);
            markUsed(gif.gif);
        }
    }

    /**
     * Mark that given image was decoded, so it would be released later
     */
    public static void markUsed(GifImage image)
    {
        if (image != null && Minecraft.getMinecraft().isCallingFromMinecraftThread())
        {
            USED.add(image);
        }
    }

    /**
     * Release frames which were already uploaded (called every client tick)
     */
    public static void releaseUnused()
    {
        if (USED.isEmpty())
        {
            return;
        }

        Iterator<GifImage> it = USED.iterator();

        while (it.hasNext())
        {
            GifImage image = it.next();

            if (!DECODING.containsKey(image))
            {
                image.release();
                it.remove();
            }
        }
    }
}
