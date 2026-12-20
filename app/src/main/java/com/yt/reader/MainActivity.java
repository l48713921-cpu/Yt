package com.yt.reader;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.JavascriptInterface;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends Activity {
 private TextToSpeech tts; private boolean ready=false; private WebView web;
 @Override public void onCreate(Bundle b){super.onCreate(b);web=new WebView(this);web.getSettings().setJavaScriptEnabled(true);web.addJavascriptInterface(new Bridge(),"AndroidTTS");web.setWebViewClient(new WebViewClient());setContentView(web);web.loadUrl("file:///android_asset/index.html");
 tts=new TextToSpeech(this,status->{if(status==TextToSpeech.SUCCESS){int r=tts.setLanguage(new Locale("fa"));ready=r!=TextToSpeech.LANG_MISSING_DATA&&r!=TextToSpeech.LANG_NOT_SUPPORTED;web.postDelayed(()->web.evaluateJavascript("loadVoices()",null),500);}});
 }
 private class Bridge {
 @JavascriptInterface public String getVoices(){JSONArray a=new JSONArray();if(ready){Set<Voice> vs=tts.getVoices();if(vs!=null)for(Voice v:vs){if(v.getLocale()!=null&&v.getLocale().getLanguage().equalsIgnoreCase("fa")){JSONObject o=new JSONObject();try{o.put("name",v.getName());o.put("locale",v.getLocale().toLanguageTag());a.put(o);}catch(Exception ignored){}}}}return a.toString();}
 @JavascriptInterface public void speak(String text,String voiceName){runOnUiThread(()->{if(!ready)return;Set<Voice> vs=tts.getVoices();if(vs!=null)for(Voice v:vs)if(v.getName().equals(voiceName)){tts.setVoice(v);break;}tts.speak(text,TextToSpeech.QUEUE_FLUSH,null,"yt-utterance");});}
 @JavascriptInterface public void stop(){runOnUiThread(()->{if(tts!=null)tts.stop();});}
 }
 @Override protected void onDestroy(){if(tts!=null){tts.stop();tts.shutdown();}if(web!=null)web.destroy();super.onDestroy();}
}