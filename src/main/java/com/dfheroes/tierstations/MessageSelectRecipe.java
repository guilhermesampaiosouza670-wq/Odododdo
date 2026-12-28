package com.dfheroes.tierstations;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class MessageSelectRecipe implements IMessage {
    private int tier;
    private int index;

    public MessageSelectRecipe() {}
    public MessageSelectRecipe(int tier, int index) { this.tier = tier; this.index = index; }

    @Override public void fromBytes(ByteBuf buf) { tier = buf.readInt(); index = buf.readInt(); }
    @Override public void toBytes(ByteBuf buf) { buf.writeInt(tier); buf.writeInt(index); }

    public static class Handler implements IMessageHandler<MessageSelectRecipe, IMessage> {
        @Override
        public IMessage onMessage(final MessageSelectRecipe message, final MessageContext context) {
            final EntityPlayerMP player = context.getServerHandler().player;
            player.getServerWorld().addScheduledTask(new Runnable() {
                @Override public void run() {
                    if (player.openContainer instanceof ContainerTierStation) {
                        ContainerTierStation container = (ContainerTierStation) player.openContainer;
                        if (container.getTier() == message.tier) container.selectRecipe(message.index);
                    }
                }
            });
            return null;
        }
    }
}
