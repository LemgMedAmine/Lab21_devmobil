package ensa.ma.sensors.fragments;

import android.content.Context;
import android.hardware.Sensor;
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

import java.util.List;

import ensa.ma.sensors.utils.SensorFormatter;
import ensa.ma.sensors.utils.UiStyles;

/**
 * Commentaire Mohammed Amine Lemghili :
 * Fragment dedie a l'affichage de tous les capteurs disponibles sur le telephone.
 */
public class SensorsListFragment extends Fragment {

    private SensorManager sensorManager;
    private LinearLayout container;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup parent,
            @Nullable Bundle savedInstanceState) {

        ScrollView scrollView = new ScrollView(requireContext());
        scrollView.setFillViewport(true);
        scrollView.setBackgroundResource(ensa.ma.sensors.R.drawable.content_background);

        container = UiStyles.createScreen(requireContext());

        scrollView.addView(container);

        // Commentaire Mohammed Amine Lemghili : SensorManager est le point d'entree Android vers tous les capteurs.
        sensorManager = (SensorManager)
                requireActivity().getSystemService(Context.SENSOR_SERVICE);

        displaySensors();

        return scrollView;
    }

    private void displaySensors() {
        List<Sensor> sensors = sensorManager.getSensorList(Sensor.TYPE_ALL);

        for (Sensor sensor : sensors) {
            LinearLayout card = UiStyles.createCard(requireContext());

            TextView titleView = UiStyles.createTitle(requireContext(), sensor.getName());
            titleView.setTextSize(18);

            TextView textView = UiStyles.createMutedText(requireContext());
            textView.setText(SensorFormatter.format(sensor));

            // Commentaire Mohammed Amine Lemghili : chaque TextView represente une fiche technique de capteur.
            card.addView(titleView);
            card.addView(textView);
            container.addView(card);
        }
    }
}
