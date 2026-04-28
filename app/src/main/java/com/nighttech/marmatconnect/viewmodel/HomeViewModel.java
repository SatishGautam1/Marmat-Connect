package com.nighttech.marmatconnect.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.nighttech.marmatconnect.R;
import com.nighttech.marmatconnect.data.model.Service;

import java.util.ArrayList;
import java.util.List;

public class HomeViewModel extends ViewModel {

    private final MutableLiveData<List<Service>> services = new MutableLiveData<>();

    public HomeViewModel() {
        loadServices();
    }

    public LiveData<List<Service>> getServices() {
        return services;
    }

    private void loadServices() {
        List<Service> list = new ArrayList<>();
        list.add(new Service(
                "Plumbing",
                "Pipe repairs, leak fixes & installations",
                "Rs. 500",
                4.5f,
                R.drawable.ic_plumbing));
        list.add(new Service(
                "Electrical",
                "Wiring, fuse boxes & appliance fitting",
                "Rs. 600",
                4.7f,
                R.drawable.ic_electrical));
        list.add(new Service(
                "Fiber Tech",
                "Internet setup, router & LAN cabling",
                "Rs. 800",
                4.6f,
                R.drawable.ic_fiber));
        list.add(new Service(
                "Cleaning",
                "Deep cleaning, sofa wash & pest control",
                "Rs. 1,200",
                4.4f,
                R.drawable.ic_cleaning));
        services.setValue(list);
    }
}
