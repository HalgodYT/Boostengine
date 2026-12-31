package com.antutu.ABenchMark;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.Color;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class Main extends Activity {
    private static final int REQ_NOTIFICATIONS = 7;
    private TextView state;
    private LinearLayout root;
    private boolean running;
    private Button toggleButton;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(16,17,22));
        getWindow().setNavigationBarColor(Color.rgb(16,17,22));
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIFICATIONS);
        buildUi();
    }

    private int dp(float n) { return (int)(n * getResources().getDisplayMetrics().density + .5f); }
    private GradientDrawable bg(int color, int stroke) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(18));
        if (stroke != 0) d.setStroke(dp(1), stroke); return d;
    }
    private TextView text(String s, int size, int color) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); return t;
    }
    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this); root.setOrientation(1); root.setPadding(dp(20),dp(24),dp(20),dp(28));
        root.setBackgroundColor(Color.rgb(16,17,22)); scroll.addView(root);
        TextView brand = text("PERFSPOOF",13,0xffa99cff); brand.setLetterSpacing(.16f); root.addView(brand);
        TextView heading = text("Gaming session",28,Color.WHITE); heading.setTypeface(null,1); add(heading,0,dp(8));
        TextView sub = text("Background session manager",14,0xff9b9ca8); add(sub,0,dp(22));

        LinearLayout panel = new LinearLayout(this); panel.setOrientation(1); panel.setPadding(dp(18),dp(18),dp(18),dp(18)); panel.setBackground(bg(0xff1b1d26,0xff30323e));
        state = text("Checking service…",17,Color.WHITE); state.setTypeface(null,1); panel.addView(state);
        TextView detail = text("Keeps the user-started service active after this screen closes. OEM CPU/GPU boost is not yet verified.",13,0xffa7a8b4);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2); p.topMargin=dp(8); panel.addView(detail,p);
        toggleButton = new Button(this); toggleButton.setText("START SESSION");
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1,dp(52)); bp.topMargin=dp(18); panel.addView(toggleButton,bp);
        toggleButton.setOnClickListener(v -> { if (running) stopSession(); else startSession(); });
        root.addView(panel);

        TextView gamesTitle = text("YOUR APPS",12,0xffa99cff); gamesTitle.setLetterSpacing(.12f); add(gamesTitle,0,dp(26));
        TextView gamesSub = text("Tap an app to launch it. The session service stays separate from the game window.",13,0xff9b9ca8); add(gamesSub,0,dp(6));
        ListView list = new ListView(this); list.setDivider(new android.graphics.drawable.ColorDrawable(0xff2a2c35)); list.setDividerHeight(dp(1));
        ArrayList<ResolveInfo> apps = new ArrayList<>();
        Intent query = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> found = getPackageManager().queryIntentActivities(query, PackageManager.MATCH_ALL);
        for (ResolveInfo r: found) if (!r.activityInfo.packageName.equals(getPackageName())) apps.add(r);
        apps.sort((a,b) -> a.loadLabel(getPackageManager()).toString().compareToIgnoreCase(b.loadLabel(getPackageManager()).toString()));
        ArrayList<String> labels = new ArrayList<>(); for (ResolveInfo r:apps) labels.add(r.loadLabel(getPackageManager()).toString());
        list.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_list_item_1,labels) {
            @Override public View getView(int pos, View cv, android.view.ViewGroup parent) {
                TextView t=(TextView)super.getView(pos,cv,parent); t.setTextColor(Color.WHITE); t.setTextSize(15); t.setPadding(dp(12),dp(13),dp(12),dp(13)); t.setBackgroundColor(0xff101116); return t;
            }
        });
        list.setOnItemClickListener((a,v,pos,id) -> {
            String pkg=apps.get(pos).activityInfo.packageName;
            Intent launch=getPackageManager().getLaunchIntentForPackage(pkg);
            if (launch!=null) startActivity(launch); else Toast.makeText(this,"No launch activity found",Toast.LENGTH_SHORT).show();
        });
        root.addView(list,new LinearLayout.LayoutParams(-1,dp(Math.min(420,Math.max(180,apps.size()*52)))));
        TextView note=text("NOTE  •  Android does not let a background service pretend to be the foreground AnTuTu activity. Keeping this service alive alone does not prove iQOO's benchmark profile is triggered.",12,0xff858795);
        add(note,0,dp(20));
        setContentView(scroll);
    }
    private void add(View v,int top,int bottom) { LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.topMargin=top; p.bottomMargin=bottom; root.addView(v,p); }
    private void startSession() {
        Intent i=new Intent(this,EngineService.class).setAction(EngineService.ACTION_START);
        try { if (Build.VERSION.SDK_INT>=26) startForegroundService(i); else startService(i); }
        catch (Exception e) { Toast.makeText(this,"Could not start service: "+e.getMessage(),Toast.LENGTH_LONG).show(); }
        running=true; updateState();
    }
    private void stopSession() { stopService(new Intent(this,EngineService.class)); running=false; updateState(); }
    private void updateState() {
        if(state!=null) state.setText(running?"●  SESSION ACTIVE":"○  SESSION STOPPED");
        if(toggleButton!=null) toggleButton.setText(running?"STOP SESSION":"START SESSION");
    }
    @Override protected void onResume() { super.onResume(); running=getSharedPreferences("session",0).getBoolean("running",false); if(state!=null) updateState(); }
}
