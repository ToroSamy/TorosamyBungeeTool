package net.torosamy.torosamyBungeeTool.listener;

import io.netty.channel.Channel;
import net.md_5.bungee.api.event.PostLoginEvent;
import net.md_5.bungee.api.event.PreLoginEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import net.torosamy.torosamyBungeeTool.config.ConfigManager;
import net.torosamy.torosamyBungeeTool.joinfailure.KickInterceptor;
import net.torosamy.torosamyBungeeTool.utils.MessageUtils;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * 在玩家连接建立时装上 {@link KickInterceptor}.
 * <p>
 * BungeeCord 没有暴露断线原因的事件(进入子服失败、重复登录等提示都是代理直接写出的),
 * 因此只能从连接内部取出 Netty 通道后拦截断线包.
 */
public class JoinFailureListener implements Listener {
    private static volatile Method getChMethod;

    private static volatile Field chWrapperField;

    private static volatile Method getHandleMethod;

    private boolean warned;

    @EventHandler
    public void onPreLogin(PreLoginEvent event) {
        install(channelOf(event.getConnection()));
    }

    @EventHandler
    public void onPostLogin(PostLoginEvent event) {
        Channel channel = channelOf(event.getPlayer());

        if (channel == null) {
            return;
        }

        install(channel);

        if (channel.pipeline().get(KickInterceptor.NAME) instanceof KickInterceptor interceptor) {
            interceptor.attach(event.getPlayer());
        }
    }

    private void install(Channel channel) {
        if (channel == null || channel.pipeline().get(KickInterceptor.NAME) != null) {
            return;
        }

        try {
            channel.pipeline().addLast(KickInterceptor.NAME, new KickInterceptor());
        } catch (RuntimeException | LinkageError exception) {
            warnOnce(exception);
        }
    }

    private Channel channelOf(Object connection) {
        if (connection == null) {
            return null;
        }

        try {
            Object wrapper = channelWrapper(connection);

            if (wrapper == null) {
                return null;
            }

            Method getHandle = getHandleMethod;

            if (getHandle == null) {
                getHandle = wrapper.getClass().getMethod("getHandle");
                getHandleMethod = getHandle;
            }

            return (Channel) getHandle.invoke(wrapper);
        } catch (ReflectiveOperationException | RuntimeException exception) {
            warnOnce(exception);
            return null;
        }
    }

    private static Object channelWrapper(Object connection) throws ReflectiveOperationException {
        Method getCh = getChMethod;

        if (getCh == null || !getCh.getDeclaringClass().isInstance(connection)) {
            getCh = findGetCh(connection.getClass());

            if (getCh != null) {
                getChMethod = getCh;
            }
        }

        if (getCh != null) {
            return getCh.invoke(connection);
        }

        Field field = chWrapperField;

        if (field == null || field.getDeclaringClass() != connection.getClass()) {
            field = connection.getClass().getDeclaredField("ch");
            field.setAccessible(true);
            chWrapperField = field;
        }

        return field.get(connection);
    }

    private static Method findGetCh(Class<?> type) {
        try {
            return type.getMethod("getCh");
        } catch (NoSuchMethodException exception) {
            return null;
        }
    }

    private void warnOnce(Throwable throwable) {
        if (warned) {
            return;
        }

        warned = true;
        MessageUtils.WARNING(ConfigManager.messages_logJoinFailureInterceptFailed(), throwable);
    }
}
