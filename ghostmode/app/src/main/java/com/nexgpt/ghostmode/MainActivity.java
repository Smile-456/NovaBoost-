package com.nexgpt.ghostmode;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.*;
import android.os.*;
import android.os.storage.StorageManager;
import android.os.StatFs;
import android.provider.Settings;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private static final int BG=0xFF070711, PANEL=0xFF121225, PANEL2=0xFF191932, TEXT=0xFFF5F4FF, MUTED=0xFF9D9BB8;
    private int accent=0xFF9C5CFF, accent2=0xFF45F5A5;
    private LinearLayout body, nav;
    private String page="HOME";
    private final String[] pages={"HOME","GAMES","PERFORMANCE","TOOLS","SETTINGS"};
    private final String[] icons={"⌂","▣","⌁","⚒","⚙"};
    private final String[] known={"com.roblox.client","com.dts.freefireth","com.dts.freefiremax","com.tencent.ig","com.pubg.krmobile","com.pubg.imobile","com.supercell.brawlstars","com.mobile.legends","com.garena.game.codm","com.activision.callofduty.shooter","com.mojang.minecraftpe","com.kitkagames.fallbuddies"};
    private final String[] knownNames={"Roblox","Free Fire","Free Fire MAX","PUBG Mobile","PUBG KR","BGMI","Brawl Stars","Mobile Legends","COD Mobile","COD Mobile Global","Minecraft","Stumble Guys"};
    private String selectedPackage="";
    private String selectedName="";
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);accent=getPreferences(0).getInt("accent",accent);buildShell();showPage("HOME");}
    @Override protected void onResume(){super.onResume();if(body!=null)showPage(page);}
    private GradientDrawable bg(int color,int radius,int stroke){GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{color,0xFF0B0B19});d.setCornerRadius(dp(radius));if(stroke!=0)d.setStroke(dp(1),stroke);return d;}
    private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setLineSpacing(dp(3),1f);return t;}
    private void buildShell(){
        LinearLayout shell=new LinearLayout(this);shell.setOrientation(1);shell.setBackgroundColor(BG);setContentView(shell);
        LinearLayout header=new LinearLayout(this);header.setOrientation(1);header.setPadding(dp(19),dp(14),dp(19),dp(12));shell.addView(header);
        LinearLayout brandRow=new LinearLayout(this);brandRow.setGravity(Gravity.CENTER_VERTICAL);header.addView(brandRow);
        TextView brand=text("NEXGPT",22,0xFFB78BFF,true);brand.setTypeface(Typeface.create("sans-serif-black",Typeface.BOLD_ITALIC));brandRow.addView(brand);
        TextView badge=text("  GHOST MODE  V2",10,accent2,true);badge.setGravity(Gravity.CENTER);brandRow.addView(badge);
        View spacer=new View(this);brandRow.addView(spacer,new LinearLayout.LayoutParams(0,1,1));
        TextView gear=text("⚙",23,TEXT,true);brandRow.addView(gear);gear.setOnClickListener(v->showPage("SETTINGS"));
        TextView tagline=text("BOOST  •  PLAY  •  PERFORM",9,MUTED,true);tagline.setPadding(0,dp(3),0,dp(7));header.addView(tagline);
        View line=new View(this);line.setBackgroundColor(0x664F2C85);header.addView(line,new LinearLayout.LayoutParams(-1,dp(1)));
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setClipToPadding(false);shell.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        body=new LinearLayout(this);body.setOrientation(1);body.setPadding(dp(15),dp(13),dp(15),dp(20));scroll.addView(body);
        nav=new LinearLayout(this);nav.setPadding(dp(5),dp(8),dp(5),dp(8));nav.setBackground(bg(0xFF111126,20,0xFF39235F));shell.addView(nav);
        for(int i=0;i<pages.length;i++){final String p=pages[i];LinearLayout item=new LinearLayout(this);item.setOrientation(1);item.setGravity(Gravity.CENTER);TextView ic=text(icons[i],21,p.equals(page)?accent: MUTED,true);ic.setGravity(Gravity.CENTER);TextView label=text(p,8,p.equals(page)?TEXT:MUTED,true);label.setGravity(Gravity.CENTER);item.addView(ic);item.addView(label);nav.addView(item,new LinearLayout.LayoutParams(0,-2,1));item.setOnClickListener(v->showPage(p));}
    }
    private void heading(String s){TextView t=text(s,11,accent2,true);t.setLetterSpacing(.1f);t.setPadding(dp(3),dp(15),0,dp(8));body.addView(t);}
    private void card(String title,String desc,String icon){
        LinearLayout c=new LinearLayout(this);c.setGravity(Gravity.CENTER_VERTICAL);c.setPadding(dp(14),dp(13),dp(14),dp(13));c.setBackground(bg(PANEL,17,0x553F3473));
        TextView ic=text(icon,22,accent,true);ic.setGravity(Gravity.CENTER);c.addView(ic,new LinearLayout.LayoutParams(dp(38),dp(42)));
        LinearLayout words=new LinearLayout(this);words.setOrientation(1);words.setPadding(dp(10),0,0,0);c.addView(words,new LinearLayout.LayoutParams(0,-2,1));
        words.addView(text(title,13,TEXT,true));TextView sub=text(desc,10,MUTED,false);sub.setPadding(0,dp(3),0,0);words.addView(sub);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(9);body.addView(c,lp);
    }
    private void button(String label,String icon,Runnable r){
        TextView b=text(icon+"   "+label,12,TEXT,true);b.setGravity(Gravity.CENTER_VERTICAL);b.setPadding(dp(15),dp(14),dp(12),dp(14));b.setBackground(bg(PANEL2,14,0x665A3C91));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(8);body.addView(b,lp);b.setOnClickListener(v->r.run());
    }
    private void primary(String label,Runnable r){
        TextView b=text("⚡  "+label,13,0xFF07110D,true);b.setGravity(Gravity.CENTER);b.setPadding(dp(12),dp(15),dp(12),dp(15));
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{accent2,0xFF9CFF68});d.setCornerRadius(dp(15));b.setBackground(d);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(9);body.addView(b,lp);b.setOnClickListener(v->r.run());
    }
    private void showPage(String p){page=p;body.removeAllViews();if("HOME".equals(p))home();else if("GAMES".equals(p))games();else if("PERFORMANCE".equals(p))performance();else if("TOOLS".equals(p))tools();else settings();buildNavState();}
    private void buildNavState(){for(int i=0;i<nav.getChildCount();i++){LinearLayout item=(LinearLayout)nav.getChildAt(i);TextView ic=(TextView)item.getChildAt(0),label=(TextView)item.getChildAt(1);boolean active=pages[i].equals(page);ic.setTextColor(active?accent: MUTED);label.setTextColor(active?TEXT:MUTED);}}
    private String deviceSummary(){
        ActivityManager am=(ActivityManager)getSystemService(ACTIVITY_SERVICE);ActivityManager.MemoryInfo mi=new ActivityManager.MemoryInfo();am.getMemoryInfo(mi);
        long total=mi.totalMem/1048576L,used=(mi.totalMem-mi.availMem)/1048576L;
        Intent b=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));String battery="N/A",temp="N/A";
        if(b!=null){int l=b.getIntExtra(BatteryManager.EXTRA_LEVEL,-1),s=b.getIntExtra(BatteryManager.EXTRA_SCALE,-1),t=b.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,-1);if(l>=0&&s>0)battery=Math.round(l*100f/s)+"%";if(t>0)temp=String.format(Locale.US,"%.1f°C",t/10f);}
        String thermal="Not exposed";if(Build.VERSION.SDK_INT>=29){int x=((PowerManager)getSystemService(POWER_SERVICE)).getCurrentThermalStatus();String[] states={"Normal","Light","Moderate","Severe","Critical","Emergency"};thermal=states[Math.min(5,Math.max(0,x))];}
        return Build.MANUFACTURER+" "+Build.MODEL+"\nAndroid "+Build.VERSION.RELEASE+" • API "+Build.VERSION.SDK_INT+"\nRAM: "+used+" / "+total+" MB used\nBattery: "+battery+" • Battery temp: "+temp+"\nThermal status: "+thermal+"\nDisplay refresh: "+String.format(Locale.US,"%.0f Hz",getWindowManager().getDefaultDisplay().getRefreshRate())+"\nNetwork: "+networkType();
    }
    private String networkType(){ConnectivityManager cm=(ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);Network n=cm.getActiveNetwork();if(n==null)return "Offline";NetworkCapabilities c=cm.getNetworkCapabilities(n);if(c==null)return "Unknown";if(c.hasTransport(NetworkCapabilities.TRANSPORT_WIFI))return "Wi-Fi";if(c.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR))return "Mobile data";return "Connected";}
    private String storageSummary(){try{StatFs s=new StatFs(getFilesDir().getAbsolutePath());long total=s.getTotalBytes()/1073741824L,free=s.getAvailableBytes()/1073741824L;return free+" GB free of "+total+" GB (storage volume available to app)";}catch(Exception e){return "Storage details unavailable";}}
    private void home(){
        LinearLayout hero=new LinearLayout(this);hero.setOrientation(1);hero.setGravity(Gravity.CENTER);hero.setPadding(dp(18),dp(22),dp(18),dp(20));hero.setBackground(bg(0xFF17102B,23,0xFF8C55F7));
        TextView name=text("GHOST MODE",24,TEXT,true);name.setTypeface(Typeface.create("sans-serif-black",Typeface.BOLD));hero.addView(name);
        TextView v=text("YOUR GAMING CONTROL CENTER",9,accent2,true);v.setPadding(0,dp(5),0,dp(15));hero.addView(v);
        TextView orb=text("◉",55,accent,true);hero.addView(orb);
        TextView note=text("READY WHEN YOU ARE",10,MUTED,true);note.setPadding(0,dp(7),0,0);hero.addView(note);
        LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,-2);hp.bottomMargin=dp(12);body.addView(hero,hp);
        primary("OPEN GAME LIBRARY",()->showPage("GAMES"));
        heading("DEVICE SNAPSHOT");card("Device overview",deviceSummary(),"▣");card("Storage",storageSummary(),"▤");
        heading("QUICK ACTIONS");button("Refresh device readings","↻",()->showPage("HOME"));button("Battery saver settings","♧",()->openSettings(Settings.ACTION_BATTERY_SAVER_SETTINGS));button("Display settings","▧",()->openSettings(Settings.ACTION_DISPLAY_SETTINGS));
        heading("SAFETY STATUS");card("Safe by design","No overclocking, thermal-limit bypass, fake FPS readings, or automatic force-closing of essential apps.","✓");
    }
    private void games(){
        heading("GAME LIBRARY");
        EditText search=new EditText(this);search.setSingleLine(true);search.setTextColor(TEXT);search.setHintTextColor(MUTED);search.setHint("Search supported games…");search.setPadding(dp(14),dp(10),dp(14),dp(10));search.setBackground(bg(PANEL,13,0x664F347A));body.addView(search,new LinearLayout.LayoutParams(-1,dp(48)));
        LinearLayout list=new LinearLayout(this);list.setOrientation(1);body.addView(list);
        Runnable render=()->{list.removeAllViews();String q=search.getText().toString().toLowerCase(Locale.US);int found=0;for(int i=0;i<known.length;i++){final String pkg=known[i],fallback=knownNames[i];try{ApplicationInfo ai=getPackageManager().getApplicationInfo(pkg,0);String actual=getPackageManager().getApplicationLabel(ai).toString();if(!actual.toLowerCase(Locale.US).contains(q)&&!fallback.toLowerCase(Locale.US).contains(q))continue;gameTile(list,actual,pkg);found++;}catch(Exception ignored){}}if(found==0){TextView empty=text("No matching supported games found.\nOnly games from the built-in list are scanned in this version.",11,MUTED,false);empty.setPadding(dp(12),dp(18),dp(12),dp(18));list.addView(empty);}};
        search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){render.run();}public void afterTextChanged(android.text.Editable e){}});
        render.run();primary("RESCAN INSTALLED GAMES",()->showPage("GAMES"));
        heading("GAME PROFILE FEATURES");card("Per-game mode","Save Battery Saver, Normal, or Performance for each supported game.","◈");card("FPS target preference","Choose a target reminder from the display refresh rates supported by your device. This does not force game FPS.","⌁");card("Favorites","Pin games to your favorites list for quick access.","★");
    }
    private void gameTile(LinearLayout parent,String name,String pkg){
        String mode=getPreferences(0).getString("profile_"+pkg,"Normal");int fps=getPreferences(0).getInt("fps_"+pkg,60);boolean fav=getPreferences(0).getBoolean("fav_"+pkg,false);
        LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(13),dp(13),dp(12),dp(13));row.setBackground(bg(PANEL,15,0x554C367A));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(8);parent.addView(row,lp);
        TextView icon=text("▣",24,accent,true);row.addView(icon,new LinearLayout.LayoutParams(dp(35),-2));
        LinearLayout details=new LinearLayout(this);details.setOrientation(1);details.setPadding(dp(8),0,0,0);row.addView(details,new LinearLayout.LayoutParams(0,-2,1));details.addView(text(name,13,TEXT,true));details.addView(text(mode+" • Target "+fps+" FPS",10,MUTED,false));
        TextView star=text(fav?"★":"☆",22,fav?0xFFFFD45B:MUTED,true);row.addView(star);star.setOnClickListener(v->{getPreferences(0).edit().putBoolean("fav_"+pkg,!fav).apply();showPage("GAMES");});
        row.setOnClickListener(v->{selectedPackage=pkg;selectedName=name;gameOptions();});
    }
    private void gameOptions(){
        body.removeAllViews();heading(selectedName.toUpperCase(Locale.US));String mode=getPreferences(0).getString("profile_"+selectedPackage,"Normal");int target=getPreferences(0).getInt("fps_"+selectedPackage,60);
        card("CURRENT PROFILE",mode+" • Target "+target+" FPS","◈");
        heading("PERFORMANCE PROFILE");button("Battery Saver","♧",()->saveMode("Battery Saver"));button("Normal","◉",()->saveMode("Normal"));button("Performance","⚡",()->saveMode("Performance"));
        heading("TARGET FPS PREFERENCE");float hz=getWindowManager().getDefaultDisplay().getRefreshRate();int[] rates=hz>=115?new int[]{30,40,45,60,90,120}:hz>=85?new int[]{30,40,45,60,90}:new int[]{30,40,45,60};
        for(int rate:rates){final int f=rate;button((target==rate?"✓ ":"")+"Set "+rate+" FPS","⌁",()->{getPreferences(0).edit().putInt("fps_"+selectedPackage,f).apply();gameOptions();});}
        card("FPS LIMITATION","This is a saved target preference only. The game and Android control actual FPS; this app cannot force unsupported frame rates.","i");
        primary("SAVE PROFILE & LAUNCH GAME",()->{Intent i=getPackageManager().getLaunchIntentForPackage(selectedPackage);if(i!=null)startActivity(i);else Toast.makeText(this,"Game launch is unavailable",Toast.LENGTH_SHORT).show();});
        button("Back to game library","←",()->showPage("GAMES"));
    }
    private void saveMode(String mode){getPreferences(0).edit().putString("profile_"+selectedPackage,mode).apply();gameOptions();}
    private void performance(){
        heading("LIVE DEVICE MONITOR");card("System snapshot",deviceSummary(),"⌁");card("Storage",storageSummary(),"▤");
        heading("MONITORING FEATURES");card("RAM monitor","Live total and available memory from Android ActivityManager.","▣");card("Battery monitor","Battery percentage and temperature when reported by the device.","♧");card("Thermal monitor","Android thermal status where supported. No thermal bypass.","♨");card("Refresh-rate monitor","Current display refresh rate, not a promise of game FPS.","◉");card("Network monitor","Shows current connection type. Game-server ping is not measured.","⌁");
        heading("NOT AVAILABLE ON EVERY DEVICE");card("CPU/GPU usage, CPU temperature, battery health and another game's FPS are not consistently exposed to ordinary Android apps. These will show as unavailable rather than invented.","i");
        primary("REFRESH MONITOR",()->showPage("PERFORMANCE"));
    }
    private void tools(){
        heading("GAMING UTILITIES");button("Shizuku app / service","⌘",()->openAppOrStore("moe.shizuku.privileged.api"));button("Brevent app","◉",()->openAppOrStore("me.piebridge.brevent"));button("Battery saver settings","♧",()->openSettings(Settings.ACTION_BATTERY_SAVER_SETTINGS));button("Display & refresh settings","▧",()->openSettings(Settings.ACTION_DISPLAY_SETTINGS));button("Wi-Fi settings","⌁",()->openSettings(Settings.ACTION_WIFI_SETTINGS));button("Sound settings","♫",()->openSettings(Settings.ACTION_SOUND_SETTINGS));button("Storage settings","▤",()->openSettings(Settings.ACTION_INTERNAL_STORAGE_SETTINGS));button("App notification settings","♢",()->{Intent i=new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);i.putExtra(Settings.EXTRA_APP_PACKAGE,getPackageName());startActivity(i);});button("App details & permissions","⚙",()->openSettings(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+getPackageName())));button("Usage access settings","◷",()->openSettings(Settings.ACTION_USAGE_ACCESS_SETTINGS));button("Overlay permission settings","▣",()->{if(Build.VERSION.SDK_INT>=23)openSettings(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName()));});button("Battery optimization settings","♧",()->openSettings(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));button("Do Not Disturb settings","☾",()->openSettings(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS));
        heading("COMPATIBILITY");card("Shizuku and Brevent shortcuts","Presence checks and Android settings shortcuts only. Privileged integration is not active in this build; no commands run silently.","✓");card("Device compatibility","Built for a range of Android devices. Feature availability depends on Android version, manufacturer and granted permissions.","▣");
    }
    private void settings(){
        heading("LOOK & FEEL");button("Neon purple accent","✦",()->setAccent(0xFF9C5CFF));button("Cyber green accent","✦",()->setAccent(0xFF45F5A5));button("Electric blue accent","✦",()->setAccent(0xFF36BFFF));button("Hot pink accent","✦",()->setAccent(0xFFFF5EAB));button("Amber accent","✦",()->setAccent(0xFFFFBE55));
        heading("APP PREFERENCES");button("Open app notification settings","♢",()->{Intent i=new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);i.putExtra(Settings.EXTRA_APP_PACKAGE,getPackageName());startActivity(i);});button("Open app info","ⓘ",()->openSettings(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+getPackageName())));
        heading("ABOUT GHOST MODE");card("NEXGPT GHOST MODE V2","A multi-device Android gaming companion. Game profiles, favorites, target-FPS preferences, device monitoring and Android settings shortcuts are included. Some advanced metrics and privileged integrations are not available in this build.","✦");
        card("FEATURE COUNT","25+ interface tools and features across Home, Games, Performance, Tools and Settings. Some are informational or shortcuts; device-level changes always require Android support and user permission.","✓");
    }
    private void setAccent(int c){accent=c;getPreferences(0).edit().putInt("accent",c).apply();showPage("SETTINGS");}
    private void openSettings(String action){openSettings(action,null);}
    private void openSettings(String action,Uri uri){try{Intent i=new Intent(action);if(uri!=null)i.setData(uri);startActivity(i);}catch(Exception e){Toast.makeText(this,"This setting is not available on this device.",Toast.LENGTH_SHORT).show();}}
    private void openAppOrStore(String pkg){Intent i=getPackageManager().getLaunchIntentForPackage(pkg);if(i!=null){startActivity(i);return;}try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("market://details?id="+pkg)));}catch(Exception e){Toast.makeText(this,"App not installed. Use its official source.",Toast.LENGTH_LONG).show();}}
}
