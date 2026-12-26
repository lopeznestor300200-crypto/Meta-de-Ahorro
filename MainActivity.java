package com.samirstudio.reto365;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.SharedPreferences;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import java.text.NumberFormat;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int GREEN = Color.rgb(22, 131, 74);
    private static final int DARK = Color.rgb(20, 83, 45);
    private static final int PALE = Color.rgb(240, 246, 241);
    private final boolean[] selected = new boolean[366];
    private final Button[] numberButtons = new Button[366];
    private SharedPreferences prefs;
    private TextView countText, pendingText, percentText, totalText;
    private ProgressBar progress;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("reto365", MODE_PRIVATE);
        for (int i = 1; i <= 365; i++) selected[i] = prefs.getBoolean("n" + i, false);
        buildScreen();
        refresh();
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(radius); return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    private void buildScreen() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(14), dp(18), dp(14), dp(18));
        page.setBackgroundColor(Color.rgb(244,247,244));

        TextView title = text("💰 Mi Reto de Ahorro 365", 23, DARK, true);
        title.setGravity(Gravity.CENTER);
        page.addView(title, new LinearLayout.LayoutParams(-1, -2));
        TextView subtitle = text("Marca cada cantidad que ahorres en lempiras.", 14, Color.DKGRAY, false);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1,-2); sp.bottomMargin=dp(14);
        page.addView(subtitle, sp);

        LinearLayout stats = new LinearLayout(this);
        stats.setPadding(dp(12),dp(10),dp(12),dp(10));
        stats.setBackground(rounded(Color.WHITE, dp(14)));
        countText = text("",16,DARK,true); pendingText = text("",16,DARK,true);
        stats.addView(countText,new LinearLayout.LayoutParams(0,-2,1));
        stats.addView(pendingText,new LinearLayout.LayoutParams(0,-2,1));
        page.addView(stats);
        progress = new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        progress.setMax(365);
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(-1,dp(9)); pp.topMargin=dp(10); pp.bottomMargin=dp(3);
        page.addView(progress,pp);
        percentText = text("0% completado",13,Color.DKGRAY,false);
        page.addView(percentText);

        ScrollView scroll = new ScrollView(this);
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(7);
        grid.setPadding(dp(3),dp(8),dp(3),dp(8));
        for(int n=1;n<=365;n++) {
            final int number=n;
            Button b = new Button(this);
            numberButtons[n]=b;
            b.setText(String.valueOf(n));
            b.setTextSize(12);
            b.setPadding(0,0,0,0);
            b.setMinHeight(dp(42)); b.setMinimumHeight(dp(42));
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width=0; lp.height=dp(44); lp.columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f);
            lp.setMargins(dp(2),dp(2),dp(2),dp(2));
            grid.addView(b,lp);
            b.setOnClickListener(v -> {
                selected[number]=!selected[number];
                prefs.edit().putBoolean("n"+number,selected[number]).apply();
                refresh();
            });
        }
        scroll.addView(grid);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(-1,0,1f);
        scrollParams.topMargin=dp(8); scrollParams.bottomMargin=dp(8);
        page.addView(scroll,scrollParams);

        LinearLayout totalBox = new LinearLayout(this);
        totalBox.setOrientation(LinearLayout.VERTICAL);
        totalBox.setGravity(Gravity.CENTER);
        totalBox.setPadding(dp(12),dp(12),dp(12),dp(12));
        totalBox.setBackground(rounded(PALE,dp(15)));
        totalBox.addView(text("TOTAL AHORRADO",13,Color.DKGRAY,true));
        totalText = text("L 0.00",28,GREEN,true);
        totalBox.addView(totalText);
        totalBox.addView(text("Meta completa: L 66,795.00",13,Color.DKGRAY,false));
        page.addView(totalBox);

        Button reset = new Button(this);
        reset.setText("Reiniciar reto");
        reset.setTextColor(Color.rgb(160,40,40));
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1,-2); rp.topMargin=dp(5);
        page.addView(reset,rp);
        reset.setOnClickListener(v -> new android.app.AlertDialog.Builder(this)
            .setTitle("Reiniciar reto")
            .setMessage("¿Seguro que quieres borrar todo tu progreso?")
            .setNegativeButton("Cancelar",null)
            .setPositiveButton("Sí, reiniciar",(d,w)->{
                prefs.edit().clear().apply();
                for(int i=1;i<=365;i++) selected[i]=false;
                refresh();
            }).show());

        setContentView(page);
    }

    private void refresh() {
        int count=0, sum=0;
        for(int i=1;i<=365;i++) {
            if(selected[i]) { count++; sum+=i; }
            Button b=numberButtons[i];
            if(b!=null) {
                b.setText(selected[i] ? "✓ " + i : String.valueOf(i));
                b.setTextColor(selected[i] ? Color.WHITE : Color.rgb(35,50,40));
                b.setBackground(rounded(selected[i] ? GREEN : Color.rgb(238,242,238),dp(8)));
            }
        }
        countText.setText("Marcados: "+count+"/365");
        pendingText.setText("Pendientes: "+(365-count));
        progress.setProgress(count);
        percentText.setText(String.format(Locale.getDefault(),"%.1f%% completado",count*100.0/365));
        NumberFormat nf=NumberFormat.getNumberInstance(Locale.US);
        nf.setMinimumFractionDigits(2); nf.setMaximumFractionDigits(2);
        totalText.setText("L "+nf.format(sum));
    }

    private int dp(int v) { return (int)(v*getResources().getDisplayMetrics().density+0.5f); }
}
