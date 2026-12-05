package com.anotador.yolo;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.yausername.youtubedl_android.YoutubeDL;
import com.yausername.youtubedl_android.YoutubeDLRequest;
import com.yausername.ffmpeg.FFmpeg;
import java.io.File;
import kotlin.Unit;

@CapacitorPlugin(name = "YtDl")
public class YtDlPlugin extends Plugin {
    @PluginMethod
    public void download(PluginCall call) {
        final String url = call.getString("url");
        final int h = call.getInt("height", 1080);
        if (url == null) { call.reject("URL ausente"); return; }
        new Thread(() -> {
            try {
                android.content.Context c = getContext().getApplicationContext();
                YoutubeDL.getInstance().init(c);
                FFmpeg.getInstance().init(c);
                File dir = new File(c.getExternalFilesDir(null), "videos");
                dir.mkdirs();
                YoutubeDLRequest r = new YoutubeDLRequest(url);
                r.addOption("-f", "bv*[height<=" + h + "][vcodec^=avc1]+ba[ext=m4a]/bv*[height<=" + h + "]+ba/b[height<=" + h + "]");
                r.addOption("--merge-output-format", "mp4");
                r.addOption("--no-playlist");
                r.addOption("-o", dir.getAbsolutePath() + "/%(title).60B [%(id)s].%(ext)s");
                YoutubeDL.getInstance().execute(r, "dl", (p, eta, line) -> {
                    JSObject o = new JSObject();
                    o.put("p", (double) p.floatValue());
                    notifyListeners("progress", o);
                    return Unit.INSTANCE;
                });
                File best = null;
                File[] fs = dir.listFiles();
                if (fs != null) for (File f : fs)
                    if (f.getName().endsWith(".mp4") && (best == null || f.lastModified() > best.lastModified())) best = f;
                if (best == null) { call.reject("Download terminou, mas o arquivo não foi encontrado"); return; }
                JSObject res = new JSObject();
                res.put("path", best.getAbsolutePath());
                res.put("name", best.getName());
                call.resolve(res);
            } catch (Exception e) {
                call.reject(String.valueOf(e.getMessage()));
            }
        }).start();
    }
}
