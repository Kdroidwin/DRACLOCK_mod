package jp.co.yuzusoft.draclock.activity;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.SurfaceHolder;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import jp.co.yuzusoft.draclock.activity.menu.SettingListActivity;
import jp.co.yuzusoft.draclock.component.CharacterSurfaceView;
import jp.co.yuzusoft.draclock.prefernce.AppPrefernce;

/** Adds a visible settings entry and refreshes the live surface after saved changes. */
public final class PatchedMainActivity extends MainActivity {
    private boolean hasSavedSnapshot;
    private int shownCharacter;
    private int shownCostume;
    private int shownExpression;
    private int shownBackground;
    private boolean shownGalleryBackground;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        addSettingsButton();
    }

    @Override
    protected void onResume() {
        super.onResume();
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

        if (changed) refreshSurfaceFromPreferences();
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

    private void refreshSurfaceFromPreferences() {
        View view = findViewById(0x7f0b000d);
        if (view instanceof CharacterSurfaceView) {
            CharacterSurfaceView surface = (CharacterSurfaceView) view;
            SurfaceHolder holder = surface.getHolder();
            surface.surfaceChanged(holder, 0, surface.getWidth(), surface.getHeight());
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
