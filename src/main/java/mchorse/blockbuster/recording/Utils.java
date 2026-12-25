package mchorse.blockbuster.recording;

import net.minecraftforge.common.DimensionManager;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class Utils
{
    /**
     * Whether the name stays within the folder it's looked up in. Names also come from clients.
     */
    public static boolean isSafeName(String name)
    {
        if (name == null || name.startsWith("/") || name.indexOf('\\') >= 0 || name.indexOf(':') >= 0 || name.indexOf('\0') >= 0)
        {
            return false;
        }

        for (String part : name.split("/"))
        {
            if (part.equals("..") || part.equals("."))
            {
                return false;
            }
        }

        return true;
    }

    /**
     * Get path to server file in given folder
     */
    public static File serverFile(String folder, String filename)
    {
        File file = new File(DimensionManager.getCurrentSaveRootDirectory() + "/" + folder);

        if (!file.exists())
        {
            file.mkdirs();
        }

        if (!isSafeName(filename))
        {
            /* Such a file never exists */
            return new File(file, "_.dat");
        }

        return new File(file, filename + ".dat");
    }

    /**
     * Get list of all available replays
     */
    public static List<String> serverFiles(String folder)
    {
        List<String> list = new ArrayList<String>();
        File replays = new File(DimensionManager.getCurrentSaveRootDirectory() + "/" + folder);
        File[] files = replays.listFiles();

        if (files == null)
        {
            return list;
        }

        for (File file : files)
        {
            String name = file.getName();

            if (file.isFile() && name.endsWith(".dat"))
            {
                int index = name.lastIndexOf(".");

                list.add(name.substring(0, index));
            }
        }

        return list;
    }
}