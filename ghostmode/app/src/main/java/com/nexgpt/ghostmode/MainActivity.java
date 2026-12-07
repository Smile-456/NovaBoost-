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
        LinearLayout shell=new LinearLayout(this);shell.setOrientation(1);shell.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xFF050A0D,0xFF08130F,0xFF05080D}));setContentView(shell);
        LinearLayout header=new LinearLayout(this);header.setOrientation(1);header.setPadding(dp(20),dp(18),dp(20),dp(13));shell.addView(header);
        TextView brand=txt("✦  NEXGPT",17,accent,true);header.addView(brand);
        TextView mode=txt("G H O S T   M O D E",10,TEXT,true);mode.setPadding(0,dp(2),0,dp(8));header.addView(mode);
        title=txt("HOME",23,TEXT,true);header.addView(title);
        subtitle=txt("MULTI-DEVICE GAMING COMPANION",9,MUTED,true);header.addView(subtitle);
        View line=new View(this);line.setBackgroundColor(0x553BFF70);LinearLayout.LayoutParams lineLp=new LinearLayout.LayoutParams(-1,dp(1));lineLp.topMargin=dp(12);header.addView(line,lineLp);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setClipToPadding(false);shell.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        body=new LinearLayout(this);body.setOrientation(1);body.setPadding(dp(16),dp(5),dp(16),dp(22));scroll.addView(body);
        nav=new LinearLayout(this);nav.setPadding(dp(4),dp(7),dp(4),dp(7));nav.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0xFF101A1A,0xFF080D12}));shell.addView(nav);
        String[] pages={"HOME","GAMES","PERFORMANCE","TOOLS","SETTINGS"};String[] icons={"⌂","🎮","▥","⚒","⚙"};
        for(int i=0;i<pages.length;i++){final String p=pages[i];LinearLayout item=new LinearLayout(this);item.setOrientation(1);item.setGravity(Gravity.CENTER);TextView ic=txt(icons[i],17,p.equals(page)?accent:MUTED,true);ic.setGravity(Gravity.CENTER);TextView label=txt(p,8,p.equals(page)?accent:MUTED,true);label.setGravity(Gravity.CENTER);item.addView(ic);item.addView(label);item.setPadding(0,dp(5),0,dp(4));nav.addView(item,new LinearLayout.LayoutParams(0,-2,1));item.setOnClickListener(v->showPage(p));}
    }
    private TextView txt(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setLineSpacing(dp(3),1f);return t;}
    private void heading(String s){TextView t=txt(s,10,accent,true);t.setLetterSpacing(0.12f);t.setPadding(dp(2),dp(15),0,dp(8));body.addView(t);}
    private GradientDrawable panel(){GradientDrawable d=shape(0xFF101A1B,17);d.setStroke(dp(1),0x8840C96A);return d;}
    private void card(String s){TextView t=txt(s,12,TEXT,false);t.setPadding(dp(15),dp(14),dp(15),dp(14));t.setBackground(panel());LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(10);body.addView(t,lp);}
    private void action(String s,Runnable r){TextView t=txt(s,12,0xFF071008,true);t.setGravity(17);t.setPadding(dp(12),dp(14),dp(12),dp(14));GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{accent,0xFF65E82C});d.setCornerRadius(dp(13));t.setBackground(d);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(9);body.addView(t,lp);t.setOnClickListener(v->r.run());}
    private void showPage(String p){
        page=p;body.removeAllViews();title.setText(p);subtitle.setText("NEXGPT GHOST MODE  •  MULTI-DEVICE");
        if(p.equals("HOME"))home(); else if(p.equals("GAMES"))games(); else if(p.equals("PERFORMANCE"))performance(); else if(p.equals("TOOLS"))tools(); else settings();
    }
    private void home(){
        TextView hero=txt("NEXGPT  /  GHOST MODE V2\n\nYOUR GAMING COMPANION\n\nProfiles • monitoring • device-aware tools",18,TEXT,true);hero.setGravity(Gravity.CENTER);hero.setPadding(dp(18),dp(28),dp(18),dp(28));GradientDrawable hd=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xFF10251A,0xFF09110F,0xFF101A23});hd.setCornerRadius(dp(22));hd.setStroke(dp(1),accent);hero.setBackground(hd);LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,-2);hp.bottomMargin=dp(12);body.addView(hero,hp);
        action("OPEN GAME LIBRARY  →",()->showPage("GAMES"));
        heading("DEVICE OVERVIEW");card(deviceSummary());
        heading("QUICK ACCESS");action("PERFORMANCE MONITOR",()->showPage("PERFORMANCE"));action("ADVANCED TOOLS",()->showPage("TOOLS"));
        heading("BUILT-IN SAFETY");card("No overclocking • No thermal-limit bypass • No automatic force-closing of essential apps. Readings that Android does not expose are shown as unavailable.");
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
        TextView t=txt("▣   "+name+"\n      "+saved.toUpperCase(Locale.US)+"  •  TARGET "+fps+" FPS\n      TAP TO CONFIGURE",13,TEXT,true);t.setPadding(dp(15),dp(17),dp(15),dp(17));t.setBackground(panel());LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(8);body.addView(t,lp);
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
