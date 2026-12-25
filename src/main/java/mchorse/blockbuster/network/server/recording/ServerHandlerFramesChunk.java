package mchorse.blockbuster.network.server.recording;

import java.io.IOException;

import mchorse.blockbuster.CommonProxy;
import mchorse.blockbuster.capabilities.recording.Recording;
import mchorse.blockbuster.network.common.recording.PacketFramesChunk;
import mchorse.blockbuster.recording.RecordUtils;
import mchorse.blockbuster.recording.data.FrameChunk;
import mchorse.blockbuster.recording.data.Record;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.entity.player.EntityPlayerMP;

public class ServerHandlerFramesChunk extends ServerMessageHandler<PacketFramesChunk>
{
    @Override
    public void run(EntityPlayerMP player, PacketFramesChunk message)
    {
        /* Only the player whose recording has just ended may send its frames */
        if (!player.getUniqueID().equals(CommonProxy.manager.awaiting.get(message.filename)))
        {
            return;
        }

        Record serverRecord = CommonProxy.manager.records.get(message.filename);
        FrameChunk chunk = CommonProxy.manager.chunks.get(message.filename);

        if (serverRecord == null)
        {
            return;
        }

        if (message.count <= 0 || message.count > FrameChunk.MAX_CHUNKS || message.index < 0 || message.index >= (chunk == null ? message.count : chunk.count))
        {
            return;
        }

        if (chunk == null)
        {
            chunk = new FrameChunk(message.count, message.offset);

            CommonProxy.manager.chunks.put(message.filename, chunk);
        }

        chunk.add(message.index, message.frames);

        if (chunk.isFilled())
        {
            try
            {
                Recording.get(player).addRecording(message.filename, System.currentTimeMillis());

                serverRecord.frames = chunk.compile(serverRecord.frames);
                serverRecord.save(RecordUtils.replayFile(message.filename));
                serverRecord.fillMissingActions();

                CommonProxy.manager.chunks.remove(message.filename);
                CommonProxy.manager.awaiting.remove(message.filename);
            }
            catch (IOException e)
            {
                e.printStackTrace();
            }
        }
    }
}