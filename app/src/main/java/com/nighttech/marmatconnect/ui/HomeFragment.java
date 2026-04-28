package com.nighttech.marmatconnect.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.nighttech.marmatconnect.databinding.FragmentHomeBinding;
import com.nighttech.marmatconnect.ui.adapter.ServiceAdapter;
import com.nighttech.marmatconnect.viewmodel.HomeViewModel;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private HomeViewModel viewModel;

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

        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);

        // 2-column grid
        binding.recyclerViewServices.setLayoutManager(new GridLayoutManager(requireContext(), 2));

        ServiceAdapter adapter = new ServiceAdapter();
        binding.recyclerViewServices.setAdapter(adapter);

        viewModel.getServices().observe(getViewLifecycleOwner(), adapter::submitList);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null; // null-safe ViewBinding cleanup
    }
}