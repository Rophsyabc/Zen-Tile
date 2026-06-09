import os

DRAWABLE_DIR = r"c:\Users\USER\Documents\zen-tile-voyage\android\app\src\main\res\drawable"
LAYOUT_DIR = r"c:\Users\USER\Documents\zen-tile-voyage\android\app\src\main\res\layout"

os.makedirs(DRAWABLE_DIR, exist_ok=True)
os.makedirs(LAYOUT_DIR, exist_ok=True)

drawables = {
    "bg_progress_fill.xml": """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <gradient android:startColor="#60a5fa" android:endColor="#34d399" android:type="linear" />
    <corners android:radius="100dp" />
</shape>""",

    "bg_circle_button.xml": """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="#33000000" />
    <stroke android:width="1dp" android:color="#33FFFFFF" />
</shape>""",

    "bg_pill_dark.xml": """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="#66000000" />
    <corners android:radius="100dp" />
    <stroke android:width="1dp" android:color="#1AFFFFFF" />
</shape>""",

    "bg_combo_badge.xml": """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <gradient android:startColor="#f59e0b" android:endColor="#ea580c" android:type="linear" />
    <corners android:radius="12dp" />
    <stroke android:width="2dp" android:color="#66FFFFFF" />
</shape>""",

    "bg_difficulty_badge.xml": """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="#00000000" />
    <corners android:radius="4dp" />
    <stroke android:width="1dp" android:color="#4D60a5fa" />
</shape>""",

    "bg_streak_badge.xml": """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="#33f97316" />
    <corners android:radius="100dp" />
    <stroke android:width="1dp" android:color="#4Df97316" />
</shape>""",

    "bg_collector_bar.xml": """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="#66000000" />
    <corners android:radius="24dp" />
    <stroke android:width="3dp" android:color="#4DFFFFFF" />
</shape>""",

    "bg_powerup_button.xml": """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="#1AFFFFFF" />
    <stroke android:width="2dp" android:color="#66FFFFFF" />
</shape>""",

    "bg_powerup_button_large.xml": """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="#33FFFFFF" />
    <stroke android:width="3dp" android:color="#66FFFFFF" />
</shape>""",

    "bg_collector_slot.xml": """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="#0DFFFFFF" />
    <corners android:radius="12dp" />
    <stroke android:width="2dp" android:color="#1AFFFFFF" android:dashWidth="4dp" android:dashGap="3dp" />
</shape>""",

    "bg_dialog.xml": """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="#1e293b" />
    <corners android:radius="28dp" />
    <stroke android:width="1dp" android:color="#1AFFFFFF" />
</shape>""",

    "bg_button_primary.xml": """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="#FFFFFF" />
    <corners android:radius="16dp" />
</shape>""",

    "bg_button_blue.xml": """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <gradient android:startColor="#3b82f6" android:endColor="#4f46e5" android:type="linear" />
    <corners android:radius="16dp" />
</shape>""",

    "bg_button_amber.xml": """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <gradient android:startColor="#f59e0b" android:endColor="#d97706" android:type="linear" />
    <corners android:radius="16dp" />
</shape>""",

    "bg_button_disabled.xml": """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="#334155" />
    <corners android:radius="16dp" />
</shape>""",

    "bg_switch_on.xml": """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="#3b82f6" />
</shape>""",

    "bg_switch_off.xml": """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="#475569" />
</shape>""",

    "bg_win_overlay.xml": """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="#E6000000" />
</shape>""",

    "bg_lose_overlay.xml": """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="#E6000000" />
</shape>""",

    "ic_map.xml": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
  <path
      android:fillColor="#FFFFFF"
      android:pathData="M20.5 3l-.16.03L15 5.1 9 3 3.36 4.9c-.21.07-.36.25-.36.48V20.5c0 .28.22.5.5.5l.16-.03L9 18.9l6 2.1 5.64-1.9c.21-.07.36-.25.36-.48V3.5c0-.28-.22-.5-.5-.5zM15 19l-6-2.11V5l6 2.11V19z"/>
</vector>""",

    "ic_help.xml": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
  <path
      android:fillColor="#FFFFFF"
      android:pathData="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 17h-2v-2h2v2zm2.07-7.75l-.9.92C13.45 12.9 13 13.5 13 15h-2v-.5c0-1.1.45-2.1 1.17-2.83l1.24-1.26c.37-.36.59-.86.59-1.41 0-1.1-.9-2-2-2s-2 .9-2 2H8c0-2.21 1.79-4 4-4s4 1.79 4 4c0 .88-.36 1.68-.93 2.25z"/>
</vector>""",

    "ic_settings.xml": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
  <path
      android:fillColor="#FFFFFF"
      android:pathData="M19.14 12.94c.04-.3.06-.61.06-.94 0-.32-.02-.64-.07-.94l2.03-1.58c.18-.14.23-.41.12-.61l-1.92-3.32c-.12-.22-.37-.29-.59-.22l-2.39.96c-.5-.38-1.03-.7-1.62-.94l-.36-2.54c-.04-.24-.24-.41-.48-.41h-3.84c-.24 0-.43.17-.47.41l-.36 2.54c-.59.24-1.13.57-1.62.94l-2.39-.96c-.22-.08-.47 0-.59.22L2.74 8.87c-.12.21-.08.47.12.61l2.03 1.58c-.05.3-.07.62-.07.94s.02.64.07.94l-2.03 1.58c-.18.14-.23.41-.12.61l1.92 3.32c.12.22.37.29.59.22l2.39-.96c.5.38 1.03.7 1.62.94l.36 2.54c.05.24.24.41.48.41h3.84c.24 0 .44-.17.47-.41l.36-2.54c.59-.24 1.13-.56 1.62-.94l2.39.96c.22.08.47 0 .59-.22l1.92-3.32c.12-.22.07-.47-.12-.61l-2.01-1.58zM12 15.6c-1.98 0-3.6-1.62-3.6-3.6s1.62-3.6 3.6-3.6 3.6 1.62 3.6 3.6-1.62 3.6-3.6 3.6z"/>
</vector>""",

    "ic_undo.xml": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
  <path
      android:fillColor="#FFFFFF"
      android:pathData="M12.5 8c-2.65 0-5.05.99-6.9 2.6L2 7v9h9l-3.62-3.62c1.39-1.16 3.16-1.88 5.12-1.88 3.54 0 6.55 2.31 7.6 5.5l2.37-.78C21.08 11.03 17.15 8 12.5 8z"/>
</vector>""",

    "ic_hint.xml": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
  <path
      android:fillColor="#FFFFFF"
      android:pathData="M9 21c0 .55.45 1 1 1h4c.55 0 1-.45 1-1v-1H9v1zm3-19C8.14 2 5 5.14 5 9c0 2.38 1.19 4.47 3 5.74V17c0 .55.45 1 1 1h6c.55 0 1-.45 1-1v-2.26c1.81-1.27 3-3.36 3-5.74 0-3.86-3.14-7-7-7zm2.85 11.1l-.85.6V16h-4v-2.3l-.85-.6C7.8 12.16 7 10.63 7 9c0-2.76 2.24-5 5-5s5 2.24 5 5c0 1.63-.8 3.16-2.15 4.1z"/>
</vector>""",

    "ic_shuffle.xml": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
  <path
      android:fillColor="#FFFFFF"
      android:pathData="M10.59 9.17L5.41 4 4 5.41l5.17 5.17 1.42-1.41zM14.5 4l2.04 2.04L4 18.59 5.41 20 17.96 7.46 20 9.5V4h-5.5zm.33 9.41l-1.41 1.41 3.13 3.13L14.5 20H20v-5.5l-2.04 2.04-3.13-3.13z"/>
</vector>"""
}

