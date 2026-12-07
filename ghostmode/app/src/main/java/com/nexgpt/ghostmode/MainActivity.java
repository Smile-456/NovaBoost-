package com.nexgpt.ghostmode;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class MainActivity extends Activity {
    private static final int BG=0xFF080D12, PANEL=0xFF111B23, GREEN=0xFF9BFF3B, MUTED=0xFF91A3AE;
    private static final String[] GAMES={"com.roblox.client","com.dts.freefireth","com.dts.freefiremax","com.tencent.ig","com.pubg.krmobile","com.supercell.brawlstars","com.mobile.legends","com.garena.game.codm","com.activision.callofduty.shooter","com.mojang.minecraftpe","com.kitkagames.fallbuddies"};
    private LinearLayout root; private TextView stats, recent, profile;

    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);build();refresh();}
    @Override protected void onResume(){super.onResume();if(root!=null)refresh();}

    private void build(){
        ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(BG);
        root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(18),dp(22),dp(18),dp(28));scroll.addView(root);setContentView(scroll);
        addText("NEXGPT",14,GREEN,true);addText("GHOST MODE",30,Color.WHITE,true);addText("GAMING COMPANION  /  REDMI EDITION",10,MUTED,true);
        section("SYSTEM OVERVIEW");stats=addCard("Loading device readings…");
        section("GAME DETECTION");recent=addCard("No recent game checked yet.");
        button("CHECK RECENT GAME",v->checkGame());
        button("GRANT USAGE ACCESS",v->startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));
        section("GAME PROFILES");profile=addCard("Selected profile: Balanced");
        button("BALANCED",v->setProfile("Balanced"));button("SMOOTH",v->setProfile("Smooth"));button("BATTERY SAVER",v->setProfile("Battery Saver"));
        addText("Profiles are saved in this app; they do not force refresh rates or change hidden system settings.",11,MUTED,false);
        section("SUPPORTED GAMES");String[] labels={"Roblox","Free Fire","Free Fire MAX","PUBG Mobile","PUBG KR","Brawl Stars","Mobile Legends","Call of Duty Mobile","Call of Duty Mobile (alt)","Minecraft","Stumble Guys"};
        for(int i=0;i<GAMES.length;i++){final String p=GAMES[i];boolean installed=installed(p);addCard((installed?"●  ":"○  ")+labels[i]+(installed?"  ·  INSTALLED":"  ·  NOT FOUND"));}
        section("ABOUT");addCard("Version 1.0\nNo fake FPS or ping, no force-closing apps, no overclocking, and no thermal-limit bypass.");
    }
    private void refresh(){
        ActivityManager am=(ActivityManager)getSystemService(ACTIVITY_SERVICE);ActivityManager.MemoryInfo m=new ActivityManager.MemoryInfo();am.getMemoryInfo(m);
        long total=m.totalMem/1048576L,free=m.availMem/1048576L;
        Intent b=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));String bat="N/A",temp="N/A";
        if(b!=null){int level=b.getIntExtra(BatteryManager.EXTRA_LEVEL,-1),scale=b.getIntExtra(BatteryManager.EXTRA_SCALE,-1),t=b.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,-1);if(level>=0&&scale>0)bat=Math.round(level*100f/scale)+"%";if(t>0)temp=String.format(java.util.Locale.US,"%.1f°C",t/10f);}
        String thermal="Not available";if(Build.VERSION.SDK_INT>=29){int s=((PowerManager)getSystemService(POWER_SERVICE)).getCurrentThermalStatus();thermal=s==0?"Normal":s==1?"Light":s==2?"Moderate":s==3?"Severe":s==4?"Critical":s==5?"Emergency":"Unknown";}
        stats.setText("DEVICE   "+Build.MANUFACTURER+" "+Build.MODEL+"\nANDROID   "+Build.VERSION.RELEASE+"\nRAM USED   "+(total-free)+" / "+total+" MB\nRAM AVAILABLE   "+free+" MB\nBATTERY   "+bat+"\nBATTERY TEMP   "+temp+"\nTHERMAL STATUS   "+thermal+"\nNETWORK   "+network());
        profile.setText("Selected profile: "+getPreferences(0).getString("profile","Balanced"));
    }
    private String network(){ConnectivityManager cm=(ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);Network n=cm.getActiveNetwork();if(n==null)return "Offline";NetworkCapabilities c=cm.getNetworkCapabilities(n);if(c==null)return "Unknown";if(c.hasTransport(NetworkCapabilities.TRANSPORT_WIFI))return "Wi-Fi";if(c.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR))return "Mobile data";return "Connected";}
    private void checkGame(){
        if(!usageAllowed()){recent.setText("Enable Usage Access for NEXGPT, then return and check again.");return;}
        long now=System.currentTimeMillis();UsageStatsManager u=(UsageStatsManager)getSystemService(USAGE_STATS_SERVICE);
        Map<String,UsageStats> map=u.queryAndAggregateUsageStats(now-86400000L,now);List<UsageStats> found=new ArrayList<>();
        for(String p:GAMES){UsageStats s=map.get(p);if(s!=null&&s.getLastTimeUsed()>0)found.add(s);}
        if(found.isEmpty()){recent.setText("No supported game activity found in the last 24 hours.");return;}
        Collections.sort(found,(a,c)->Long.compare(c.getLastTimeUsed(),a.getLastTimeUsed()));UsageStats s=found.get(0);
        recent.setText("MOST RECENT  "+label(s.getPackageName())+"\nLAST USED  "+Math.max(0,(now-s.getLastTimeUsed())/60000L)+" min ago\nPACKAGE  "+s.getPackageName()+"\n\nManual recent-usage check only; not continuous background detection.");
    }
    private boolean usageAllowed(){try{UsageStatsManager u=(UsageStatsManager)getSystemService(USAGE_STATS_SERVICE);List<UsageStats> l=u.queryUsageStats(UsageStatsManager.INTERVAL_DAILY,System.currentTimeMillis()-3600000L,System.currentTimeMillis());return l!=null&&!l.isEmpty();}catch(Exception e){return false;}}
    private String label(String p){try{ApplicationInfo a=getPackageManager().getApplicationInfo(p,0);return getPackageManager().getApplicationLabel(a).toString();}catch(Exception e){return p;}}
    private boolean installed(String p){try{getPackageManager().getApplicationInfo(p,0);return true;}catch(Exception e){return false;}}
    private void setProfile(String p){getPreferences(0).edit().putString("profile",p).apply();profile.setText("Selected profile: "+p);}
    private void section(String s){TextView t=addText(s,11,GREEN,true);t.setPadding(0,dp(17),0,dp(8));}
    private TextView addCard(String s){TextView t=makeText(s,13,Color.WHITE,false);LinearLayout box=new LinearLayout(this);box.setPadding(dp(14),dp(13),dp(14),dp(13));box.addView(t);GradientDrawable d=new GradientDrawable();d.setColor(PANEL);d.setCornerRadius(dp(14));box.setBackground(d);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(8);root.addView(box,lp);return t;}
    private TextView addText(String s,int z,int c,boolean bold){TextView t=makeText(s,z,c,bold);root.addView(t);return t;}
    private TextView makeText(String s,int z,int c,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setLineSpacing(dp(3),1f);return t;}
    private void button(String s,View.OnClickListener l){Button b=new Button(this);b.setText(s);b.setTextColor(BG);b.setTextSize(12);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(GREEN));b.setOnClickListener(l);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(48));p.bottomMargin=dp(7);root.addView(b,p);}
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
}