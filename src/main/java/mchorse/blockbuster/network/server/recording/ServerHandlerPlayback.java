package mchorse.blockbuster.network.server.recording;

import net.minecraft.entity.Entity;
import mchorse.mclib.utils.OpHelper;
import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.blockbuster.network.common.recording.PacketPlayback;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.entity.player.EntityPlayerMP;

public class ServerHandlerPlayback extends ServerMessageHandler<PacketPlayback>
{
    @Override
    public void run(EntityPlayerMP player, PacketPlayback message)
    {
        if (!OpHelper.isPlayerOp(player))
        {
            return;
        }

        Entity entity = player.world.getEntityByID(message.id);
        EntityActor actor = entity instanceof EntityActor ? (EntityActor) entity : null;

        if (actor != null && actor.playback != null)
        {
            actor.playback.playing = message.state;
        }
    }
}
