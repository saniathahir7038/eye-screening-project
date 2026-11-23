package com.eyescreening.pterygium;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;
import org.json.JSONObject;

/** Keeps optional calculated maps in their own folder under an existing capture. */
final class PhoneMapRecord {
    private PhoneMapRecord() {}
    private static File directory(File files,String id)throws IOException {
        try {
            if(id==null||!UUID.fromString(id).toString().equals(id))throw new IllegalArgumentException();
        }catch(IllegalArgumentException error){throw new IOException("Invalid capture ID");}
        File root=new File(files,"smartkc-captures").getCanonicalFile();
        if(!root.getParentFile().equals(files.getCanonicalFile()))throw new IOException("Capture root is outside app storage");
        File record=new File(root,id).getCanonicalFile();
        if(!record.getParentFile().equals(root))throw new IOException("Capture is outside saved records");
        return record;
    }
    static File source(File files,String id)throws IOException {
        File directory=directory(files,id),source=new File(directory,"source_image").getCanonicalFile();
        if(!source.getParentFile().equals(directory)||!source.isFile())throw new IOException("Saved source photo is unavailable");
        return source;
    }
    static File results(File files,String id)throws IOException {
        File directory=directory(files,id),result=new File(directory,"phone-maps").getCanonicalFile();
        if(!result.getParentFile().equals(directory))throw new IOException("Results folder is outside the selected capture");
        return result;
    }

    static String listStatus(File files, String id) {
        try {
            File folder = results(files, id);
            File report = new File(folder, "report.json").getCanonicalFile();
            if (!folder.equals(report.getParentFile())) return "Phone map details unavailable";
            if (!report.isFile()) return "Phone maps pending";
            char[] buffer = new char[4096];
            StringBuilder content = new StringBuilder();
            try (InputStreamReader input = new InputStreamReader(new FileInputStream(report), StandardCharsets.UTF_8)) {
                int count;
                while ((count = input.read(buffer)) != -1) {
                    if (content.length() + count > 65536) return "Phone map details unavailable";
                    content.append(buffer, 0, count);
                }
            }
            JSONObject record = new JSONObject(content.toString());
            if (!"complete".equals(record.optString("status"))) return "Phone map calculation incomplete";
            if (!new File(folder, "axial.png").isFile() || !new File(folder, "tangential.png").isFile()) {
                return "Saved map files unavailable";
            }
            return listStatus(record);
        } catch (IOException | org.json.JSONException error) {
            return "Phone map details unavailable";
        }
    }

    private static String listStatus(JSONObject record) {
        int covered = record.optInt("supported_meridians", -1);
        int total = PhoneMapMath.ANGLES;
        String coverage = covered >= 0 && covered <= total
                ? String.format(Locale.US, "Coverage %.1f%% (%d/%d)", 100.0 * covered / total, covered, total)
                : "Coverage unavailable";
        JSONObject quality = record.optJSONObject("map_quality");
        Object consistent = quality == null ? null : quality.opt("consistent");
        String fit = "Fit check unavailable";
        if (Boolean.TRUE.equals(consistent)) fit = "Fit passed";
        if (Boolean.FALSE.equals(consistent)) fit = "Retake recommended";
        return coverage + " · " + fit;
    }
}
