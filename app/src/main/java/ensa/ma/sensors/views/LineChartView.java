package ensa.ma.sensors.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;

import ensa.ma.sensors.R;

/**
 * Commentaire Mohammed Amine Lemghili :
 * Vue personnalisee simple pour afficher une courbe sans dependance externe.
 */
public class LineChartView extends View {

    private final List<Float> values = new ArrayList<>();
    private final int maxPoints = 80;

    private final Paint axisPaint = new Paint();
    private final Paint gridPaint = new Paint();
    private final Paint linePaint = new Paint();
    private final Paint fillPaint = new Paint();
    private final Paint textPaint = new Paint();

    public LineChartView(Context context) {
        super(context);

        // Commentaire Mohammed Amine Lemghili : peinture des axes du graphe.
        axisPaint.setColor(ContextCompat.getColor(context, R.color.green_500));
        axisPaint.setStrokeWidth(3);
        axisPaint.setAntiAlias(true);

        // Commentaire Mohammed Amine Lemghili : grille discrete pour mieux lire les variations.
        gridPaint.setColor(ContextCompat.getColor(context, R.color.divider_soft));
        gridPaint.setStrokeWidth(1);

        // Commentaire Mohammed Amine Lemghili : peinture de la courbe principale.
        linePaint.setColor(ContextCompat.getColor(context, R.color.blue_700));
        linePaint.setStrokeWidth(5);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setAntiAlias(true);

        fillPaint.setColor(ContextCompat.getColor(context, R.color.blue_100));
        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setAlpha(130);

        // Commentaire Mohammed Amine Lemghili : peinture du texte min/max et de l'etat d'attente.
        textPaint.setColor(ContextCompat.getColor(context, R.color.text_secondary));
        textPaint.setTextSize(28);
        textPaint.setAntiAlias(true);
    }

    public void addValue(float value) {
        // Commentaire Mohammed Amine Lemghili : on garde seulement les derniers points pour eviter une liste infinie.
        if (values.size() >= maxPoints) {
            values.remove(0);
        }

        values.add(value);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();

        for (int i = 1; i <= 3; i++) {
            float y = 20 + i * ((height - 60f) / 4f);
            canvas.drawLine(40, y, width - 20, y, gridPaint);
        }

        // Commentaire Mohammed Amine Lemghili : axes horizontal et vertical du repere.
        canvas.drawLine(40, height - 40, width - 20, height - 40, axisPaint);
        canvas.drawLine(40, 20, 40, height - 40, axisPaint);

        if (values.size() < 2) {
            canvas.drawText("En attente des donnees...", 60, height / 2f, textPaint);
            return;
        }

        float min = Float.MAX_VALUE;
        float max = -Float.MAX_VALUE;

        // Commentaire Mohammed Amine Lemghili : min et max servent a normaliser la hauteur de la courbe.
        for (float value : values) {
            min = Math.min(min, value);
            max = Math.max(max, value);
        }

        if (max == min) {
            max = min + 1;
        }

        Path path = new Path();
        Path fillPath = new Path();

        for (int i = 0; i < values.size(); i++) {
            float x = 40 + i * ((width - 80f) / (maxPoints - 1));
            float normalizedValue = (values.get(i) - min) / (max - min);
            float y = height - 40 - normalizedValue * (height - 80);

            if (i == 0) {
                path.moveTo(x, y);
                fillPath.moveTo(x, height - 40);
                fillPath.lineTo(x, y);
            } else {
                path.lineTo(x, y);
                fillPath.lineTo(x, y);
            }
        }

        float lastX = 40 + (values.size() - 1) * ((width - 80f) / (maxPoints - 1));
        fillPath.lineTo(lastX, height - 40);
        fillPath.close();

        canvas.drawPath(fillPath, fillPaint);
        canvas.drawPath(path, linePaint);
        canvas.drawText("Min : " + min + " | Max : " + max, 60, 40, textPaint);
    }
}
