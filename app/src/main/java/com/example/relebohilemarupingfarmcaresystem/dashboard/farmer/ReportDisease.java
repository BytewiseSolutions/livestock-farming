package com.example.relebohilemarupingfarmcaresystem.dashboard.farmer;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.location.Address;
import android.location.Geocoder;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Locale;

import com.example.relebohilemarupingfarmcaresystem.R;
import com.example.relebohilemarupingfarmcaresystem.db.DBHelper;
import com.example.relebohilemarupingfarmcaresystem.util.NotificationHelper;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.appbar.MaterialToolbar;
import java.util.ArrayList;
import java.util.Calendar;

public class ReportDisease extends Fragment {

    Spinner spinnerAnimal;
    EditText etAnimalCount, etSymptoms, etDescription, etDateObserved, etLocation;
    Button btnSubmit;
    LinearLayout btnUploadPhoto;
    TextView txtPhotoName;

    DBHelper dbHelper;
    List<String> animalNames = new ArrayList<>();
    List<Integer> animalIds = new ArrayList<>();
    Uri selectedPhotoUri = null;
    String savedPhotoPath = null;
    double latitude = 0, longitude = 0;
    FusedLocationProviderClient fusedLocationClient;

    ActivityResultLauncher<String> photoPickerLauncher;
    ActivityResultLauncher<String[]> locationPermissionLauncher;

    public ReportDisease() {}

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        photoPickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(), uri -> {
                    if (uri != null) {
                        selectedPhotoUri = uri;
                        savedPhotoPath = copyImageToAppStorage(uri);
                        txtPhotoName.setText(uri.getLastPathSegment());
                    }
                });

        locationPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                    Boolean fine = result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                    if (Boolean.TRUE.equals(fine)) captureLocation();
                    else Toast.makeText(getContext(), "Location permission denied", Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_report_disease, container, false);

        MaterialToolbar toolbar = view.findViewById(R.id.farmerToolbar);
        toolbar.setTitle("Report Disease");
        toolbar.setTitleTextColor(Color.WHITE);
        toolbar.setContentInsetStartWithNavigation(0);
        toolbar.setPadding(0, 18, 0, 0);

        spinnerAnimal   = view.findViewById(R.id.spinnerAnimal);
        etAnimalCount   = view.findViewById(R.id.etAnimalCount);
        etSymptoms      = view.findViewById(R.id.etSymptoms);
        etDescription   = view.findViewById(R.id.etDescription);
        etDateObserved  = view.findViewById(R.id.etDateObserved);
        etLocation      = view.findViewById(R.id.etLocation);
        btnSubmit       = view.findViewById(R.id.btnSubmitReport);
        btnUploadPhoto  = view.findViewById(R.id.btnUploadPhoto);
        txtPhotoName    = view.findViewById(R.id.txtPhotoName);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());
        dbHelper = new DBHelper(getContext());

        loadAnimals();
        requestLocationAndCapture();

        etDateObserved.setOnClickListener(v -> showDatePicker());

        btnUploadPhoto.setOnClickListener(v ->
                photoPickerLauncher.launch("image/*"));

        btnSubmit.setOnClickListener(v -> submitReport());

        return view;
    }

    private void loadAnimals() {
        Cursor cursor = dbHelper.getAnimals();
        if (cursor.moveToFirst()) {
            do {
                animalIds.add(cursor.getInt(cursor.getColumnIndexOrThrow("animal_id")));
                animalNames.add(cursor.getString(cursor.getColumnIndexOrThrow("animal_name")));
            } while (cursor.moveToNext());
        }
        cursor.close();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, animalNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAnimal.setAdapter(adapter);
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(requireContext(), (datePicker, year, month, day) -> {
            String date = year + "-" + String.format("%02d", month + 1) + "-" + String.format("%02d", day);
            etDateObserved.setText(date);
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void requestLocationAndCapture() {
        if (ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            captureLocation();
        } else {
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION});
        }
    }

    private void captureLocation() {
        if (ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) return;
        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                latitude = location.getLatitude();
                longitude = location.getLongitude();
                resolveVillageName(latitude, longitude);
            }
        });
    }

    private void resolveVillageName(double lat, double lng) {
        try {
            Geocoder geocoder = new Geocoder(requireContext(), Locale.getDefault());
            List<Address> addresses = geocoder.getFromLocation(lat, lng, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);

                // Try to get the most specific area name
                String specific = address.getSubLocality();
                if (specific == null || specific.isEmpty()) specific = address.getSubAdminArea();
                if (specific == null || specific.isEmpty()) specific = address.getLocality();

                String district = address.getAdminArea();

                String result;
                if (specific != null && !specific.isEmpty()
                        && district != null && !district.isEmpty()
                        && !specific.equalsIgnoreCase(district)) {
                    // e.g. "Ha Abia, Maseru"
                    result = specific + ", " + district;
                } else if (district != null && !district.isEmpty()) {
                    // only district available or both are same
                    result = district;
                } else if (specific != null && !specific.isEmpty()) {
                    result = specific;
                } else {
                    result = String.format(Locale.getDefault(), "%.5f, %.5f", lat, lng);
                }
                etLocation.setText(result);
            } else {
                etLocation.setText(String.format(Locale.getDefault(), "%.5f, %.5f", lat, lng));
            }
        } catch (IOException e) {
            etLocation.setText(String.format(Locale.getDefault(), "%.5f, %.5f", lat, lng));
        }
    }

    private void submitReport() {
        String countStr     = etAnimalCount.getText().toString().trim();
        String symptoms     = etSymptoms.getText().toString().trim();
        String description  = etDescription.getText().toString().trim();
        String date         = etDateObserved.getText().toString().trim();
        String villageName  = etLocation.getText().toString().trim();

        if (symptoms.isEmpty() || countStr.isEmpty() || date.isEmpty()) {
            Toast.makeText(getContext(), "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (animalIds.isEmpty()) {
            Toast.makeText(getContext(), "No animals available", Toast.LENGTH_SHORT).show();
            return;
        }

        int animalId = animalIds.get(spinnerAnimal.getSelectedItemPosition());
        int numberAffected = Integer.parseInt(countStr);
        String photoPath = savedPhotoPath;

        SharedPreferences prefs = requireActivity().getSharedPreferences("session", Context.MODE_PRIVATE);
        int userId = prefs.getInt("user_id", -1);

        long locationId = dbHelper.insertLocation(latitude, longitude, villageName);
        boolean success = dbHelper.insertReport(userId, animalId, symptoms, description,
                numberAffected, date, photoPath, locationId);

        if (success) {
            NotificationHelper.sendAlertNotification(requireContext(),
                    "New Disease Report",
                    "A farmer has submitted a new livestock disease report.");
            Toast.makeText(getContext(), "Report submitted successfully", Toast.LENGTH_SHORT).show();
            requireActivity().getSupportFragmentManager().popBackStack();
        } else {
            Toast.makeText(getContext(), "Failed to submit report", Toast.LENGTH_SHORT).show();
        }
    }

    private String copyImageToAppStorage(Uri uri) {
        try {
            InputStream in = requireContext().getContentResolver().openInputStream(uri);
            if (in == null) return null;
            File dir = new File(requireContext().getFilesDir(), "report_photos");
            dir.mkdirs();
            File out = new File(dir, "photo_" + System.currentTimeMillis() + ".jpg");
            FileOutputStream fos = new FileOutputStream(out);
            byte[] buf = new byte[4096];
            int len;
            while ((len = in.read(buf)) > 0) fos.write(buf, 0, len);
            fos.close();
            in.close();
            return out.getAbsolutePath();
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) dbHelper.close();
    }
}