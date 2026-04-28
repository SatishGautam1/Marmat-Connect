package com.nighttech.marmatconnect.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.nighttech.marmatconnect.data.model.Service;
import com.nighttech.marmatconnect.databinding.ItemServiceCardBinding;

public class ServiceAdapter extends ListAdapter<Service, ServiceAdapter.ServiceViewHolder> {

    public ServiceAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<Service> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Service>() {
                @Override
                public boolean areItemsTheSame(@NonNull Service oldItem, @NonNull Service newItem) {
                    return oldItem.getName().equals(newItem.getName());
                }

                @Override
                public boolean areContentsTheSame(@NonNull Service oldItem, @NonNull Service newItem) {
                    return oldItem.getName().equals(newItem.getName())
                            && oldItem.getBasePrice().equals(newItem.getBasePrice())
                            && oldItem.getRating() == newItem.getRating();
                }
            };

    @NonNull
    @Override
    public ServiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemServiceCardBinding binding = ItemServiceCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ServiceViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ServiceViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    // -------------------------------------------------------------------------
    public static class ServiceViewHolder extends RecyclerView.ViewHolder {

        private final ItemServiceCardBinding binding;

        public ServiceViewHolder(@NonNull ItemServiceCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Service service) {
            binding.textServiceName.setText(service.getName());
            binding.textServiceDescription.setText(service.getDescription());
            binding.textServicePrice.setText(service.getBasePrice());
            binding.textServiceRating.setText(String.format("★ %.1f", service.getRating()));
            binding.imageServiceIcon.setImageResource(service.getIconResId());
        }
    }
}