package ensa.ma.sensors;

import android.hardware.Sensor;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.snackbar.Snackbar;

import ensa.ma.sensors.fragments.ActivityRecognitionFragment;
import ensa.ma.sensors.fragments.CompassFragment;
import ensa.ma.sensors.fragments.MotionSensorFragment;
import ensa.ma.sensors.fragments.SensorGraphFragment;
import ensa.ma.sensors.fragments.SensorsListFragment;
import ensa.ma.sensors.fragments.StepCounterFragment;

/**
 * Commentaire Mohammed Amine Lemghili :
 * Activite principale qui relie le menu lateral a tous les fragments du TP capteurs.
 */
public class MainActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Snackbar.make(view, "Application Sensor - Mohammed Amine Lemghili", Snackbar.LENGTH_LONG)
                        .setAction("Action", null).show();
            }
        });

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);

        // Commentaire Mohammed Amine Lemghili : le toggle affiche le bouton hamburger du menu lateral.
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Commentaire Mohammed Amine Lemghili : MainActivity decide quel fragment ouvrir selon l'item clique.
        navigationView.setNavigationItemSelectedListener(this);

        if (savedInstanceState == null) {
            openFragment(new SensorsListFragment());
            navigationView.setCheckedItem(R.id.menu_sensors);
            setTitle(getString(R.string.menu_list));
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        item.setChecked(true);

        // Commentaire Mohammed Amine Lemghili : chaque bloc ouvre un fragment separe pour garder un code clair.
        if (id == R.id.menu_sensors) {
            openFragment(new SensorsListFragment());
            setTitle(getString(R.string.menu_list));
        }

        if (id == R.id.menu_temperature) {
            openFragment(
                    SensorGraphFragment.newInstance(
                            Sensor.TYPE_AMBIENT_TEMPERATURE,
                            "Temp\u00e9rature ambiante",
                            "FIRST_VALUE"));
            setTitle(getString(R.string.menu_temp));
        }

        if (id == R.id.menu_humidity) {
            openFragment(
                    SensorGraphFragment.newInstance(
                            Sensor.TYPE_RELATIVE_HUMIDITY,
                            "Humidit\u00e9 relative",
                            "FIRST_VALUE"));
            setTitle(getString(R.string.menu_humid));
        }

        if (id == R.id.menu_proximity) {
            openFragment(
                    SensorGraphFragment.newInstance(
                            Sensor.TYPE_PROXIMITY,
                            "Capteur de proximit\u00e9",
                            "FIRST_VALUE"));
            setTitle(getString(R.string.menu_proximity));
        }

        if (id == R.id.menu_magnetic) {
            openFragment(
                    SensorGraphFragment.newInstance(
                            Sensor.TYPE_MAGNETIC_FIELD,
                            "Champ magn\u00e9tique",
                            "MAGNITUDE"));
            setTitle(getString(R.string.menu_magnetic));
        }

        if (id == R.id.menu_accelerometer) {
            openFragment(
                    MotionSensorFragment.newInstance(
                            Sensor.TYPE_ACCELEROMETER,
                            "Acc\u00e9l\u00e9rom\u00e8tre : x, y, z"));
            setTitle(getString(R.string.menu_accelerometer));
        }

        if (id == R.id.menu_gravity) {
            openFragment(
                    MotionSensorFragment.newInstance(
                            Sensor.TYPE_GRAVITY,
                            "Gravit\u00e9 : x, y, z"));
            setTitle(getString(R.string.menu_gravity));
        }

        if (id == R.id.menu_gyroscope) {
            openFragment(
                    MotionSensorFragment.newInstance(
                            Sensor.TYPE_GYROSCOPE,
                            "Gyroscope : rad/s"));
            setTitle(getString(R.string.menu_gyroscope));
        }

        if (id == R.id.menu_steps) {
            openFragment(new StepCounterFragment());
            setTitle(getString(R.string.menu_steps));
        }

        if (id == R.id.menu_compass) {
            openFragment(new CompassFragment());
            setTitle(getString(R.string.menu_compass));
        }

        if (id == R.id.menu_activity) {
            openFragment(new ActivityRecognitionFragment());
            setTitle(getString(R.string.menu_activity));
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void openFragment(Fragment fragment) {
        // Commentaire Mohammed Amine Lemghili : methode commune demandee dans le TP pour remplacer l'ecran courant.
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}
