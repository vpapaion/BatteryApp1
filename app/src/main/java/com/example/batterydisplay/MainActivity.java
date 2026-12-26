package com.example.batterydisplay;

import android.app.Activity;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.Locale;

public class MainActivity extends Activity {
    private Dial dial;
    private boolean greek;
    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        public void onReceive(Context context, Intent i) {
            int level = i.getIntExtra(BatteryManager.EXTRA_LEVEL,-1);
            int scale = i.getIntExtra(BatteryManager.EXTRA_SCALE,-1);
            int percent = level >= 0 && level <= scale && scale > 0
                    ? Math.round(100f * level / scale) : -1;
            String label;
            switch (i.getIntExtra(BatteryManager.EXTRA_STATUS,-1)) {
                case BatteryManager.BATTERY_STATUS_FULL:
                    label = greek ? "Πλήρης φόρτιση" : "Fully charged"; break;
                case BatteryManager.BATTERY_STATUS_CHARGING:
                    label = greek ? "Φορτίζει" : "Charging"; break;
                case BatteryManager.BATTERY_STATUS_DISCHARGING:
                case BatteryManager.BATTERY_STATUS_NOT_CHARGING:
                    label = greek ? "Δεν φορτίζει" : "Not charging"; break;
                default: label = greek ? "Άγνωστη κατάσταση" : "Status unknown";
            }
            dial.update(percent,label);
        }
    };
    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        greek = "el".equals(Locale.getDefault().getLanguage());
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(Color.BLACK);
        root.setFitsSystemWindows(true);

        TextClock clock = new TextClock(this);
        clock.setFormat12Hour("HH:mm:ss");
        clock.setFormat24Hour("HH:mm:ss");
        clock.setTextColor(0xfff0f3f6);
        clock.setTextSize(40);
        clock.setTypeface(Typeface.create("sans-serif-light",0));
        clock.setFontFeatureSettings("tnum");
        clock.setGravity(Gravity.CENTER_HORIZONTAL|Gravity.BOTTOM);
        root.addView(clock, new LinearLayout.LayoutParams(-1,0,22));

        dial = new Dial();
        dial.update(-1, greek ? "Άγνωστη κατάσταση" : "Status unknown");
        root.addView(dial, new LinearLayout.LayoutParams(-1,0,56));

        FrameLayout bottom = new FrameLayout(this);
        Button exit = new Button(this);
        exit.setAllCaps(false);
        exit.setText(greek ? "Έξοδος" : "Exit");
        exit.setTextSize(17);
        exit.setTextColor(0xffedf1f5);
        exit.setOnClickListener(v -> finishAndRemoveTask());
        GradientDrawable pill = new GradientDrawable();
        pill.setColor(0xff17191c);
        pill.setCornerRadius(dp(32));
        pill.setStroke(dp(1),0xff34383e);
        exit.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33ffffff),pill,null));
        bottom.addView(exit,new FrameLayout.LayoutParams(dp(148),dp(54),Gravity.CENTER));
        root.addView(bottom,new LinearLayout.LayoutParams(-1,0,22));
        setContentView(root);
    }
    @Override protected void onStart() {
        super.onStart();
        registerReceiver(receiver,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
    }
    @Override protected void onStop() {
        unregisterReceiver(receiver);
        super.onStop();
    }

    private class Dial extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Typeface digits = Typeface.create("sans-serif-medium",0);
        private int value;
        private String number, status;
        Dial() { super(MainActivity.this); setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES); }
        void update(int percent, String label) {
            value = percent;
            number = value < 0 ? "—" : Integer.toString(value);
            status = label;
            setContentDescription(number + "%, " + status);
            invalidate();
        }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float unit = Math.min(getWidth(), getHeight()) / 400f;
            c.save();
            c.translate(getWidth()/2f,getHeight()/2f);
            c.scale(unit,unit);
            int color = value < 0 ? 0xffc7cbd0 : value < 20 ? 0xffff686e :
                    value < 70 ? 0xffffce52 : 0xff56e6b1;
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeWidth(10);
            p.setColor(0xff202427);
            c.drawCircle(0,0,174,p);
            p.setColor(color);
            if(value > 0) c.drawArc(-174,-174,174,174,-90,value*3.6f,false,p);
            p.setStrokeWidth(2);
            for(int i=0;i<100;i++) {
                p.setColor(i < value ? color : 0xff393d41);
                c.drawLine(0,-158,0,i%5==0 ? -148 : -154,p);
                c.rotate(3.6f);
            }
            p.setStyle(Paint.Style.FILL);
            p.setColor(color);
            p.setTypeface(digits);
            p.setLetterSpacing(-0.045f);
            p.setTextAlign(Paint.Align.LEFT);
            p.setTextSize(130);
            float size = Math.min(130,130*186/p.measureText(number));
            p.setTextSize(size);
            float w = p.measureText(number);
            p.setTextSize(42);
            float x = -(w+6+p.measureText("%"))/2;
            p.setTextSize(size);
            float baseline = -14 + size*0.35f;
            c.drawText(number,x,baseline,p);
            p.setTextSize(42);
            c.drawText("%",x+w+6,baseline,p);
            p.setLetterSpacing(0);
            p.setTypeface(Typeface.DEFAULT);
            p.setTextAlign(Paint.Align.CENTER);
            p.setColor(0xffe2e6eb);
            p.setTextSize(24);
            p.setTextSize(Math.min(24,24*216/p.measureText(status)));
            c.drawText(status,0,85,p);
            c.restore();
        }
    }
}