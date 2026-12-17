package jp.co.yuzusoft.draclock.application;

import android.app.Activity;
import android.os.Build;
import android.view.View;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/** Applies immersive sticky mode to every activity without linking API 14 callbacks on old Android. */
public final class FullScreenApplication extends StrictModeApplication {
    private static final int SYSTEM_UI_FLAGS = 0x0100 | 0x0004 | 0x0002 | 0x1000;

    @Override
    public void onCreate() {
        super.onCreate();
        if (Build.VERSION.SDK_INT < 14) return;

        try {
            Class<?> callbackType = Class.forName("android.app.Application$ActivityLifecycleCallbacks");
            Object callback = Proxy.newProxyInstance(
                    getClassLoader(),
                    new Class<?>[] { callbackType },
                    new ActivityCallback());
            Method register = getClass().getMethod("registerActivityLifecycleCallbacks", callbackType);
            register.invoke(this, callback);
        } catch (Exception ignored) {
            // The main activity also reapplies immersive mode on resume and focus changes.
        }
    }

    public static void hideSystemBars(Activity activity) {
        if (Build.VERSION.SDK_INT < 11 || activity == null) return;
        int flags = SYSTEM_UI_FLAGS;
        if (Build.VERSION.SDK_INT < 19) flags &= ~0x1000;
        View decor = activity.getWindow().getDecorView();
        try {
            View.class.getMethod("setSystemUiVisibility", Integer.TYPE)
                    .invoke(decor, Integer.valueOf(flags));
        } catch (Exception ignored) {
            // This API is unavailable on Android releases before immersive system UI support.
        }
    }

    private static final class ActivityCallback implements InvocationHandler {
        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            if (("onActivityCreated".equals(name) || "onActivityResumed".equals(name))
                    && args != null && args.length > 0 && args[0] instanceof Activity) {
                hideSystemBars((Activity) args[0]);
            }
            if ("hashCode".equals(name)) return Integer.valueOf(System.identityHashCode(proxy));
            if ("equals".equals(name)) return Boolean.valueOf(proxy == (args == null ? null : args[0]));
            if ("toString".equals(name)) return "DRACLOCK immersive mode callback";
            return null;
        }
    }
}
