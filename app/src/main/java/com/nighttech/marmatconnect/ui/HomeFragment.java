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
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.nighttech.marmatconnect.R;
import com.nighttech.marmatconnect.data.model.Service;
import com.nighttech.marmatconnect.databinding.FragmentHomeBinding;
import com.nighttech.marmatconnect.ui.adapter.ServiceAdapter;
import com.nighttech.marmatconnect.viewmodel.HomeViewModel;

/**
 * HomeFragment — Production MVP (System UI Fixed v2)
 * ─────────────────────────────────────────────────────────────────
 * ROOT FIX — Single-source-of-truth inset approach:
 *
 *   The fragment_home.xml root CoordinatorLayout has fitsSystemWindows="true"
 *   so the OS dispatches insets into the view tree. The AppBarLayout does NOT
 *   have fitsSystemWindows, preventing XML auto-padding.
 *
 *   This method then does the ONLY programmatic padding pass:
 *     • appBarLayout top padding  = systemBars.top (status bar height)
 *     • nestedScroll bottom padding = systemBars.bottom + bottom_nav_height
 *
 *   Because we use ViewCompat.setOnApplyWindowInsetsListener on the ROOT
 *   and return CONSUMED, insets don't propagate further — no child view
 *   gets a second application.
 *
 * ITEM CARD FIX:
 *   RecyclerView paddingHorizontal is set in XML (page_margin). No additional
 *   horizontal insets are applied here — cards fill the column width correctly.
 */
public class HomeFragment extends Fragment {

    private static final int GRID_COLUMNS_PHONE  = 2;
    private static final int GRID_COLUMNS_TABLET = 3;

    private FragmentHomeBinding binding;
    private HomeViewModel       viewModel;
    private ServiceAdapter      adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        applyWindowInsets();
        setupRecyclerView();
        setupClickListeners();
        observeViewModel();
        animateHeroBanner();
    }

    // ══════════════════════════════════════════════════════════════════
    //  Insets — SINGLE PASS, NO DOUBLE-PADDING
    // ══════════════════════════════════════════════════════════════════

    private void applyWindowInsets() {
        // Listen on the ROOT view. Because fragment XML root has
        // fitsSystemWindows="true", the OS sends insets here first.
        // We apply them manually and return CONSUMED so no child repeats this.
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, windowInsets) -> {

            Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());

            // ── AppBarLayout: status bar clearance ───────────────────
            // This is the ONLY place we add top padding to the AppBar.
            // fragment_home.xml AppBarLayout has NO fitsSystemWindows,
            // so there is zero XML-side padding to conflict with.
            binding.appBarLayout.setPadding(
                    binding.appBarLayout.getPaddingLeft(),
                    systemBars.top,
                    binding.appBarLayout.getPaddingRight(),
                    binding.appBarLayout.getPaddingBottom()
            );

            // ── NestedScrollView: bottom nav clearance ───────────────
            // The NestedScrollView has clipToPadding="false" in XML so
            // content can visually extend under the BottomNav, but scroll
            // stops at this padding boundary — last card stays fully visible.
            int bottomNavH = requireContext().getResources()
                    .getDimensionPixelSize(R.dimen.bottom_nav_height);

            binding.nestedScroll.setPadding(
                    binding.nestedScroll.getPaddingLeft(),
                    binding.nestedScroll.getPaddingTop(),
                    binding.nestedScroll.getPaddingRight(),
                    systemBars.bottom + bottomNavH
            );

            // Consume — no child should re-apply these insets
            return WindowInsetsCompat.CONSUMED;
        });
    }

    // ══════════════════════════════════════════════════════════════════
    //  RecyclerView
    // ══════════════════════════════════════════════════════════════════

    private void setupRecyclerView() {
        adapter = new ServiceAdapter();
        adapter.setOnServiceClickListener(this::onServiceClicked);

        int columns = isTablet() ? GRID_COLUMNS_TABLET : GRID_COLUMNS_PHONE;
        GridLayoutManager layoutManager = new GridLayoutManager(requireContext(), columns);

        // Staggered entrance: each card fades + slides up with an offset delay
        DefaultItemAnimator staggeredAnimator = new DefaultItemAnimator() {
            @Override
            public boolean animateAdd(@NonNull RecyclerView.ViewHolder holder) {
                View item = holder.itemView;
                item.setAlpha(0f);
                item.setTranslationY(48f);
                item.animate()
                        .alpha(1f)
                        .translationY(0f)
                        .setDuration(280)
                        .setStartDelay(holder.getAdapterPosition() * 60L)
                        .setInterpolator(new DecelerateInterpolator(1.5f))
                        .withEndAction(() -> dispatchAddFinished(holder))
                        .start();
                return true;
            }
        };

        binding.recyclerViewServices.setLayoutManager(layoutManager);
        binding.recyclerViewServices.setAdapter(adapter);
        binding.recyclerViewServices.setItemAnimator(staggeredAnimator);
        binding.recyclerViewServices.setHasFixedSize(false);
        binding.recyclerViewServices.setClipToPadding(false);
        binding.recyclerViewServices.setNestedScrollingEnabled(false);
    }

    // ══════════════════════════════════════════════════════════════════
    //  Click Handlers
    // ══════════════════════════════════════════════════════════════════

    private void setupClickListeners() {
        binding.btnSeeAll.setOnClickListener(v ->
                Toast.makeText(requireContext(), "All services coming soon!", Toast.LENGTH_SHORT).show()
        );
        binding.btnNotifications.setOnClickListener(v ->
                Toast.makeText(requireContext(), "No new notifications", Toast.LENGTH_SHORT).show()
        );
        binding.cardHero.setOnClickListener(v ->
                Toast.makeText(requireContext(), "10% OFF applied!", Toast.LENGTH_SHORT).show()
        );
    }

    private void onServiceClicked(@NonNull Service service) {
        Toast.makeText(requireContext(),
                "Booking " + service.getName() + "…",
                Toast.LENGTH_SHORT).show();
    }

    // ══════════════════════════════════════════════════════════════════
    //  ViewModel
    // ══════════════════════════════════════════════════════════════════

    private void observeViewModel() {
        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);
        viewModel.getServices().observe(getViewLifecycleOwner(), services -> {
            if (binding == null || services == null || services.isEmpty()) return;
            adapter.submitList(services);
        });
    }

    // ══════════════════════════════════════════════════════════════════
    //  Animations
    // ══════════════════════════════════════════════════════════════════

    private void animateHeroBanner() {
        binding.cardHero.setAlpha(0f);
        binding.cardHero.setScaleX(0.95f);
        binding.cardHero.setScaleY(0.95f);
        binding.cardHero.animate()
                .alpha(1f).scaleX(1f).scaleY(1f)
                .setDuration(400)
                .setStartDelay(150)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private boolean isTablet() {
        return requireContext().getResources().getConfiguration().screenWidthDp >= 600;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (binding != null) binding.recyclerViewServices.setAdapter(null);
        binding = null;
    }
}