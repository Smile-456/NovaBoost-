package com.nexgpt.ghostmode;

import android.app.*;
import android.app.usage.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private static final int BG=0xFF080D16, PANEL=0xFF121D2A, TEXT=0xFFF2F6FA, MUTED=0xFF91A1B4;
    private int accent=0xFF9BFF3B;
    private LinearLayout root, body, nav;
    private String page="HOME", selectedPackage="";
    private final String[] known={"com.roblox.client","com.dts.freefireth","com.dts.freefiremax","com.tencent.ig","com.pubg.krmobile","com.pubg.imobile","com.supercell.brawlstars","com.mobile.legends","com.garena.game.codm","com.activision.callofduty.shooter","com.mojang.minecraftpe","com.kitkagames.fallbuddies"};
    private final String[] knownNames={"Roblox","Free Fire","Free Fire MAX","PUBG Mobile","PUBG KR","BGMI","Brawl Stars","Mobile Legends","COD Mobile","COD Mobile (Global)","Minecraft","Stumble Guys"};
    private final String[] profiles={"Battery Saver","Normal","Performance"};
    private final int[] accents={0xFF9BFF3B,0xFF00D9FF,0xFF8C7BFF,0xFFFFB547,0xFFFF5C8A};
    private TextView title, subtitle;

    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);getWindow().getDecorView().setSystemUiVisibility(0);buildShell();showPage("HOME");}
    @Override protected void onResume(){super.onResume();if(body!=null)showPage(page);}
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
    private GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private void buildShell(){
        LinearLayout shell=new LinearLayout(this);shell.setOrientation(1);shell.setBackgroundColor(BG);setContentView(shell);
        LinearLayout header=new LinearLayout(this);header.setOrientation(1);header.setPadding(dp(20),dp(18),dp(20),dp(14));shell.addView(header);
        TextView brand=txt("NEXGPT  /  GHOST MODE",12,accent,true);header.addView(brand);
        title=txt("HOME",27,TEXT,true);header.addView(title);
        subtitle=txt("ANDROID GAMING COMPANION",10,MUTED,true);header.addView(subtitle);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);shell.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        body=new LinearLayout(this);body.setOrientation(1);body.setPadding(dp(18),dp(4),dp(18),dp(24));scroll.addView(body);
        nav=new LinearLayout(this);nav.setPadding(dp(5),dp(8),dp(5),dp(8));nav.setBackgroundColor(PANEL);shell.addView(nav);
        for(String p:new String[]{"HOME","GAMES","PERFORMANCE","TOOLS","SETTINGS"}){TextView t=txt(p,9,MUTED,true);t.setGravity(17);t.setPadding(dp(5),dp(12),dp(5),dp(12));nav.addView(t,new LinearLayout.LayoutParams(0,-2,1));t.setOnClickListener(v->showPage(p));}
    }
    private TextView txt(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setLineSpacing(dp(3),1f);return t;}
    private void heading(String s){TextView t=txt(s,11,accent,true);t.setPadding(0,dp(18),0,dp(9));body.addView(t);}
    private void card(String s){TextView t=txt(s,13,TEXT,false);t.setPadding(dp(15),dp(14),dp(15),dp(14));t.setBackground(shape(PANEL,15));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(9);body.addView(t,lp);}
    private void action(String s,Runnable r){TextView t=txt(s,12,BG,true);t.setGravity(17);t.setPadding(dp(12),dp(14),dp(12),dp(14));t.setBackground(shape(accent,13));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(8);body.addView(t,lp);t.setOnClickListener(v->r.run());}
    private void showPage(String p){
        page=p;body.removeAllViews();title.setText(p);subtitle.setText("NEXGPT GHOST MODE  •  MULTI-DEVICE");
        if(p.equals("HOME"))home(); else if(p.equals("GAMES"))games(); else if(p.equals("PERFORMANCE"))performance(); else if(p.equals("TOOLS"))tools(); else settings();
    }
    private void home(){
        heading("CONTROL CENTER");card("READY FOR YOUR NEXT SESSION\nSafe profiles • device-aware readings • no fake FPS");
        heading("DEVICE SNAPSHOT");card(deviceSummary());
        heading("QUICK ACTIONS");action("OPEN GAME LIBRARY",()->showPage("GAMES"));action("REFRESH PERFORMANCE",()->showPage("PERFORMANCE"));
        heading("SAFETY");card("NEXGPT never overclocks your device, disables Android thermal protection, or force-closes essential system apps. Unsupported readings are shown as unavailable.");
    }
    private String deviceSummary(){
        ActivityManager am=(ActivityManager)getSystemService(ACTIVITY_SERVICE);ActivityManager.MemoryInfo mi=new ActivityManager.MemoryInfo();am.getMemoryInfo(mi);
        long total=mi.totalMem/1048576L,free=mi.availMem/1048576L;
        Intent b=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));String battery="N/A",temp="N/A";
        if(b!=null){int l=b.getIntExtra(BatteryManager.EXTRA_LEVEL,-1),s=b.getIntExtra(BatteryManager.EXTRA_SCALE,-1),t=b.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,-1);if(l>=0&&s>0)battery=Math.round(l*100f/s)+"%";if(t>0)temp=String.format(Locale.US,"%.1f°C",t/10f);}
        String thermal="Unavailable";if(Build.VERSION.SDK_INT>=29){int x=((PowerManager)getSystemService(POWER_SERVICE)).getCurrentThermalStatus();thermal=new String[]{"Normal","Light","Moderate","Severe","Critical","Emergency"}[Math.min(5,Math.max(0,x))];}
        return Build.MANUFACTURER+" "+Build.MODEL+"\nAndroid "+Build.VERSION.RELEASE+" (API "+Build.VERSION.SDK_INT+")\nRAM: "+(total-free)+" MB used / "+total+" MB\nBattery: "+battery+"  •  Temp: "+temp+"\nThermal: "+thermal+"\nDisplay: "+String.format(Locale.US,"%.0f Hz",getWindowManager().getDefaultDisplay().getRefreshRate())+"\nNetwork: "+networkType();
    }
    private String networkType(){ConnectivityManager cm=(ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);Network n=cm.getActiveNetwork();if(n==null)return "Offline";NetworkCapabilities c=cm.getNetworkCapabilities(n);if(c==null)return "Unknown";if(c.hasTransport(NetworkCapabilities.TRANSPORT_WIFI))return "Wi-Fi";if(c.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR))return "Mobile data";return "Connected";}
    private void performance(){
        heading("LIVE DEVICE READINGS");card(deviceSummary());
        heading("METRIC AVAILABILITY");card("RAM: Available\nBattery level & temperature: Available when Android reports them\nThermal status: Android 10+ when supported\nRefresh rate: Current display mode\nCPU/GPU load: Not exposed consistently on all phones\nGame FPS: Not available to ordinary apps across all games\nPing: Not measured yet — connection type is not ping.");
        action("REFRESH READINGS",()->showPage("PERFORMANCE"));
        heading("THERMAL PROTECTION");card("If your phone reports elevated thermal status, pause demanding play and let it cool naturally. Android's built-in thermal limits remain enabled.");
    }
    private void games(){
        heading("YOUR GAME LIBRARY");action("SCAN INSTALLED GAMES",()->showPage("GAMES"));
        PackageManager pm=getPackageManager();int count=0;
        for(int i=0;i<known.length;i++){String pkg=known[i];try{ApplicationInfo ai=pm.getApplicationInfo(pkg,0);String name=pm.getApplicationLabel(ai).toString();gameCard(name,pkg);count++;}catch(Exception ignored){}}
        if(count==0)card("No supported games from the starter list were found. More games can be added in a future update.");
        heading("GAME PROFILES");card("Profiles are saved separately for each selected game. They are preference presets; they do not secretly change GPU clocks or unsupported system settings.");
    }
    private void gameCard(String name,String pkg){
        String saved=getPreferences(0).getString("profile_"+pkg,"Normal");
        int fps=getPreferences(0).getInt("fps_"+pkg,60);
        TextView t=txt(name+"\n"+pkg+"\nMODE: "+saved+"  •  TARGET: "+fps+" FPS\nTAP TO CONFIGURE",13,TEXT,true);t.setPadding(dp(14),dp(13),dp(14),dp(13));t.setBackground(shape(PANEL,14));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(8);body.addView(t,lp);
        t.setOnClickListener(v->{selectedPackage=pkg;gameOptions(name,pkg);});
    }
    private void gameOptions(String name,String pkg){
        body.removeAllViews();heading(name.toUpperCase(Locale.US));
        String current=getPreferences(0).getString("profile_"+pkg,"Normal");
        int target=getPreferences(0).getInt("fps_"+pkg,60);
        card("GAME MODE: "+current+"\\nTARGET FPS: "+target+"\\nThese are saved preferences for this game. Android/game support determines the actual performance and frame rate.");
        heading("CHOOSE GAME MODE");
        action("🔋 BATTERY SAVER",()->saveGameMode(name,pkg,"Battery Saver"));
        action("⚖️ NORMAL",()->saveGameMode(name,pkg,"Normal"));
        action("⚡ PERFORMANCE",()->saveGameMode(name,pkg,"Performance"));
        heading("TARGET FPS PREFERENCE");
        float refresh=getWindowManager().getDefaultDisplay().getRefreshRate();
        int[] options=refresh>=115?new int[]{30,40,45,60,90,120}:refresh>=85?new int[]{30,40,45,60,90}:new int[]{30,40,45,60};
        for(int fps:options){final int chosen=fps;action((target==fps?"✓ ":"")+"SET "+fps+" FPS",()->{getPreferences(0).edit().putInt("fps_"+pkg,chosen).apply();gameOptions(name,pkg);});}
        card("FPS NOTE: Target FPS is a preference/reminder only. This app cannot force a game's frame rate. The game, device, display refresh rate and Android decide the actual FPS. Options above are limited by the phone's reported display refresh rate.");
        action("⚡ SAVE PROFILE + LAUNCH GAME",()->{Intent launch=getPackageManager().getLaunchIntentForPackage(pkg);if(launch!=null)startActivity(launch);else Toast.makeText(this,"Game launch shortcut unavailable",Toast.LENGTH_SHORT).show();});
        action("BACK TO GAMES",()->showPage("GAMES"));
    }
    private void saveGameMode(String name,String pkg,String mode){
        getPreferences(0).edit().putString("profile_"+pkg,mode).apply();
        gameOptions(name,pkg);
    }
    private void tools(){
        heading("ANDROID TOOLS");action("SHIZUKU — OPEN / INSTALL CHECK",()->openAppOrStore("moe.shizuku.privileged.api"));
        card("Shizuku integration status: app presence can be checked here. Privileged actions require the official Shizuku service to be started and explicit permission. No hidden commands are run.");
        action("BREVENT — OPEN / INSTALL CHECK",()->openAppOrStore("me.piebridge.brevent"));
        action("APP PERMISSION SETTINGS",()->startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+getPackageName()))));
        action("USAGE ACCESS SETTINGS",()->startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));
        action("BACKGROUND / BATTERY SETTINGS",()->startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)));
        action("OVERLAY PERMISSION",()->{if(Build.VERSION.SDK_INT>=23)startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));});
        heading("BACKGROUND APP MANAGEMENT");card("NEXGPT opens Android's own settings so you choose which apps to restrict. It does not kill apps automatically or interfere with critical services.");
    }
    private void openAppOrStore(String pkg){Intent i=getPackageManager().getLaunchIntentForPackage(pkg);if(i!=null)startActivity(i);else{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("market://details?id="+pkg)));}catch(Exception e){Toast.makeText(this,"App not installed. Install it from its official source.",Toast.LENGTH_LONG).show();}}}
    private void settings(){
        heading("APPEARANCE");card("Dark navy interface • neon accent • compact mobile layout");
        for(int i=0;i<accents.length;i++){final int c=accents[i];action("USE ACCENT "+new String[]{"NEON GREEN","CYAN","VIOLET","AMBER","PINK"}[i],()->{accent=c;getPreferences(0).edit().putInt("accent",c).apply();showPage("SETTINGS");});}
        heading("DASHBOARD");action("SHOW HOME DASHBOARD",()->showPage("HOME"));
        heading("ABOUT");card("NEXGPT GHOST MODE V2 • Multi-device Android companion\nVersion 2.0 foundation\nSome advanced features require Android permissions or additional implementation. Device support varies.");
    }
    @Override protected void onStart(){super.onStart();accent=getPreferences(0).getInt("accent",accent);}
}
