package com.nighttech.marmatconnect.ui.adapter;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.nighttech.marmatconnect.data.model.Service;
import com.nighttech.marmatconnect.databinding.ItemServiceCardBinding;

/**
 * ServiceAdapter — Production MVP
 * ─────────────────────────────────────────────────────────────────
 * Built on ListAdapter<Service> for automatic DiffUtil animations.
 *
 * Features:
 *   • DiffUtil.ItemCallback for efficient partial updates
 *   • ViewBinding in ViewHolder (no findViewById)
 *   • OnServiceClickListener interface (card + Book chip)
 *   • Category colour tinting on icon background
 *   • Handles null listener safely
 */
public class ServiceAdapter extends ListAdapter<Service, ServiceAdapter.ServiceViewHolder> {

    // ── Listener interface ───────────────────────────────────────────

    public interface OnServiceClickListener {
        void onServiceClick(@NonNull Service service);
    }

    private OnServiceClickListener clickListener;

    public void setOnServiceClickListener(@NonNull OnServiceClickListener l) {
        this.clickListener = l;
    }

    // ── DiffUtil ─────────────────────────────────────────────────────

    private static final DiffUtil.ItemCallback<Service> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Service>() {

                @Override
                public boolean areItemsTheSame(@NonNull Service oldItem,
                                               @NonNull Service newItem) {
                    // Use a stable ID field — categoryTag is unique per service type
                    return oldItem.getCategoryTag().equals(newItem.getCategoryTag());
                }

                @Override
                public boolean areContentsTheSame(@NonNull Service oldItem,
                                                  @NonNull Service newItem) {
                    return oldItem.getName().equals(newItem.getName())
                            && oldItem.getBasePrice().equals(newItem.getBasePrice())
                            && oldItem.getRating() == newItem.getRating()
                            && oldItem.getReviewCount() == newItem.getReviewCount()
                            && oldItem.getIconResId() == newItem.getIconResId();
                }
            };

    // ── Constructor ──────────────────────────────────────────────────

    public ServiceAdapter() {
        super(DIFF_CALLBACK);
    }

    // ── Factory ──────────────────────────────────────────────────────

    @NonNull
    @Override
    public ServiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemServiceCardBinding binding = ItemServiceCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new ServiceViewHolder(binding);
    }

    // ── Bind ─────────────────────────────────────────────────────────

    @Override
    public void onBindViewHolder(@NonNull ServiceViewHolder holder, int position) {
        holder.bind(getItem(position), clickListener);
    }

    // ── ViewHolder ───────────────────────────────────────────────────

    public static class ServiceViewHolder extends RecyclerView.ViewHolder {

        private final ItemServiceCardBinding b;

        ServiceViewHolder(@NonNull ItemServiceCardBinding binding) {
            super(binding.getRoot());
            this.b = binding;
        }

        void bind(@NonNull Service s, @NonNull OnServiceClickListener listener) {

            // Text fields
            b.textServiceName.setText(s.getName());
            b.textServiceDescription.setText(s.getDescription());
            b.textServicePrice.setText(s.getBasePrice());
            b.textServiceRating.setText(s.getFormattedRating());

            // Icon
            b.imageServiceIcon.setImageResource(s.getIconResId());

            // Category-based tint on icon background (optional personalisation)
            applyIconTint(s.getCategoryTag());

            // Accessibility
            b.imageServiceIcon.setContentDescription(
                    b.getRoot().getContext().getString(
                            com.nighttech.marmatconnect.R.string.cd_service_icon, s.getName())
            );

            // Clicks — both card and "Book" chip trigger the same action
            b.getRoot().setOnClickListener(v -> {
                if (listener != null) listener.onServiceClick(s);
            });

            b.chipBook.setOnClickListener(v -> {
                if (listener != null) listener.onServiceClick(s);
            });
        }

        /**
         * Tints the icon container based on service category.
         * Falls back to colorPrimaryContainer from theme if tag is unknown.
         */
        private void applyIconTint(@NonNull String categoryTag) {
            // In production, resolve from a CategoryColorResolver utility.
            // For now, use a simple switch so each category has a distinct hue.
            int colorRes;
            switch (categoryTag) {
                case "plumbing":
                    colorRes = com.nighttech.marmatconnect.R.color.cat_plumbing_container;
                    break;
                case "electrical":
                    colorRes = com.nighttech.marmatconnect.R.color.cat_electrical_container;
                    break;
                case "fiber":
                    colorRes = com.nighttech.marmatconnect.R.color.cat_fiber_container;
                    break;
                case "cleaning":
                    colorRes = com.nighttech.marmatconnect.R.color.cat_cleaning_container;
                    break;
                case "carpentry":
                    colorRes = com.nighttech.marmatconnect.R.color.cat_carpentry_container;
                    break;
                case "painting":
                    colorRes = com.nighttech.marmatconnect.R.color.cat_painting_container;
                    break;
                default:
                    // Theme default — no override needed
                    return;
            }
            b.cardIconBg.setCardBackgroundColor(
                    ColorStateList.valueOf(
                            b.getRoot().getContext().getColor(colorRes)
                    )
            );
        }
    }
}