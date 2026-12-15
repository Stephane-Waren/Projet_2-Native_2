package com.example.projet_2;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {
    private static final int CODE_DEMANDE_PERMISSIONS = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        if (permissionsAccordees()) {
            configurerOnglets();
        } else {
            ActivityCompat.requestPermissions(this, getPermissionsNecessaires(), CODE_DEMANDE_PERMISSIONS);
        }

    }

    private void configurerOnglets() {
        TabLayout tabLayout = findViewById(R.id.zone_onglets);
        ViewPager2 viewPager2 = findViewById(R.id.details_onglet);
        VPAdapter vpAdapter = new VPAdapter(this);
        viewPager2.setAdapter(vpAdapter);
        TabLayoutMediator mediateur = new TabLayoutMediator(tabLayout, viewPager2, (tab, position) -> {
            tab.setText(vpAdapter.getTitre(position));
        });
        mediateur.attach();
    }


    private String[] getPermissionsNecessaires() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return new String[]{
                    Manifest.permission.READ_MEDIA_VIDEO,
                    Manifest.permission.READ_MEDIA_AUDIO
            };
        }
        return new String[]{Manifest.permission.READ_EXTERNAL_STORAGE};
    }


    private boolean permissionsAccordees() {
        for (String permission : getPermissionsNecessaires()) {
            if (ContextCompat.checkSelfPermission(this, permission)
                    != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == CODE_DEMANDE_PERMISSIONS) {
            if (!permissionsAccordees()) {
                Toast.makeText(this,
                        "Permissions refusées : impossible d'afficher vos médias",
                        Toast.LENGTH_LONG).show();
            }
            configurerOnglets();
        }
    }
}