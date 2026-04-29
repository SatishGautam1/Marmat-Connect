package com.nighttech.marmatconnect.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.splashscreen.SplashScreen;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.nighttech.marmatconnect.R;
import com.nighttech.marmatconnect.databinding.ActivityMainBinding;

/**
 * MainActivity — Production MVP (Light-only + Inset Fix)
 * ─────────────────────────────────────────────────────────────────
 * Changes from previous version:
 *
 *   1. AppCompatDelegate.MODE_NIGHT_NO called BEFORE super.onCreate().
 *      This is the only reliable place to set it — after super the
 *      theme is already resolved and the change has no effect. With
 *      this in place the app is permanently light regardless of the
 *      device OS dark-mode setting.
 *
 *   2. applyWindowInsets() now returns `windowInsets` instead of
 *      `WindowInsetsCompat.CONSUMED`.
 *
 *      Root cause of the status-bar overlap:
 *        The CoordinatorLayout listener was returning CONSUMED, which
 *        told the framework "insets have been fully handled — stop
 *        dispatching". Fragment root views (inside fragment_container,
 *        a child of the CoordinatorLayout) therefore never received
 *        insets. Their own ViewCompat.setOnApplyWindowInsetsListener
 *        callbacks fired with systemBars.top = 0, so no top padding
 *        was ever added to the AppBarLayout — the toolbar sat directly
 *        behind the status bar clock/battery icons.
 *
 *      Fix:
 *        Return `windowInsets` (the original, unconsumed insets) from
 *        the MainActivity listener. The framework then walks the view
 *        tree and dispatches insets to each fragment's root view.
 *        Each fragment's own listener fires with the real
 *        systemBars.top value and correctly pads its AppBarLayout.
 *
 *        MainActivity only applies insets to BottomNav (bottom padding)
 *        and the SOS FAB (bottom margin) — it does NOT touch top insets,
 *        leaving those entirely to each fragment.
 *
 *   3. setLightStatusBarIcons(true) is hardcoded — no toggle needed
 *      since we are always on a light background.
 */
public class MainActivity extends AppCompatActivity {

    // ViewBinding — package-private so BookingsFragment can drive nav selection
    ActivityMainBinding binding;

    // Back-stack tags — one per tab
    private static final String TAG_HOME     = "tag_home";
    private static final String TAG_BOOKINGS = "tag_bookings";
    private static final String TAG_PROFILE  = "tag_profile";

    // Track current tab to avoid redundant transactions
    private int currentNavItemId = -1;

