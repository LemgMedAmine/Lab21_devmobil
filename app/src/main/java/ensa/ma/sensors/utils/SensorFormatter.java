package ensa.ma.sensors.utils;

import android.hardware.Sensor;
import android.os.Build;

import java.util.Locale;

/**
 * Commentaire Mohammed Amine Lemghili :
 * Cette classe isole le formatage des capteurs pour garder les fragments lisibles.
 */
public final class SensorFormatter {

    private SensorFormatter() {
        // Commentaire Mohammed Amine Lemghili : constructeur prive car la classe ne contient que des outils statiques.
    }

    /**
     * Commentaire Mohammed Amine Lemghili :
     * Transforme toutes les informations techniques importantes d'un capteur en texte affichable.
     */
    public static String format(Sensor sensor) {
        return "Id : " + formatSensorId(sensor) + "\n"
                + "Name : " + sensor.getName() + "\n"
                + "Vendor : " + sensor.getVendor() + "\n"
                + "Version : " + sensor.getVersion() + "\n"
                + "Type : " + formatStringType(sensor) + "\n"
                + "Int Type : " + sensor.getType() + "\n"
                + "Resolution : " + sensor.getResolution() + "\n"
                + "Power : " + sensor.getPower() + " mA\n"
                + "Maximum Range : " + sensor.getMaximumRange() + "\n"
                + "Min Delay : " + sensor.getMinDelay() + " us\n"
                + "Vitesse maximale d'acquisition : "
                + formatMaxAcquisitionSpeed(sensor.getMinDelay()) + "\n";
    }

    private static String formatSensorId(Sensor sensor) {
        // Commentaire Mohammed Amine Lemghili : getId() existe a partir d'Android 7.0, donc on protege les anciens appareils.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return String.valueOf(sensor.getId());
        }

        return "Non disponible";
    }

    private static String formatStringType(Sensor sensor) {
        // Commentaire Mohammed Amine Lemghili : getStringType() existe depuis Android 4.4W, sinon on garde un libelle manuel.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT_WATCH) {
            return sensor.getStringType();
        }

        return sensorTypeToString(sensor.getType());
    }

    private static String formatMaxAcquisitionSpeed(int minDelay) {
        // Commentaire Mohammed Amine Lemghili : minDelay est en microsecondes, donc 1 000 000 / minDelay donne des mesures par seconde.
        if (minDelay <= 0) {
            return "Non limitee ou controlee par evenements";
        }

        float hz = 1000000f / minDelay;
        return String.format(Locale.US, "%.2f Hz", hz);
    }

    private static String sensorTypeToString(int sensorType) {
        // Commentaire Mohammed Amine Lemghili : cette table rend les anciens appareils plus faciles a lire pendant le TP.
        switch (sensorType) {
            case Sensor.TYPE_ACCELEROMETER:
                return "Accelerometer";
            case Sensor.TYPE_AMBIENT_TEMPERATURE:
                return "Ambient Temperature";
            case Sensor.TYPE_GRAVITY:
                return "Gravity";
            case Sensor.TYPE_GYROSCOPE:
                return "Gyroscope";
            case Sensor.TYPE_LIGHT:
                return "Light";
            case Sensor.TYPE_MAGNETIC_FIELD:
                return "Magnetic Field";
            case Sensor.TYPE_PRESSURE:
                return "Pressure";
            case Sensor.TYPE_PROXIMITY:
                return "Proximity";
            case Sensor.TYPE_RELATIVE_HUMIDITY:
                return "Relative Humidity";
            case Sensor.TYPE_ROTATION_VECTOR:
                return "Rotation Vector";
            case Sensor.TYPE_STEP_COUNTER:
                return "Step Counter";
            default:
                return "Unknown";
        }
    }
}
