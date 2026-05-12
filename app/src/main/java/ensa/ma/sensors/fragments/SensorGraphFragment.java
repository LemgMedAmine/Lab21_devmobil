package ensa.ma.sensors.fragments;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import ensa.ma.sensors.views.LineChartView;
import ensa.ma.sensors.utils.UiStyles;

/**
 * Commentaire Mohammed Amine Lemghili :
 * Fragment reutilisable pour les capteurs simples affiches sous forme de graphe.
 */
public class SensorGraphFragment extends Fragment implements SensorEventListener {

    private static final String ARG_SENSOR_TYPE = "sensor_type";
    private static final String ARG_TITLE = "title";
    private static final String ARG_MODE = "mode";

    private SensorManager sensorManager;
    private Sensor sensor;

    private TextView valueView;
    private LineChartView chartView;

    private int sensorType;
    private String title;
    private String mode;

    private final Handler simulationHandler = new Handler(Looper.getMainLooper());
    private float simulationTime = 0f;

    public static SensorGraphFragment newInstance(
            int sensorType,
            String title,
            String mode) {

        SensorGraphFragment fragment = new SensorGraphFragment();

        Bundle args = new Bundle();
        args.putInt(ARG_SENSOR_TYPE, sensorType);
        args.putString(ARG_TITLE, title);
        args.putString(ARG_MODE, mode);

        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup parent,
            @Nullable Bundle savedInstanceState) {

        Bundle args = getArguments();
        sensorType = args != null ? args.getInt(ARG_SENSOR_TYPE) : Sensor.TYPE_ACCELEROMETER;
        title = args != null ? args.getString(ARG_TITLE, "Capteur") : "Capteur";
        mode = args != null ? args.getString(ARG_MODE, "FIRST_VALUE") : "FIRST_VALUE";

        sensorManager = (SensorManager)
                requireActivity().getSystemService(Context.SENSOR_SERVICE);

        sensor = sensorManager.getDefaultSensor(sensorType);

        ScrollView scrollView = new ScrollView(requireContext());
        scrollView.setFillViewport(true);
        scrollView.setBackgroundResource(ensa.ma.sensors.R.drawable.content_background);

        LinearLayout layout = UiStyles.createScreen(requireContext());

        TextView titleView = UiStyles.createTitle(requireContext(), title);

        LinearLayout valueCard = UiStyles.createCard(requireContext());
        valueView = UiStyles.createBodyText(requireContext());
        valueView.setText("En attente des donnees du capteur...");
        valueCard.addView(valueView);

        chartView = new LineChartView(requireContext());
        UiStyles.styleChart(chartView);
        chartView.setLayoutParams(
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        UiStyles.dp(requireContext(), 260)));

        layout.addView(titleView);
        layout.addView(valueCard);
        layout.addView(chartView);

        scrollView.addView(layout);
        return scrollView;
    }

    @Override
    public void onResume() {
        super.onResume();

        if (sensor != null) {
            // Commentaire Mohammed Amine Lemghili : on ecoute le capteur uniquement quand le fragment est visible.
            sensorManager.registerListener(
                    this,
                    sensor,
                    SensorManager.SENSOR_DELAY_NORMAL);
        } else {
            valueView.setText("Capteur indisponible. Simulation activee.");
            startSimulation();
        }
    }

    @Override
    public void onPause() {
        super.onPause();

        // Commentaire Mohammed Amine Lemghili : arreter l'ecoute economise la batterie.
        sensorManager.unregisterListener(this);
        simulationHandler.removeCallbacksAndMessages(null);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.values.length == 0) {
            return;
        }

        float value = extractValue(event.values);
        updateUi(value);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Commentaire Mohammed Amine Lemghili : l'accuracy n'est pas exploitee dans ce TP.
    }

    private float extractValue(float[] values) {
        // Commentaire Mohammed Amine Lemghili : le champ magnetique renvoie x, y, z ; on calcule donc la norme.
        if ("MAGNITUDE".equals(mode) && values.length >= 3) {
            return (float) Math.sqrt(
                    values[0] * values[0]
                            + values[1] * values[1]
                            + values[2] * values[2]);
        }

        return values[0];
    }

    private void updateUi(float value) {
        valueView.setText("Valeur detectee : " + value);
        chartView.addValue(value);
    }

    private void startSimulation() {
        // Commentaire Mohammed Amine Lemghili : simulation utile sur emulateur, car certains capteurs physiques manquent.
        simulationHandler.removeCallbacksAndMessages(null);
        simulationHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                simulationTime++;

                float value;

                if (sensorType == Sensor.TYPE_AMBIENT_TEMPERATURE) {
                    value = 24f + (float) Math.sin(simulationTime / 5f) * 3f;
                } else if (sensorType == Sensor.TYPE_RELATIVE_HUMIDITY) {
                    value = 55f + (float) Math.sin(simulationTime / 7f) * 15f;
                } else if (sensorType == Sensor.TYPE_PROXIMITY) {
                    value = simulationTime % 6 < 3 ? 0f : 5f;
                } else if (sensorType == Sensor.TYPE_MAGNETIC_FIELD) {
                    value = 45f + (float) Math.sin(simulationTime / 4f) * 10f;
                } else {
                    value = (float) Math.sin(simulationTime);
                }

                updateUi(value);
                simulationHandler.postDelayed(this, 1000);
            }
        }, 1000);
    }
}
