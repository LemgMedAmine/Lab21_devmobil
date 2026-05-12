package ensa.ma.sensors.fragments;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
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
 * Fragment pour les capteurs qui retournent trois axes : x, y et z.
 */
public class MotionSensorFragment extends Fragment implements SensorEventListener {

    private static final String ARG_SENSOR_TYPE = "sensor_type";
    private static final String ARG_TITLE = "title";

    private SensorManager sensorManager;
    private Sensor sensor;

    private TextView valuesView;
    private LineChartView chartView;

    private int sensorType;
    private String title;

    public static MotionSensorFragment newInstance(int sensorType, String title) {
        MotionSensorFragment fragment = new MotionSensorFragment();

        Bundle args = new Bundle();
        args.putInt(ARG_SENSOR_TYPE, sensorType);
        args.putString(ARG_TITLE, title);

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
        title = args != null ? args.getString(ARG_TITLE, "Capteur de mouvement") : "Capteur de mouvement";

        sensorManager = (SensorManager)
                requireActivity().getSystemService(Context.SENSOR_SERVICE);

        sensor = sensorManager.getDefaultSensor(sensorType);

        ScrollView scrollView = new ScrollView(requireContext());
        scrollView.setFillViewport(true);
        scrollView.setBackgroundResource(ensa.ma.sensors.R.drawable.content_background);

        LinearLayout layout = UiStyles.createScreen(requireContext());

        TextView titleView = UiStyles.createTitle(requireContext(), title);

        LinearLayout valuesCard = UiStyles.createCard(requireContext());
        valuesView = UiStyles.createBodyText(requireContext());
        valuesView.setText("En attente des mesures x, y, z...");
        valuesCard.addView(valuesView);

        chartView = new LineChartView(requireContext());
        UiStyles.styleChart(chartView);
        chartView.setLayoutParams(
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        UiStyles.dp(requireContext(), 260)));

        layout.addView(titleView);
        layout.addView(valuesCard);
        layout.addView(chartView);

        scrollView.addView(layout);
        return scrollView;
    }

    @Override
    public void onResume() {
        super.onResume();

        if (sensor != null) {
            // Commentaire Mohammed Amine Lemghili : SENSOR_DELAY_NORMAL suffit pour observer les mouvements en TP.
            sensorManager.registerListener(
                    this,
                    sensor,
                    SensorManager.SENSOR_DELAY_NORMAL);
        } else {
            valuesView.setText("Capteur indisponible sur ce dispositif.");
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        // Commentaire Mohammed Amine Lemghili : important pour ne pas consommer la batterie en arriere-plan.
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.values.length < 3) {
            return;
        }

        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];

        // Commentaire Mohammed Amine Lemghili : la norme resume les trois axes en une seule valeur pour le graphe.
        float magnitude = (float) Math.sqrt(x * x + y * y + z * z);

        valuesView.setText(
                "X : " + x + "\n"
                        + "Y : " + y + "\n"
                        + "Z : " + z + "\n"
                        + "Norme : " + magnitude);

        chartView.addValue(magnitude);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Commentaire Mohammed Amine Lemghili : aucun traitement particulier de precision ici.
    }
}
