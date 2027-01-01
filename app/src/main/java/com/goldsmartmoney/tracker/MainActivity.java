package com.goldsmartmoney.tracker;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import android.content.Intent;
import android.net.Uri;
import android.widget.LinearLayout;
public class MainActivity extends Activity {
 @Override public void onCreate(Bundle state){super.onCreate(state); WebView w=new WebView(this); LinearLayout layout=new LinearLayout(this); layout.setOrientation(LinearLayout.VERTICAL); layout.setFitsSystemWindows(true); layout.addView(w,new LinearLayout.LayoutParams(-1,-1)); setContentView(layout); w.getSettings().setJavaScriptEnabled(true); w.getSettings().setDomStorageEnabled(true); w.getSettings().setAllowContentAccess(false); w.getSettings().setAllowFileAccessFromFileURLs(false); w.getSettings().setAllowUniversalAccessFromFileURLs(false); w.addJavascriptInterface(new Bridge(w),"AndroidBridge"); w.setWebViewClient(new WebViewClient(){ @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest request){Uri u=request.getUrl(); if("https".equals(u.getScheme())){try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception ignored){} }return true;}}); w.loadUrl("file:///android_asset/index.html"); }
 public class Bridge { private final WebView web; Bridge(WebView w){web=w;} @JavascriptInterface public void refreshData(){new Thread(()->{String result=MarketData.fetch().toString();runOnUiThread(()->web.evaluateJavascript("receiveMarketData("+org.json.JSONObject.quote(result)+")",null));}).start();} @JavascriptInterface public boolean refreshOnOpen(){return getIntent().getBooleanExtra("refresh",false);}  @JavascriptInterface public void publish(String json){try{new org.json.JSONObject(json);getSharedPreferences("gold",MODE_PRIVATE).edit().putString("reading",json).apply();runOnUiThread(()->GoldWidget.refresh(MainActivity.this));}catch(Exception ignored){}} }
}