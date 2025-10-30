package com.example.practicamaps;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.location.Address;
import android.location.Geocoder;
import android.widget.ProgressBar;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap myMap;
    private LatLngBounds familyBounds;
    private final List<FamilyMember> familyMembers = new ArrayList<>();
    private FloatingActionButton fabLocate; // Botón de localización
    private ProgressBar progressBar;  // Barra de progreso (opcional si se requiere)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Configura el Toolbar
        MaterialToolbar toolbar = findViewById(R.id.toolbarModern);
        setSupportActionBar(toolbar);

        // Inicializa la barra de progreso (si se necesita)
        progressBar = findViewById(R.id.progressBar);
        progressBar.setVisibility(View.VISIBLE);

        // Inicializa el mapa
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.fragmentNewMap);
        mapFragment.getMapAsync(this);

        // Configura el FAB (Floating Action Button)
        fabLocate = findViewById(R.id.fabLocate);
        fabLocate.setOnClickListener(v -> centerMapOnLocation());

        // Configura el botón para ajustar el mapa
        Button btnFit = findViewById(R.id.btnFill);
        btnFit.setOnClickListener(v -> fitAllFamily());
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        myMap = googleMap;
        myMap.getUiSettings().setZoomControlsEnabled(true);
        myMap.getUiSettings().setMapToolbarEnabled(false);

        // Inicializa los datos de los familiares
        initFamilyData();

        // Agrega los marcadores en el mapa
        addFamilyMarkers();

        // Configura la ventana de información para los marcadores
        setupInfoWindow();

        // Configura el callback para asegurar que el mapa está completamente cargado
        myMap.setOnMapLoadedCallback(new GoogleMap.OnMapLoadedCallback() {
            @Override
            public void onMapLoaded() {
                // Ahora que el mapa está cargado y su tamaño está disponible, ajusta la vista para mostrar todos los marcadores
                fitAllFamily();
            }
        });

        // Oculta la barra de progreso
        progressBar.setVisibility(View.GONE);
    }

    // Inicializa los datos de los familiares
    private void initFamilyData() {
        familyMembers.clear();
        familyMembers.add(new FamilyMember("Hogar (Padres, Hermana y Yo)", FamilyMember.Relationship.PARENT, -17.699810, -63.178472, "Ubicación de los Padres", "Actualidad"));
        familyMembers.add(new FamilyMember("Hermano", FamilyMember.Relationship.SIBLING, -17.680912, -63.155224, "Ubicación del Hermano", "Actualidad"));
        familyMembers.add(new FamilyMember("Hermana", FamilyMember.Relationship.SIBLING, 29.829313, -95.834873, "Ubicación de la Hermana", "Actualidad"));
        familyMembers.add(new FamilyMember("Abuelo materno", FamilyMember.Relationship.GRANDPARENT, -16.523818, -68.122050, "Ubicación del Abuelo Materno", "Actualidad"));
        familyMembers.add(new FamilyMember("Abuela materna", FamilyMember.Relationship.GRANDPARENT, -17.7582922, -63.1688281, "Ubicación de la Abuela Materna", "Actualidad"));
    }

    // Agrega los marcadores de los familiares al mapa
    private void addFamilyMarkers() {
        if (myMap == null) return;

        LatLngBounds.Builder boundsBuilder = new LatLngBounds.Builder();

        for (FamilyMember member : familyMembers) {
            LatLng position = new LatLng(member.getLatitude(), member.getLongitude());
            float hue = hueFor(member.getRelationship());
            MarkerOptions markerOptions = new MarkerOptions()
                    .position(position)
                    .title(member.getFullName())
                    .snippet(formatSnippet(member))
                    .icon(BitmapDescriptorFactory.defaultMarker(hue));
            myMap.addMarker(markerOptions);
            boundsBuilder.include(position);
        }

        try {
            familyBounds = boundsBuilder.build();
        } catch (IllegalStateException ignored) {
            familyBounds = null;
        }
    }

    // Formatea el texto del snippet del marcador
    private String formatSnippet(FamilyMember member) {
        String relation = readableRelation(member.getRelationship());
        String years = member.getYears() == null ? "" : (" • " + member.getYears());
        return relation + " • " + member.getPlaceDescription() + years;
    }

    // Ajusta la cámara para mostrar todos los marcadores
    private void fitAllFamily() {
        if (myMap == null) return;
        if (familyBounds != null) {
            myMap.animateCamera(CameraUpdateFactory.newLatLngBounds(familyBounds, 120));
        } else if (!familyMembers.isEmpty()) {
            FamilyMember first = familyMembers.get(0);
            myMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(first.getLatitude(), first.getLongitude()), 12f));
        }
    }

    // Configura la ventana de información personalizada para los marcadores
    private void setupInfoWindow() {
        myMap.setInfoWindowAdapter(new GoogleMap.InfoWindowAdapter() {
            @Override
            public View getInfoWindow(Marker marker) {
                return null; // Usa la ventana por defecto
            }

            @Override
            public View getInfoContents(Marker marker) {
                View view = getLayoutInflater().inflate(R.layout.info_window, null);
                TextView tvTitle = view.findViewById(R.id.tvTitle);
                TextView tvSubtitle = view.findViewById(R.id.tvSubtitle);
                TextView tvYears = view.findViewById(R.id.tvYears);

                tvTitle.setText(marker.getTitle());
                String snippet = marker.getSnippet();
                if (snippet != null) {
                    String[] parts = snippet.split(" • ");
                    if (parts.length >= 2) {
                        tvSubtitle.setText(parts[0] + " • " + parts[1]);
                        if (parts.length >= 3) {
                            tvYears.setText(parts[2]);
                            tvYears.setVisibility(View.VISIBLE);
                        } else {
                            tvYears.setVisibility(View.GONE);
                        }
                    } else {
                        tvSubtitle.setText(snippet);
                        tvYears.setVisibility(View.GONE);
                    }
                }
                return view;
            }
        });
    }

    // Define una etiqueta legible para cada tipo de relación
    private String readableRelation(FamilyMember.Relationship relationship) {
        switch (relationship) {
            case SELF: return "Yo";
            case PARENT: return "Padre/Madre";
            case GRANDPARENT: return "Abuelo/Abuela";
            case UNCLE_AUNT: return "Tío/Tía";
            case SIBLING: return "Hermano/Hermana";
            case COUSIN: return "Primo/Prima";
            default: return "Familiar";
        }
    }

    // Asigna un color a cada marcador basado en la relación
    private float hueFor(FamilyMember.Relationship relationship) {
        switch (relationship) {
            case SELF: return BitmapDescriptorFactory.HUE_CYAN;
            case PARENT: return BitmapDescriptorFactory.HUE_BLUE;
            case GRANDPARENT: return BitmapDescriptorFactory.HUE_GREEN;
            case UNCLE_AUNT: return BitmapDescriptorFactory.HUE_ORANGE;
            case SIBLING: return BitmapDescriptorFactory.HUE_BLUE;
            case COUSIN: return BitmapDescriptorFactory.HUE_RED;
            default: return BitmapDescriptorFactory.HUE_AZURE;
        }
    }

    // Centra el mapa en la ubicación actual
    private void centerMapOnLocation() {
        if (myMap != null) {
            // Aquí se debería usar el método de geolocalización para obtener la ubicación actual
            // Por simplicidad, centramos el mapa en un lugar fijo (puedes mejorar esto con el GPS).
            LatLng currentLocation = new LatLng(-17.78629, -63.18117); // Ubicación ficticia (Santa Cruz)
            myMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 12f));
        }
    }

    // Convierte una dirección en coordenadas (con fallback)
    private LatLng geocodeOrFallback(String query) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> results = geocoder.getFromLocationName(query, 1);
            if (results != null && !results.isEmpty()) {
                Address address = results.get(0);
                return new LatLng(address.getLatitude(), address.getLongitude());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        // Fallback: Santa Cruz
        return new LatLng(-17.78629, -63.18117);
    }
}
