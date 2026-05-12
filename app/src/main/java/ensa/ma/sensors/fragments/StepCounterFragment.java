package ensa.ma.sensors.fragments;

import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import ensa.ma.sensors.utils.UiStyles;

/**
 * Commentaire Mohammed Amine Lemghili :
 * Fragment du compteur de pas avec gestion de la permission Android 10+.
 */
public class StepCounterFragment extends Fragment implements SensorEventListener {

    private static final int REQUEST_ACTIVITY_RECOGNITION = 1001;
    private static final String ACTIVITY_RECOGNITION_PERMISSION =
            "android.permission.ACTIVITY_RECOGNITION";

    private SensorManager sensorManager;
    private Sensor stepCounterSensor;
    private TextView textView;

    private float initialSteps = -1;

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
        TextView titleView = UiStyles.createTitle(requireContext(), "Compteur de pas");
        LinearLayout card = UiStyles.createCard(requireContext());

        textView = UiStyles.createBodyText(requireContext());
        textView.setText("En attente du capteur de pas...");
        card.addView(textView);

        sensorManager = (SensorManager)
                requireActivity().getSystemService(Context.SENSOR_SERVICE);

        stepCounterSensor =
                sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);

        layout.addView(titleView);
        layout.addView(card);
        scrollView.addView(layout);
        return scrollView;
    }

    @Override
    public void onResume() {
        super.onResume();

        if (stepCounterSensor == null) {
            textView.setText("Capteur de pas indisponible.");
            return;
        }

        // Commentaire Mohammed Amine Lemghili : Android 10 demande une permission runtime pour l'activite physique.
        if (Build.VERSION.SDK_INT >= 29
                && ContextCompat.checkSelfPermission(
                requireContext(),
                ACTIVITY_RECOGNITION_PERMISSION)
                != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                    new String[]{ACTIVITY_RECOGNITION_PERMISSION},
                    REQUEST_ACTIVITY_RECOGNITION);
        } else {
            startSensor();
        }
    }

    private void startSensor() {
        textView.setText("En attente des pas...");
        // Commentaire Mohammed Amine Lemghili : le compteur de pas est peu couteux en energie.
        sensorManager.registerListener(
                this,
                stepCounterSensor,
                SensorManager.SENSOR_DELAY_NORMAL);
    }

    @Override
    public void onPause() {
        super.onPause();
        // Commentaire Mohammed Amine Lemghili : on libere le capteur des que l'ecran n'est plus visible.
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float totalStepsSinceBoot = event.values[0];

        if (initialSteps < 0) {
            initialSteps = totalStepsSinceBoot;
        }

        int sessionSteps = (int) (totalStepsSinceBoot - initialSteps);

        textView.setText(
                "Pas depuis le dernier redemarrage : "
                        + (int) totalStepsSinceBoot
                        + "\n\nPas de la session : "
                        + sessionSteps);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Commentaire Mohammed Amine Lemghili : precision non utilisee pour un simple compteur.
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_ACTIVITY_RECOGNITION) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startSensor();
            } else {
                textView.setText("Permission refusee.");
            }
        }
    }
}
