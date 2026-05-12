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

import java.util.LinkedList;
import java.util.Queue;

import ensa.ma.sensors.utils.UiStyles;

/**
 * Commentaire Mohammed Amine Lemghili :
 * Reconnaissance simple d'activite basee sur l'accelerometre.
 */
public class ActivityRecognitionFragment extends Fragment
        implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor accelerometer;

    private TextView resultView;

    private final float[] gravity = new float[3];
    private final Queue<Float> movementWindow = new LinkedList<>();

    private static final int WINDOW_SIZE = 30;
    private static final float ALPHA = 0.8f;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup parent,
            @Nullable Bundle savedInstanceState) {

        ScrollView scrollView = new ScrollView(requireContext());
        scrollView.setFillViewport(true);
        scrollView.setBackgroundResource(ensa.ma.sensors.R.drawable.content_background);

        LinearLayout layout = UiStyles.createScreen(requireContext());
        TextView titleView = UiStyles.createTitle(requireContext(), "Reconnaissance d'activite");
        LinearLayout card = UiStyles.createCard(requireContext());

        resultView = UiStyles.createBodyText(requireContext());
        resultView.setText("Calibration du mouvement...");
        card.addView(resultView);

        sensorManager = (SensorManager)
                requireActivity().getSystemService(Context.SENSOR_SERVICE);

        accelerometer =
                sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        layout.addView(titleView);
        layout.addView(card);
        scrollView.addView(layout);
        return scrollView;
    }

    @Override
    public void onResume() {
        super.onResume();

        if (accelerometer != null) {
            sensorManager.registerListener(
                    this,
                    accelerometer,
                    SensorManager.SENSOR_DELAY_GAME);
        } else {
            resultView.setText("Accelerometre indisponible.");
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        // Commentaire Mohammed Amine Lemghili : reconnaissance arretee quand l'ecran n'est plus actif.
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

        // Commentaire Mohammed Amine Lemghili : filtre passe-bas pour estimer la gravite.
        gravity[0] = ALPHA * gravity[0] + (1 - ALPHA) * x;
        gravity[1] = ALPHA * gravity[1] + (1 - ALPHA) * y;
        gravity[2] = ALPHA * gravity[2] + (1 - ALPHA) * z;

        float linearX = x - gravity[0];
        float linearY = y - gravity[1];
        float linearZ = z - gravity[2];

        // Commentaire Mohammed Amine Lemghili : mouvement lineaire sans la composante principale de gravite.
        float movement = (float) Math.sqrt(
                linearX * linearX
                        + linearY * linearY
                        + linearZ * linearZ);

        addMovementValue(movement);

        String activity = classifyActivity(x, y, z);

        resultView.setText(
                "X : " + x + "\n"
                        + "Y : " + y + "\n"
                        + "Z : " + z + "\n\n"
                        + "Mouvement : " + movement + "\n\n"
                        + "Activite detectee : " + activity);
    }

    private void addMovementValue(float movement) {
        // Commentaire Mohammed Amine Lemghili : fenetre glissante pour eviter une classification trop nerveuse.
        if (movementWindow.size() >= WINDOW_SIZE) {
            movementWindow.poll();
        }

        movementWindow.add(movement);
    }

    private String classifyActivity(float x, float y, float z) {

        if (movementWindow.size() < WINDOW_SIZE) {
            return "Calibration...";
        }

        float mean = 0f;
        float max = 0f;

        for (float value : movementWindow) {
            mean += value;
            max = Math.max(max, value);
        }

        mean = mean / movementWindow.size();

        float variance = 0f;

        for (float value : movementWindow) {
            variance += (value - mean) * (value - mean);
        }

        variance = variance / movementWindow.size();

        float standardDeviation = (float) Math.sqrt(variance);

        // Commentaire Mohammed Amine Lemghili : un pic tres fort correspond souvent a un saut.
        if (max > 10f) {
            return "Saut";
        }

        // Commentaire Mohammed Amine Lemghili : une variation reguliere indique generalement la marche.
        if (standardDeviation > 1.2f) {
            return "Marche";
        }

        if (Math.abs(z) > 8f) {
            return "Stable / telephone a plat";
        }

        if (Math.abs(y) > 7f || Math.abs(x) > 7f) {
            return "Assis ou debout selon l'orientation du telephone";
        }

        return "Position stable";
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Commentaire Mohammed Amine Lemghili : precision ignoree dans cette reconnaissance simple.
    }
}