# Write drawables
for name, content in drawables.items():
    filepath = os.path.join(DRAWABLE_DIR, name)
    with open(filepath, "w", encoding="utf-8") as f:
        f.write(content)
    print(f"Wrote drawable {name}")

layouts = {
    "dialog_settings.xml": """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:background="@drawable/bg_dialog"
    android:padding="24dp"
    android:layout_margin="16dp">

    <TextView
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="SETTINGS"
        android:textColor="@color/white"
        android:textSize="22sp"
        android:textStyle="bold"
        android:gravity="center"
        android:layout_marginBottom="24dp"/>

    <!-- Sound Effects Row -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="center_vertical"
        android:layout_marginBottom="16dp">
        <TextView
            android:layout_width="0dp"
            android:layout_weight="1"
            android:layout_height="wrap_content"
            android:text="Sound Effects"
            android:textColor="@color/white"
            android:textSize="16sp"/>
        <Switch
            android:id="@+id/switchSound"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"/>
    </LinearLayout>

    <!-- Music Row -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="center_vertical"
        android:layout_marginBottom="16dp">
        <TextView
            android:layout_width="0dp"
            android:layout_weight="1"
            android:layout_height="wrap_content"
            android:text="Music"
            android:textColor="@color/white"
            android:textSize="16sp"/>
        <Switch
            android:id="@+id/switchMusic"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"/>
    </LinearLayout>

    <!-- Haptic Feedback Row -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="center_vertical"
        android:layout_marginBottom="24dp">
        <TextView
            android:layout_width="0dp"
            android:layout_weight="1"
            android:layout_height="wrap_content"
            android:text="Haptic Feedback"
            android:textColor="@color/white"
            android:textSize="16sp"/>
        <Switch
            android:id="@+id/switchHaptics"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"/>
    </LinearLayout>

    <View
        android:layout_width="match_parent"
        android:layout_height="1dp"
        android:background="#1AFFFFFF"
        android:layout_marginBottom="24dp"/>

    <!-- Free Coins -->
    <Button
        android:id="@+id/btnFreeCoins"
        android:layout_width="match_parent"
        android:layout_height="52dp"
        android:text="FREE COINS (+500 🪙)"
        android:textColor="@color/slate_950"
        android:textSize="16sp"
        android:textStyle="bold"
        android:background="@drawable/bg_button_amber"
        android:layout_marginBottom="12dp"
        style="?android:attr/borderlessButtonStyle"/>

    <!-- Close Button -->
    <Button
        android:id="@+id/btnClose"
        android:layout_width="match_parent"
        android:layout_height="52dp"
        android:text="CLOSE"
        android:textColor="@color/slate_950"
        android:textSize="16sp"
        android:textStyle="bold"
        android:background="@drawable/bg_button_primary"
        style="?android:attr/borderlessButtonStyle"/>
</LinearLayout>""",

    "dialog_revive.xml": """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:background="@drawable/bg_dialog"
    android:padding="24dp"
    android:gravity="center_horizontal"
    android:layout_margin="16dp">

    <FrameLayout
        android:layout_width="72dp"
        android:layout_height="72dp"
        android:background="@drawable/bg_circle_button"
        android:backgroundTint="@color/amber_500_opacity_20"
        android:layout_marginBottom="16dp">
        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="🔥"
            android:textSize="40sp"
            android:layout_gravity="center"/>
    </FrameLayout>

    <TextView
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="COLLECTOR FULL!"
        android:textColor="@color/white"
        android:textSize="24sp"
        android:textStyle="bold|italic"
        android:layout_marginBottom="8dp"/>

    <TextView
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Revive now to clear 3 matching tiles from your collector and keep playing!"
        android:textColor="#94a3b8"
        android:textSize="14sp"
        android:gravity="center"
        android:layout_marginBottom="24dp"/>

    <!-- Free Revive (AD) -->
    <Button
        android:id="@+id/btnFreeRevive"
        android:layout_width="match_parent"
        android:layout_height="56dp"
        android:text="FREE REVIVE (WATCH AD)"
        android:textColor="@color/white"
        android:textSize="16sp"
        android:textStyle="bold"
        android:background="@drawable/bg_button_blue"
        android:layout_marginBottom="12dp"
        style="?android:attr/borderlessButtonStyle"/>

    <TextView
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="OR USE COINS"
        android:textColor="#64748b"
        android:textSize="11sp"
        android:textStyle="bold"
        android:layout_marginBottom="12dp"/>

    <!-- Pay 150 Coins -->
    <Button
        android:id="@+id/btnPayRevive"
        android:layout_width="match_parent"
        android:layout_height="56dp"
        android:text="PAY 150 🪙"
        android:textColor="@color/slate_950"
        android:textSize="16sp"
        android:textStyle="bold"
        android:background="@drawable/bg_button_amber"
        android:layout_marginBottom="16dp"
        style="?android:attr/borderlessButtonStyle"/>

    <!-- End Game -->
    <Button
        android:id="@+id/btnEndGame"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="NO THANKS, END GAME"
        android:textColor="#64748b"
        android:textSize="14sp"
        android:background="@android:color/transparent"
        style="?android:attr/borderlessButtonStyle"/>
</LinearLayout>""",

    "dialog_help.xml": """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:background="@drawable/bg_dialog"
    android:padding="24dp"
    android:layout_margin="16dp">

    <TextView
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="HOW TO PLAY"
        android:textColor="@color/white"
        android:textSize="22sp"
        android:textStyle="bold"
        android:gravity="center"
        android:layout_marginBottom="24dp"/>

    <!-- Step 1 -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="center_vertical"
        android:layout_marginBottom="16dp">
        <TextView
            android:layout_width="32dp"
            android:layout_height="32dp"
            android:text="1"
            android:textColor="@color/white"
            android:textSize="16sp"
            android:textStyle="bold"
            android:gravity="center"
            android:background="@drawable/bg_circle_button"
            android:backgroundTint="@color/blue_500_opacity_20"
            android:layout_marginEnd="12dp"/>
        <TextView
            android:layout_width="0dp"
            android:layout_weight="1"
            android:layout_height="wrap_content"
            android:text="Tap tiles to move them into your collector bar at the top."
            android:textColor="#e2e8f0"
            android:textSize="14sp"/>
    </LinearLayout>

    <!-- Step 2 -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="center_vertical"
        android:layout_marginBottom="16dp">
        <TextView
            android:layout_width="32dp"
            android:layout_height="32dp"
            android:text="2"
            android:textColor="@color/white"
            android:textSize="16sp"
            android:textStyle="bold"
            android:gravity="center"
            android:background="@drawable/bg_circle_button"
            android:backgroundTint="#3322c55e"
            android:layout_marginEnd="12dp"/>
        <TextView
            android:layout_width="0dp"
            android:layout_weight="1"
            android:layout_height="wrap_content"
            android:text="Match 3 identical tiles to clear them and earn coins."
            android:textColor="#e2e8f0"
            android:textSize="14sp"/>
    </LinearLayout>

    <!-- Step 3 -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="center_vertical"
        android:layout_marginBottom="16dp">
        <TextView
            android:layout_width="32dp"
            android:layout_height="32dp"
            android:text="3"
            android:textColor="@color/white"
            android:textSize="16sp"
            android:textStyle="bold"
            android:gravity="center"
            android:background="@drawable/bg_circle_button"
            android:backgroundTint="@color/amber_500_opacity_20"
            android:layout_marginEnd="12dp"/>
        <TextView
            android:layout_width="0dp"
            android:layout_weight="1"
            android:layout_height="wrap_content"
            android:text="Don't let the bar fill up! You only have 7 slots."
            android:textColor="#e2e8f0"
            android:textSize="14sp"/>
    </LinearLayout>

    <!-- Step 4 -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="center_vertical"
        android:layout_marginBottom="24dp">
        <TextView
            android:layout_width="32dp"
            android:layout_height="32dp"
            android:text="4"
            android:textColor="@color/white"
            android:textSize="16sp"
            android:textStyle="bold"
            android:gravity="center"
            android:background="@drawable/bg_circle_button"
            android:backgroundTint="@color/red_500_opacity_20"
            android:layout_marginEnd="12dp"/>
        <TextView
            android:layout_width="0dp"
            android:layout_weight="1"
            android:layout_height="wrap_content"
            android:text="Use power-ups like Hint, Undo, or Shuffle if you get stuck!"
            android:textColor="#e2e8f0"
            android:textSize="14sp"/>
    </LinearLayout>

    <!-- Got it Button -->
    <Button
        android:id="@+id/btnGotIt"
        android:layout_width="match_parent"
        android:layout_height="52dp"
        android:text="GOT IT!"
        android:textColor="@color/slate_950"
        android:textSize="16sp"
        android:textStyle="bold"
        android:background="@drawable/bg_button_primary"
        style="?android:attr/borderlessButtonStyle"/>
</LinearLayout>""",

    "dialog_stats.xml": """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:background="@drawable/bg_dialog"
    android:padding="24dp"
    android:layout_margin="16dp">

    <TextView
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="STATISTICS"
        android:textColor="@color/white"
        android:textSize="22sp"
        android:textStyle="bold|italic"
        android:gravity="center"
        android:layout_marginBottom="24dp"/>

    <!-- Grid of Stats -->
    <GridLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:columnCount="2"
        android:rowCount="2"
        android:alignmentMode="alignBounds"
        android:columnOrderPreserved="false"
        android:layout_marginBottom="20dp">

        <!-- Stat 1 -->
        <LinearLayout
            android:layout_width="0dp"
            android:layout_columnWeight="1"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:gravity="center"
            android:background="@drawable/bg_pill_dark"
            android:padding="12dp"
            android:layout_margin="4dp">
            <TextView
                android:id="@+id/statCompleted"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="0"
                android:textColor="@color/white"
                android:textSize="20sp"
                android:textStyle="bold"/>
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="COMPLETED"
                android:textColor="#94a3b8"
                android:textSize="9sp"
                android:layout_marginTop="2dp"/>
        </LinearLayout>

        <!-- Stat 2 -->
        <LinearLayout
            android:layout_width="0dp"
            android:layout_columnWeight="1"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:gravity="center"
            android:background="@drawable/bg_pill_dark"
            android:padding="12dp"
            android:layout_margin="4dp">
            <TextView
                android:id="@+id/statWinRate"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="0%"
                android:textColor="@color/white"
                android:textSize="20sp"
                android:textStyle="bold"/>
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="WIN RATE"
                android:textColor="#94a3b8"
                android:textSize="9sp"
                android:layout_marginTop="2dp"/>
        </LinearLayout>

        <!-- Stat 3 -->
        <LinearLayout
            android:layout_width="0dp"
            android:layout_columnWeight="1"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:gravity="center"
            android:background="@drawable/bg_pill_dark"
            android:padding="12dp"
            android:layout_margin="4dp">
            <TextView
                android:id="@+id/statHighestLevel"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="1"
                android:textColor="@color/white"
                android:textSize="20sp"
                android:textStyle="bold"/>
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="HIGHEST LVL"
                android:textColor="#94a3b8"
                android:textSize="9sp"
                android:layout_marginTop="2dp"/>
        </LinearLayout>

        <!-- Stat 4 -->
        <LinearLayout
            android:layout_width="0dp"
            android:layout_columnWeight="1"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:gravity="center"
            android:background="@drawable/bg_pill_dark"
            android:padding="12dp"
            android:layout_margin="4dp">
            <TextView
                android:id="@+id/statTotalCoins"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="0"
                android:textColor="@color/white"
                android:textSize="20sp"
                android:textStyle="bold"/>
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="TOTAL COINS"
                android:textColor="#94a3b8"
                android:textSize="9sp"
                android:layout_marginTop="2dp"/>
        </LinearLayout>

    </GridLayout>

    <TextView
        android:id="@+id/statWinsLosses"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Wins: 0 | Losses: 0"
        android:textColor="#64748b"
        android:textSize="12sp"
        android:gravity="center"
        android:layout_marginBottom="24dp"/>

    <!-- Close Button -->
    <Button
        android:id="@+id/btnStatsClose"
        android:layout_width="match_parent"
        android:layout_height="52dp"
        android:text="CLOSE"
        android:textColor="@color/white"
        android:textSize="16sp"
        android:textStyle="bold"
        android:background="@drawable/bg_button_blue"
        style="?android:attr/borderlessButtonStyle"/>
</LinearLayout>""",

    "dialog_win.xml": """<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@drawable/bg_win_overlay">

    <LinearLayout
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:gravity="center"
        android:layout_gravity="center"
        android:padding="32dp">

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="🏆"
            android:textSize="80sp"
            android:layout_marginBottom="16dp"/>

        <TextView
            android:id="@+id/winTitle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="WINNER!"
            android:textColor="@color/yellow_400"
            android:textSize="42sp"
            android:textStyle="bold"
            android:gravity="center"
            android:layout_marginBottom="8dp"/>

        <TextView
            android:id="@+id/winReward"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="+200 🪙"
            android:textColor="@color/yellow_400"
            android:textSize="24sp"
            android:textStyle="bold"
            android:gravity="center"
            android:layout_marginBottom="40dp"/>

        <Button
            android:id="@+id/btnNextLevel"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="NEXT LEVEL"
            android:textColor="@color/slate_950"
            android:textSize="18sp"
            android:textStyle="bold"
            android:background="@drawable/bg_button_amber"
            android:paddingHorizontal="48dp"
            android:paddingVertical="16dp"
            style="?android:attr/borderlessButtonStyle"/>
    </LinearLayout>
</FrameLayout>""",

    "dialog_lose.xml": """<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@drawable/bg_lose_overlay">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:gravity="center"
        android:layout_gravity="center"
        android:padding="32dp"
        android:maxWidth="320dp">

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="⌛"
            android:textSize="80sp"
            android:layout_marginBottom="16dp"/>

        <TextView
            android:id="@+id/loseTitle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="OUT OF SLOTS"
            android:textColor="@color/red_500"
            android:textSize="36sp"
            android:textStyle="bold"
            android:gravity="center"
            android:layout_marginBottom="40dp"/>

        <Button
            android:id="@+id/btnTryAgain"
            android:layout_width="match_parent"
            android:layout_height="56dp"
            android:text="TRY AGAIN"
            android:textColor="@color/slate_950"
            android:textSize="18sp"
            android:textStyle="bold"
            android:background="@drawable/bg_button_primary"
            android:layout_marginBottom="16dp"
            style="?android:attr/borderlessButtonStyle"/>

        <Button
            android:id="@+id/btnQuitToMap"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="QUIT TO MAP"
            android:textColor="#99FFFFFF"
            android:textSize="14sp"
            android:background="@android:color/transparent"
            style="?android:attr/borderlessButtonStyle"/>
    </LinearLayout>
</FrameLayout>""",

    "layout_saga_map.xml": """<?xml version="1.0" encoding="utf-8"?>
<RelativeLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/slate_900">

    <!-- Top floating header -->
    <RelativeLayout
        android:id="@+id/mapHeader"
        android:layout_width="match_parent"
        android:layout_height="64dp"
        android:paddingHorizontal="16dp"
        android:background="#990f172a"
        android:elevation="4dp">

        <ImageButton
            android:id="@+id/btnMapBack"
            android:layout_width="44dp"
            android:layout_height="44dp"
            android:layout_alignParentStart="true"
            android:layout_centerVertical="true"
            android:background="@drawable/bg_circle_button"
            android:src="@drawable/ic_undo"
            android:scaleType="centerInside"
            android:padding="10dp"/>

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="JOURNEY"
            android:textColor="@color/white"
            android:textSize="22sp"
            android:textStyle="bold"
            android:layout_centerInParent="true"/>
    </RelativeLayout>

    <!-- Difficulty selector pill row below header -->
    <LinearLayout
        android:id="@+id/difficultyRow"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_below="@id/mapHeader"
        android:layout_centerHorizontal="true"
        android:layout_marginTop="12dp"
        android:orientation="horizontal"
        android:background="@drawable/bg_pill_dark"
        android:padding="4dp">

        <Button
            android:id="@+id/btnEasy"
            android:layout_width="80dp"
            android:layout_height="36dp"
            android:text="EASY"
            android:textSize="11sp"
            android:textStyle="bold"
            android:textColor="@color/white"
            android:background="@android:color/transparent"
            style="?android:attr/borderlessButtonStyle"/>

        <Button
            android:id="@+id/btnMedium"
            android:layout_width="80dp"
            android:layout_height="36dp"
            android:text="MEDIUM"
            android:textSize="11sp"
            android:textStyle="bold"
            android:textColor="@color/white"
            android:background="@android:color/transparent"
            style="?android:attr/borderlessButtonStyle"/>

        <Button
            android:id="@+id/btnHard"
            android:layout_width="80dp"
            android:layout_height="36dp"
            android:text="HARD"
            android:textSize="11sp"
            android:textStyle="bold"
            android:textColor="@color/white"
            android:background="@android:color/transparent"
            style="?android:attr/borderlessButtonStyle"/>
    </LinearLayout>

    <ScrollView
        android:id="@+id/sagaMapScroll"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:layout_below="@id/difficultyRow"
        android:layout_marginTop="8dp"
        android:fillViewport="true">

        <com.samueldev.zentile.SagaMapView
            android:id="@+id/sagaMapView"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"/>
    </ScrollView>

</RelativeLayout>"""
}

# Write layouts
for name, content in layouts.items():
    filepath = os.path.join(LAYOUT_DIR, name)
    with open(filepath, "w", encoding="utf-8") as f:
        f.write(content)
    print(f"Wrote layout {name}")

print("Successfully generated all drawable and layout resource files.")
