package com.nighttech.marmatconnect.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.nighttech.marmatconnect.R;
import com.nighttech.marmatconnect.databinding.FragmentBookingsBinding;

/**
 * BookingsFragment — Production MVP
 * ─────────────────────────────────────────────────────────────────
 * System UI fixes:
 *   • AppBarLayout top padding set to status bar height so the
 *     "My Bookings" title never overlaps with the clock/battery.
 *   • CoordinatorLayout root bottom padding set to (nav bar +
 *     BottomNav height) so the "Book a Service" CTA button is
 *     always reachable, even on gesture-nav devices.
 *   • AppBarLayout has fitsSystemWindows="true" in XML as a
 *     fallback for devices that dispatch insets before the listener
 *     fires — both mechanisms work together, not against each other.
 */
public class BookingsFragment extends Fragment {

    private FragmentBookingsBinding binding;

    // ── Lifecycle ────────────────────────────────────────────────────

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentBookingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        applyWindowInsets();
        setupClickListeners();
        animateEmptyState();
    }

    // ── Insets ───────────────────────────────────────────────────────

    private void applyWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, windowInsets) -> {

            Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());

            // ── Status bar: push AppBar (and Toolbar title) below status bar ─
            binding.appBarBookings.setPadding(
                    0,
                    systemBars.top,  // status bar height in px
                    0,
                    0
            );

            // ── Nav bar: pad root so CTA button clears BottomNav ────────────
            int bottomNavHeightPx = requireContext().getResources()
                    .getDimensionPixelSize(R.dimen.bottom_nav_height);

            binding.getRoot().setPadding(
                    0,
                    0,
                    0,
                    systemBars.bottom + bottomNavHeightPx
            );

            return WindowInsetsCompat.CONSUMED;
        });
    }

    // ── Click Listeners ──────────────────────────────────────────────

    private void setupClickListeners() {
        // "Book a Service" CTA → switch to Home tab
        binding.btnBookService.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                MainActivity activity = (MainActivity) getActivity();
                if (activity.binding != null) {
                    // Drives the BottomNav selection which calls navigateTo() internally
                    activity.navigateTo(R.id.nav_services);
                }
            }
        });
    }

    // ── Animations ───────────────────────────────────────────────────

    private void animateEmptyState() {
        if (binding == null) return;

        // Illustration: scale + fade in
        binding.cardIllustration.setScaleX(0.7f);
        binding.cardIllustration.setScaleY(0.7f);
        binding.cardIllustration.setAlpha(0f);
        binding.cardIllustration.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(400)
                .setStartDelay(100)
                .setInterpolator(new DecelerateInterpolator(1.5f))
                .start();

        // Title
        binding.tvEmptyTitle.setAlpha(0f);
        binding.tvEmptyTitle.setTranslationY(24f);
        binding.tvEmptyTitle.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(320)
                .setStartDelay(280)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        // Subtitle
        binding.tvEmptySubtitle.setAlpha(0f);
        binding.tvEmptySubtitle.setTranslationY(24f);
        binding.tvEmptySubtitle.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(320)
                .setStartDelay(340)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        // CTA button
        binding.btnBookService.setAlpha(0f);
        binding.btnBookService.setTranslationY(24f);
        binding.btnBookService.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(320)
                .setStartDelay(420)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    // ── Cleanup ──────────────────────────────────────────────────────

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}