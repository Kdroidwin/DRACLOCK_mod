package jp.co.yuzusoft.draclock.activity;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.SurfaceView;
import android.view.View;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.TextView;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import jp.co.yuzusoft.draclock.activity.menu.SettingListActivity;
import jp.co.yuzusoft.draclock.prefernce.AppPrefernce;

/** Adds a visible settings entry and refreshes the live surface after saved changes. */
public final class PatchedMainActivity extends MainActivity {
    private static final int SYSTEM_UI_FLAGS = 0x0100 | 0x0200 | 0x0400 | 0x0004 | 0x0002 | 0x1000;
    private boolean hasSavedSnapshot;
    private boolean surfaceSizeApplied;
    private int shownCharacter;
    private int shownCostume;
    private int shownExpression;
    private int shownBackground;
    private boolean shownGalleryBackground;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Set edge-to-edge before MainActivity inflates its SurfaceView and reads display metrics.
        applyImmersiveFullscreen();
        super.onCreate(savedInstanceState);
        applyImmersiveFullscreen();
        installSurfaceSizingListener();
        addSettingsButton();
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyImmersiveFullscreen();
        int character = AppPrefernce.getCharacterType(this);
        int costume = AppPrefernce.getCostumeType(this);
        int expression = AppPrefernce.getExpressionType(this);
        int background = AppPrefernce.getBackgroundType(this);
        boolean galleryBackground = AppPrefernce.getBackgroundGalleryModeFlag(this);

        boolean changed = hasSavedSnapshot &&
                (character != shownCharacter || costume != shownCostume ||
                 expression != shownExpression || background != shownBackground ||
                 galleryBackground != shownGalleryBackground);
        shownCharacter = character;
        shownCostume = costume;
        shownExpression = expression;
        shownBackground = background;
        shownGalleryBackground = galleryBackground;
        hasSavedSnapshot = true;

        if (changed) refreshMainActivity();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) applyImmersiveFullscreen();
    }

    private void applyImmersiveFullscreen() {
        if (Build.VERSION.SDK_INT < 11) return;
        int flags = SYSTEM_UI_FLAGS;
        if (Build.VERSION.SDK_INT < 19) flags &= ~0x1000;
        Window window = getWindow();
        if (Build.VERSION.SDK_INT >= 21) {
            window.addFlags(0x80000000);
            window.clearFlags(0x08000000);
            invokeWindowMethod(window, "setNavigationBarColor", Integer.valueOf(0));
        }
        if (Build.VERSION.SDK_INT >= 29) {
            invokeWindowMethod(window, "setNavigationBarContrastEnforced", Boolean.FALSE);
        }
        View decor = window.getDecorView();
        try {
            View.class.getMethod("setSystemUiVisibility", Integer.TYPE)
                    .invoke(decor, Integer.valueOf(flags));
        } catch (Exception ignored) {
            // Older Android versions do not support immersive system UI flags.
        }
    }

    private void invokeWindowMethod(Window window, String name, Object value) {
        try {
            Class<?> parameter = value instanceof Integer ? Integer.TYPE : Boolean.TYPE;
            Window.class.getMethod(name, parameter).invoke(window, value);
        } catch (Exception ignored) {
            // These transparent navigation bar APIs are only available on newer Android.
        }
    }

    private void installSurfaceSizingListener() {
        if (Build.VERSION.SDK_INT < 11) return;
        final View surface = findViewById(0x7f0b000d);
        if (!(surface instanceof SurfaceView)) return;
        try {
            final Class<?> listenerType = Class.forName("android.view.View$OnLayoutChangeListener");
            Object listener = Proxy.newProxyInstance(getClassLoader(), new Class<?>[] { listenerType },
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, Method method, Object[] args) {
                            String name = method.getName();
                            if ("hashCode".equals(name)) {
                                return Integer.valueOf(System.identityHashCode(proxy));
                            }
                            if ("equals".equals(name)) {
                                return Boolean.valueOf(proxy == (args == null ? null : args[0]));
                            }
                            if ("toString".equals(name)) return "DRACLOCK surface size listener";
                            if (!"onLayoutChange".equals(name) || args == null || args.length < 5) return null;

                            int width = ((Integer) args[3]).intValue() - ((Integer) args[1]).intValue();
                            int height = ((Integer) args[4]).intValue() - ((Integer) args[2]).intValue();
                            if (width > 0 && height > 0) {
                                boolean dimensionsChanged = updateSurfaceDimensions(surface, width, height);
                                if (dimensionsChanged || !surfaceSizeApplied) {
                                    try {
                                        ((SurfaceView) surface).getHolder().setFixedSize(width, height);
                                        surfaceSizeApplied = true;
                                    } catch (RuntimeException ignored) {
                                        // SurfaceHolder rejects size changes before a valid surface is ready.
                                    }
                                }
                            }
                            return null;
                        }
                    });
            View.class.getMethod("addOnLayoutChangeListener", listenerType).invoke(surface, listener);
        } catch (Exception ignored) {
            // Immersive flags still provide the normal layout if this API is unavailable.
        }
    }

    private boolean updateSurfaceDimensions(View surface, int width, int height) {
        try {
            Field widthField = surface.getClass().getDeclaredField("displayWidth");
            Field heightField = surface.getClass().getDeclaredField("displayHeight");
            widthField.setAccessible(true);
            heightField.setAccessible(true);
            if (widthField.getInt(surface) == width && heightField.getInt(surface) == height) return false;
            widthField.setInt(surface, width);
            heightField.setInt(surface, height);
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    private void refreshMainActivity() {
        // Recreate the view hierarchy and let Android deliver Surface callbacks in order.
        if (android.os.Build.VERSION.SDK_INT >= 11) {
            try {
                android.app.Activity.class.getMethod("recreate").invoke(this);
                return;
            } catch (Exception ignored) {
                // Fall through to a fresh activity instance on older Android releases.
            }
        }
        Intent intent = new Intent(this, PatchedMainActivity.class);
        startActivity(intent);
        finish();
    }

    private void addSettingsButton() {
        TextView button = new TextView(this);
        button.setText("設定");
        button.setTextColor(Color.WHITE);
        button.setTextSize(16.0f);
        button.setGravity(Gravity.CENTER);
        button.setMinWidth(dp(48));
        button.setMinimumHeight(dp(40));
        button.setPadding(dp(12), dp(8), dp(12), dp(8));
        GradientDrawable background = new GradientDrawable();
        background.setColor(0xCC222222);
        background.setCornerRadius(dp(8));
        button.setBackgroundDrawable(background);
        button.setContentDescription("設定メニューを開く");

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.RIGHT);
        params.setMargins(0, dp(8), dp(8), 0);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(PatchedMainActivity.this, SettingListActivity.class));
            }
        });
        addContentView(button, params);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
