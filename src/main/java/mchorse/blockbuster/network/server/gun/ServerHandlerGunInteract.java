package mchorse.blockbuster.network.server.gun;

import mchorse.blockbuster.common.GunProps;
import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.blockbuster.common.item.ItemGun;
import mchorse.blockbuster.network.Dispatcher;
import mchorse.blockbuster.network.common.guns.PacketGunInteract;
import mchorse.blockbuster.utils.NBTUtils;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;

/**
 * \* User: Evanechecssss
 * \* https://evanechecssss.github.io
 * \
 */
public class ServerHandlerGunInteract extends ServerMessageHandler<PacketGunInteract>
{
    /**
     * The client counts the shot delay on its own and may be this many ticks ahead
     */
    private static final int DELAY_TOLERANCE = 2;

    @Override
    public void run(EntityPlayerMP player, PacketGunInteract packet)
    {
        /* The gun is always the one the player holds on the server, what the packet says about it doesn't count */
        ItemStack stack = player.getHeldItemMainhand().copy();
        GunProps props = NBTUtils.getGunProps(stack);

        if (props != null && props.storedShotDelay > 0 && props.storedShotDelay <= DELAY_TOLERANCE)
        {
            props.storedShotDelay = 0;
            NBTUtils.saveGunProps(stack, props.toNBT());
        }

        interactWithGun(player, player, stack);
    }

    public static void interactWithGun(EntityPlayerMP player, Entity entity, ItemStack stack)
    {
        if (!(stack.getItem() instanceof ItemGun))
        {
            return;
        }

        ItemGun gun = (ItemGun) stack.getItem();
        GunProps props = NBTUtils.getGunProps(stack);

        if (props == null)
        {
            return;
        }

        EntityPlayer entityPlayer = entity instanceof EntityPlayer ? (EntityPlayer) entity : ((EntityActor) entity).fakePlayer;

        if (props.state == ItemGun.GunState.READY_TO_SHOOT && (entity instanceof EntityActor || props.storedShotDelay == 0))
        {
            if (player != null)
            {
                Dispatcher.sendTo(new PacketGunInteract(stack, entity.getEntityId()), player);
            }

            gun.shootIt(stack, entityPlayer, entityPlayer.world);
        }
    }
}