    // Cached inset controller — reused for light/dark switching
    private WindowInsetsControllerCompat insetsController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // ── 1. Force light mode — must come before super.onCreate ────
        //    This is the only reliable call site. After super() the
        //    theme is resolved and MODE_NIGHT_NO has no effect.
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);

        // ── 2. Splash Screen (must be before super.onCreate) ─────────
        SplashScreen.installSplashScreen(this);

        super.onCreate(savedInstanceState);

        // ── 3. Edge-to-Edge master switch ────────────────────────────
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);

        // ── 4. View Binding ──────────────────────────────────────────
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // ── 5. Insets controller ─────────────────────────────────────
        insetsController = WindowCompat.getInsetsController(window, binding.getRoot());

        // ── 6. Always dark icons — light #F8FAFC background ──────────
        setLightStatusBarIcons(true);

        // ── 7. Window Insets → BottomNav + FAB only ──────────────────
        applyWindowInsets();

        // ── 8. Bottom Navigation ─────────────────────────────────────
        setupBottomNavigation();

        // ── 9. SOS FAB ───────────────────────────────────────────────
        setupSosFab();

        // ── 10. Default tab (only on first creation) ─────────────────
        if (savedInstanceState == null) {
            navigateTo(R.id.nav_services);
        }
    }

    // ═════════════════════════════════════════════════════════════════
    //  Insets
    //  ── What MainActivity handles ──
    //    • BottomNavigationView: bottom padding = nav bar height
    //    • SOS FAB: bottom margin = nav bar + bottom_nav_height + space
    //
    //  ── What MainActivity does NOT touch ──
    //    • Top / status bar insets — each Fragment's applyWindowInsets()
    //      is responsible for padding its own AppBarLayout.
    //
    //  KEY FIX: return `windowInsets`, not WindowInsetsCompat.CONSUMED.
    //  Returning CONSUMED stops the framework from dispatching insets
    //  to child views. Fragment roots would then see systemBars.top = 0
    //  and never pad their AppBarLayouts, causing the toolbar to render
    //  behind the clock/battery/signal icons in the status bar.
    //  By returning the original windowInsets we let the framework
    //  continue walking the tree and deliver insets to each fragment.
    // ═════════════════════════════════════════════════════════════════

    private void applyWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, windowInsets) -> {

            Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());

            // ── BottomNavigationView: clear the gesture handle / nav bar ─
            binding.bottomNavigation.setPadding(
                    0,
                    0,
                    0,
                    systemBars.bottom
            );

            // ── SOS FAB: sit above nav bar + BottomNav + breathing room ──
            int bottomNavHeightPx = getResources()
                    .getDimensionPixelSize(R.dimen.bottom_nav_height);
            int spacePx = getResources()
                    .getDimensionPixelSize(R.dimen.space_4);

            androidx.coordinatorlayout.widget.CoordinatorLayout.LayoutParams fabLp =
                    (androidx.coordinatorlayout.widget.CoordinatorLayout.LayoutParams)
                            binding.fabSos.getLayoutParams();
            fabLp.bottomMargin = systemBars.bottom + bottomNavHeightPx + spacePx;
            binding.fabSos.setLayoutParams(fabLp);

            // ── DO NOT consume — fragments need the top inset ────────
            // Returning windowInsets (not CONSUMED) allows the framework
            // to dispatch insets down to fragment_container's children,
            // where each fragment's listener will read systemBars.top
            // and pad its AppBarLayout accordingly.
            return windowInsets;
        });
    }

    // ═════════════════════════════════════════════════════════════════
    //  Bottom Navigation
    // ═════════════════════════════════════════════════════════════════

    private void setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == currentNavItemId) return false;
            navigateTo(id);
            return true;
        });

        binding.bottomNavigation.setOnItemReselectedListener(item -> { /* no-op */ });
    }

    /**
     * Central navigation using show/hide so fragment state (scroll position,
     * ViewModel) is preserved across tab switches.
     */
    void navigateTo(int navItemId) {
        Fragment target;
        String   tag;

        if      (navItemId == R.id.nav_services) { target = new HomeFragment();     tag = TAG_HOME;     }
        else if (navItemId == R.id.nav_bookings) { target = new BookingsFragment(); tag = TAG_BOOKINGS; }
        else if (navItemId == R.id.nav_profile)  { target = new ProfileFragment();  tag = TAG_PROFILE;  }
        else return;

        FragmentManager fm       = getSupportFragmentManager();
        Fragment        existing = fm.findFragmentByTag(tag);

        var transaction = fm.beginTransaction()
                .setCustomAnimations(
                        R.anim.nav_enter,
                        R.anim.nav_exit,
                        R.anim.nav_pop_enter,
                        R.anim.nav_pop_exit
                );

        for (Fragment f : fm.getFragments()) {
            if (f.isVisible()) transaction.hide(f);
        }

        if (existing != null) {
            transaction.show(existing);
        } else {
            transaction.add(R.id.fragment_container, target, tag);
        }

        transaction.commit();
        currentNavItemId = navItemId;

        if (binding.bottomNavigation.getSelectedItemId() != navItemId) {
            binding.bottomNavigation.setSelectedItemId(navItemId);
        }
    }

    // ═════════════════════════════════════════════════════════════════
    //  SOS FAB
    // ═════════════════════════════════════════════════════════════════

    private void setupSosFab() {
        binding.fabSos.setScaleX(0f);
        binding.fabSos.setScaleY(0f);
        binding.fabSos.postDelayed(() -> {
            if (binding == null) return;
            binding.fabSos.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(300)
                    .setInterpolator(new android.view.animation.OvershootInterpolator(1.5f))
                    .start();
        }, 600);

        binding.fabSos.setOnClickListener(v -> showSosDialog());
    }

    private void showSosDialog() {
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.sos_title))
                .setMessage(getString(R.string.sos_message))
                .setPositiveButton(R.string.sos_call_now, (d, w) ->
                        Toast.makeText(this, "Connecting to emergency line…", Toast.LENGTH_SHORT).show()
                )
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    // ═════════════════════════════════════════════════════════════════
    //  Status & Nav Bar Icon Tinting
    // ═════════════════════════════════════════════════════════════════

    /**
     * Light-only app always calls this with true.
     * Kept as a method (rather than inlining) so subclasses or future
     * screens that temporarily overlay a dark surface (e.g. a full-screen
     * image viewer) can call setLightStatusBarIcons(false) easily.
     */
    public void setLightStatusBarIcons(boolean lightIcons) {
        if (insetsController != null) {
            insetsController.setAppearanceLightStatusBars(lightIcons);
            insetsController.setAppearanceLightNavigationBars(lightIcons);
        }
    }

    // ═════════════════════════════════════════════════════════════════
    //  Lifecycle
    // ═════════════════════════════════════════════════════════════════

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}