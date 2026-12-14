package com.example.navisense;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

public class IndoorMapView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public IndoorMapView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth(), h = getHeight();
        canvas.drawColor(0xFFF4F4F4);

        paint.setColor(0xFFAAAAAA);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.5f);
        canvas.drawRect(4, 4, w - 4, h - 4, paint);

        // Simple room walls matching the reference map illustration
        canvas.drawLine(w * .22f, 4, w * .22f, h * .28f, paint);
        canvas.drawLine(w * .22f, h * .28f, w * .48f, h * .28f, paint);
        canvas.drawLine(w * .48f, 4, w * .48f, h * .28f, paint);
        canvas.drawLine(w * .70f, 4, w * .70f, h * .40f, paint);
        canvas.drawLine(w * .70f, h * .40f, w - 4, h * .40f, paint);
        canvas.drawLine(4, h * .55f, w * .25f, h * .55f, paint);
        canvas.drawLine(w * .25f, h * .55f, w * .25f, h - 4, paint);
        canvas.drawLine(w * .48f, h * .48f, w * .48f, h * .78f, paint);
        canvas.drawLine(w * .48f, h * .78f, w * .76f, h * .78f, paint);
        canvas.drawLine(w * .76f, h * .58f, w * .76f, h - 4, paint);
        canvas.drawLine(w * .76f, h * .58f, w - 4, h * .58f, paint);

        // Blue route
        paint.setColor(0xFF0875D1);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(4.5f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        Path route = new Path();
        route.moveTo(w * .25f, h * .88f);
        route.lineTo(w * .25f, h * .72f);
        route.lineTo(w * .42f, h * .72f);
        route.lineTo(w * .42f, h * .55f);
        route.lineTo(w * .62f, h * .55f);
        route.lineTo(w * .62f, h * .34f);
        route.lineTo(w * .84f, h * .34f);
        route.lineTo(w * .84f, h * .18f);
        canvas.drawPath(route, paint);

        // Start dot
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF0875D1);
        canvas.drawCircle(w * .25f, h * .88f, 7, paint);

        // Destination marker
        paint.setColor(0xFFE95B5B);
        canvas.drawCircle(w * .84f, h * .15f, 8, paint);
        canvas.drawCircle(w * .84f, h * .15f, 3, new Paint(Paint.ANTI_ALIAS_FLAG));
    }
}
