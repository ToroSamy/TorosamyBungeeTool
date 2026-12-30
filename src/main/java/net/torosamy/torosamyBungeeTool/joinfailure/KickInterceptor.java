package net.torosamy.torosamyBungeeTool.joinfailure;

import io.netty.channel.Channel;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.protocol.packet.Kick;
import net.torosamy.torosamyBungeeTool.TorosamyBungeeTool;
import net.torosamy.torosamyBungeeTool.config.ConfigManager;

/**
 * 改写发往客户端的断线包, 把 BungeeCord 自带的英文原因替换成统一提示.
 * <p>
 * 只在玩家还没进入任何子服时(即进服失败)生效, 避免把正常踢出、重启关服等提示也覆盖掉.
 */
public final class KickInterceptor extends ChannelDuplexHandler {
    public static final String NAME = "torosamybungeetool-join-failure";

    private volatile ProxiedPlayer player;

    /**
     * 登录完成后绑定玩家, 用于判断当前是否已经身处某个子服.
     */
    public KickInterceptor() {
    }

    public void attach(ProxiedPlayer player) {
        this.player = player;
    }

    @Override
    public void write(ChannelHandlerContext context, Object message, ChannelPromise promise) throws Exception {
        if (message instanceof Kick kick && shouldRewrite()) {
            if (ConfigManager.joinFailure_enabled()) {
                kick.setMessage(TextComponent.fromLegacy(
                        ChatColor.translateAlternateColorCodes('&', ConfigManager.joinFailure_message())
                ));
            }
        }

        super.write(context, message, promise);
    }

    private boolean shouldRewrite() {
        ProxiedPlayer current = player;

        // 还在登录阶段, 或者没有连上任何子服, 都算进服失败
        return current == null || current.getServer() == null;
    }
}
