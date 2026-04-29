package com.nighttech.marmatconnect.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.nighttech.marmatconnect.R;
import com.nighttech.marmatconnect.databinding.FragmentProfileBinding;

/**
 * ProfileFragment — Production MVP (v4 — Architecture Aligned)
 * ─────────────────────────────────────────────────────────────────
 * ARCHITECTURE CHANGE: applyWindowInsets() now mirrors HomeFragment
 * and BookingsFragment exactly:
 *
 *   binding.appBarProfile.setPadding(0, systemBars.top, 0, 0)
 *   binding.nestedScrollProfile.setPadding(0, 0, 0, systemBars.bottom + bottomNavH)
 *
 * The fragment_profile.xml root is now a CoordinatorLayout (same as the
 * other two fragments), so:
 *   • Inset dispatch follows the same reliable path on all API levels.
 *   • The MaterialToolbar in AppBarLayout provides a consistent "Profile"
 *     header matching the chrome on Home and Bookings.
 *   • The profile hero card (avatar + name + edit button) lives in the
 *     scrollable NestedScrollView below the AppBar, not behind the status
 *     bar — no per-card inset arithmetic needed at all.
 *
 * The old binding.cardProfileHeader.setPadding() call is gone: it was
 * targeting a MaterialCardView shell, which ignores setPadding() for
 * content positioning (MaterialCardView manages its own padding for
 * card chrome: shadow, stroke, corner-radius masking).
 *
 * The old binding.layoutProfileHeaderInner approach is also gone: insets
 * no longer need to reach inside the hero card because the AppBarLayout
 * is the status-bar clearance mechanism, same as every other fragment.
 */
public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;

    // ── Lifecycle ────────────────────────────────────────────────────

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        applyWindowInsets();
        setupClickListeners();
        animateProfile();
    }

    // ════════════════════════════════════════════════════════════════
    //  Insets — identical pattern to HomeFragment & BookingsFragment
    // ════════════════════════════════════════════════════════════════

    private void applyWindowInsets() {
        // Listen on the root CoordinatorLayout. Because fragment XML root has
        // fitsSystemWindows="true", the OS delivers insets here after MainActivity
        // passes them through (MainActivity now returns windowInsets, not CONSUMED).
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, windowInsets) -> {

            if (binding == null) return windowInsets;

            Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());

            // ── AppBarLayout: status bar clearance (single source) ───
            // AppBarLayout in XML has NO fitsSystemWindows so there is zero
            // XML-side auto-padding to conflict with this programmatic pass.
            binding.appBarProfile.setPadding(
                    binding.appBarProfile.getPaddingLeft(),
                    systemBars.top,
                    binding.appBarProfile.getPaddingRight(),
                    binding.appBarProfile.getPaddingBottom()
            );

            // ── NestedScrollView: bottom nav clearance ───────────────
            // clipToPadding="false" in XML lets content render under BottomNav,
            // but scroll stops at this boundary so the Logout button is always
            // fully reachable.
            int bottomNavH = requireContext().getResources()
                    .getDimensionPixelSize(R.dimen.bottom_nav_height);

            binding.nestedScrollProfile.setPadding(
                    binding.nestedScrollProfile.getPaddingLeft(),
                    binding.nestedScrollProfile.getPaddingTop(),
                    binding.nestedScrollProfile.getPaddingRight(),
                    systemBars.bottom + bottomNavH
            );

            // CONSUMED — no child of this fragment needs independent inset handling
            return WindowInsetsCompat.CONSUMED;
        });
    }

    // ════════════════════════════════════════════════════════════════
    //  Click Listeners
    // ════════════════════════════════════════════════════════════════

    private void setupClickListeners() {
        binding.btnEditProfile.setOnClickListener(v -> toast("Edit profile — coming soon!"));
        binding.rowHistory.setOnClickListener(v    -> toast("Booking history — coming soon!"));
        binding.rowPayments.setOnClickListener(v   -> toast("Payment methods — coming soon!"));
        binding.rowAddresses.setOnClickListener(v  -> toast("Saved addresses — coming soon!"));
        binding.rowSettings.setOnClickListener(v   -> toast("Settings — coming soon!"));
        binding.rowHelp.setOnClickListener(v       -> toast("Help & Support — coming soon!"));
        binding.btnLogout.setOnClickListener(v     -> showLogoutDialog());
    }

    private void showLogoutDialog() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.profile_logout_confirm_title)
                .setMessage(R.string.profile_logout_confirm_message)
                .setPositiveButton(R.string.profile_logout, (d, w) -> toast("Signed out"))
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void toast(String msg) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
    }

    // ════════════════════════════════════════════════════════════════
    //  Animations
    // ════════════════════════════════════════════════════════════════

    private void animateProfile() {
        if (binding == null) return;

        // Hero card scales in from slightly reduced size (same as Home hero banner)
        binding.cardProfileHeader.setAlpha(0f);
        binding.cardProfileHeader.setScaleX(0.95f);
        binding.cardProfileHeader.setScaleY(0.95f);
        binding.cardProfileHeader.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(380)
                .setStartDelay(120)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        // Menu card slides up
        binding.cardMenuItems.setAlpha(0f);
        binding.cardMenuItems.setTranslationY(28f);
        binding.cardMenuItems.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(320)
                .setStartDelay(240)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        // Logout button fades in last
        binding.btnLogout.setAlpha(0f);
        binding.btnLogout.setTranslationY(16f);
        binding.btnLogout.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(260)
                .setStartDelay(360)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    // ════════════════════════════════════════════════════════════════
    //  Cleanup
    // ════════════════════════════════════════════════════════════════

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}