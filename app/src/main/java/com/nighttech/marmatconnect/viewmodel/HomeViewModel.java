package com.nighttech.marmatconnect.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.nighttech.marmatconnect.R;
import com.nighttech.marmatconnect.data.model.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * HomeViewModel — Production MVP
 * ─────────────────────────────────────────────────────────────────
 * Exposes three LiveData streams:
 *   • services   – List<Service> for RecyclerView
 *   • isLoading  – Boolean for shimmer/progress indicator
 *   • errorMsg   – String for error snackbar (null = no error)
 *
 * Data is currently loaded from a local stub.
 * Swap loadServices() for a Repository call when backend is ready:
 *   repository.getServices().observeForever(services::setValue);
 */
public class HomeViewModel extends ViewModel {

    private final MutableLiveData<List<Service>> services  = new MutableLiveData<>();
    private final MutableLiveData<Boolean>       loading   = new MutableLiveData<>(false);
    private final MutableLiveData<String>        errorMsg  = new MutableLiveData<>(null);

    // ── Constructor ──────────────────────────────────────────────────

    public HomeViewModel() {
        loadServices();
    }

    // ── Public API ───────────────────────────────────────────────────

    @NonNull
    public LiveData<List<Service>> getServices() { return services; }

    @NonNull
    public LiveData<Boolean> isLoading() { return loading; }

    @NonNull
    public LiveData<String> getErrorMsg() { return errorMsg; }

    /** Force-refresh (pull-to-refresh in future) */
    public void refresh() {
        loadServices();
    }

    // ── Data Loading ─────────────────────────────────────────────────

    /**
     * Loads the service catalogue.
     *
     * Currently synchronous stub — replace with:
     *   repository.fetchServices(callback) for async network data.
     */
    private void loadServices() {
        loading.setValue(true);

        List<Service> list = buildServiceList();

        // Simulate a short async delay for demonstration
        // In production: use Executor or repository async call
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
            services.setValue(list);
            loading.setValue(false);
        }, 300);
    }

    @NonNull
    private List<Service> buildServiceList() {
        List<Service> list = new ArrayList<>();

        list.add(new Service.Builder()
                .name("Plumbing")
                .description("Pipe repairs, leak fixes & drain cleaning")
                .basePrice("From Rs. 500")
                .rating(4.5f)
                .reviewCount(243)
                .iconResId(R.drawable.ic_plumbing)
                .categoryTag("plumbing")
                .build());

        list.add(new Service.Builder()
                .name("Electrical")
                .description("Wiring, circuit breakers & appliance fitting")
                .basePrice("From Rs. 600")
                .rating(4.7f)
                .reviewCount(189)
                .iconResId(R.drawable.ic_electrical)
                .categoryTag("electrical")
                .build());

        list.add(new Service.Builder()
                .name("Fiber & WiFi")
                .description("ISP setup, router config & LAN cabling")
                .basePrice("From Rs. 800")
                .rating(4.6f)
                .reviewCount(117)
                .iconResId(R.drawable.ic_fiber)
                .categoryTag("fiber")
                .build());

        list.add(new Service.Builder()
                .name("Deep Cleaning")
                .description("Full-home clean, sofa wash & pest control")
                .basePrice("From Rs. 1,200")
                .rating(4.4f)
                .reviewCount(88)
                .iconResId(R.drawable.ic_cleaning)
                .categoryTag("cleaning")
                .build());

        list.add(new Service.Builder()
                .name("Carpentry")
                .description("Custom furniture, repairs & door fitting")
                .basePrice("From Rs. 700")
                .rating(4.3f)
                .reviewCount(54)
                .iconResId(R.drawable.ic_electrical)
                .categoryTag("carpentry")
                .build());

        list.add(new Service.Builder()
                .name("Painting")
                .description("Interior & exterior painting, wall texture")
                .basePrice("From Rs. 2,500")
                .rating(4.6f)
                .reviewCount(72)
                .iconResId(R.drawable.ic_plumbing)
                .categoryTag("painting")
                .build());

        list.add(new Service.Builder()
                .name("AC Repair")
                .description("Split & window AC servicing, gas refill")
                .basePrice("From Rs. 900")
                .rating(4.5f)
                .reviewCount(63)
                .iconResId(R.drawable.ic_electrical)
                .categoryTag("ac_repair")
                .build());

        list.add(new Service.Builder()
                .name("Pest Control")
                .description("Termite, cockroach & rodent treatment")
                .basePrice("From Rs. 1,500")
                .rating(4.2f)
                .reviewCount(41)
                .iconResId(R.drawable.ic_cleaning)
                .categoryTag("pest_control")
                .build());

        return list;
    }
}