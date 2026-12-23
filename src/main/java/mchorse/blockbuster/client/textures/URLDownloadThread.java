package mchorse.blockbuster.client.textures;

import mchorse.blockbuster.Blockbuster;
import net.minecraft.client.renderer.texture.AbstractTexture;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.util.Map;

import javax.imageio.ImageIO;

import mchorse.mclib.utils.ReflectionUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.util.ResourceLocation;

/**
 * URL download thread
 * 
 * This bad boy downloads a picture from internet and puts it into the 
 * texture manager's.
 */
public class URLDownloadThread implements Runnable
{
    /**
     * Look, MA! I'm Google Chrome on OS X!!! xD 
     */
    public static final String USER_AGENT = "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_11_6) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/70.0.3538.110 Safari/537.36";

    /**
     * Timeouts in milliseconds. Without them, a server that doesn't respond
     * would freeze the game forever
     */
    private static final int CONNECT_TIMEOUT = 10000;
    private static final int READ_TIMEOUT = 20000;

    private ResourceLocation url;

    public URLDownloadThread(ResourceLocation url)
    {
        this.url = url;
    }

    public static InputStream downloadImage(final ResourceLocation url) throws IOException
    {
        URLConnection con = new URL(url.toString()).openConnection();
        con.setRequestProperty("User-Agent", USER_AGENT);
        con.setConnectTimeout(CONNECT_TIMEOUT);
        con.setReadTimeout(READ_TIMEOUT);

        InputStream stream = con.getInputStream();
        String type = con.getHeaderField("Content-Type");

        if (type != null && !type.startsWith("image/"))
        {
            stream.close();

            return null;
        }

        return stream;
    }

    /**
     * Read the image from given stream and put it into texture manager. Must be
     * called on the client thread.
     */
    public static void addToManager(ResourceLocation url, InputStream is) throws IOException
    {
        BufferedImage image = ImageIO.read(is);

        if (image == null)
        {
            throw new IOException("Unknown image format: " + url);
        }

        addToManager(url, image);
    }

    public static void addToManager(ResourceLocation url, BufferedImage image)
    {
        SimpleTexture texture = new SimpleTexture(url);
        TextureUtil.uploadTextureImageAllocate(texture.getGlTextureId(), image, false, false);

        TextureManager manager = Minecraft.getMinecraft().renderEngine;
        Map<ResourceLocation, ITextureObject> map = ReflectionUtils.getTextures(manager);
        ITextureObject old = map.put(url, texture);

        if (old instanceof AbstractTexture)
        {
            ((AbstractTexture) old).deleteGlTexture();
        }
    }

    /**
     * Download and decode the picture in this thread, only uploading to the
     * video memory is done on the client thread
     */
    @Override
    public void run()
    {
        try (InputStream stream = downloadImage(this.url))
        {
            BufferedImage image = stream == null ? null : ImageIO.read(stream);

            if (image != null)
            {
                Minecraft.getMinecraft().addScheduledTask(() -> addToManager(this.url, image));
            }
        }
        catch (Exception e)
        {
            Blockbuster.LOGGER.warn("Couldn't download image {}: {}", this.url, e.toString());
        }
    }
}
