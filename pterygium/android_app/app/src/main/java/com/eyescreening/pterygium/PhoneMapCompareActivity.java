package com.eyescreening.pterygium;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.content.ClipData;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONObject;

public final class PhoneMapCompareActivity extends AppCompatActivity {
    private static final int MASK_SIZE = 500;
    private static final int[] COVERAGE_COLORS = {0xffdedede, 0xff3068ae, 0xffb95a19, 0xff137266};
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private String firstId;
    private Button choose, repeatability;
    private TextView status;
    private LinearLayout results;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        firstId = getIntent().getStringExtra("capture_id");
        ScrollView scroll = new ScrollView(this);
        LinearLayout body = column();
        body.setPadding(dp(16), dp(16), dp(16), dp(24));
        scroll.addView(body);
        setContentView(scroll);
        text(body, "Compare saved captures", 24);
        text(body, "Choose another photo of the same eye. The comparison uses experimental maps on a normalised grid with assumed distances.", 16);
        choose = new Button(this);
        choose.setAllCaps(false);
        choose.setText("Choose second capture");
        body.addView(choose);
        choose.setOnClickListener(v -> listCaptures(false));
        repeatability = new Button(this);
        repeatability.setAllCaps(false);
        repeatability.setText("Check map repeatability");
        repeatability.setOnClickListener(v -> listCaptures(true));
        body.addView(repeatability);
        status = text(body, "", 16);
        results = column();
        body.addView(results);
    }

    private void setActionsEnabled(boolean enabled) {
        choose.setEnabled(enabled);
        repeatability.setEnabled(enabled);
    }

    private void listCaptures(boolean sweep) {
        setActionsEnabled(false);
        worker.execute(() -> {
            try {
                Capture first = read(firstId);
                List<Capture> options = new ArrayList<>();
                java.util.Set<String> seenHashes = new java.util.HashSet<>();
                seenHashes.add(first.hash.toLowerCase(Locale.ROOT));
                File[] records = new File(getFilesDir(), "smartkc-captures").listFiles(File::isDirectory);
                if (records != null) for (File record : records) {
                    if (record.getName().equals(firstId)) continue;
                    try {
                        Capture candidate = read(record.getName());
                        if (candidate.preset.equals(first.preset)
                                && seenHashes.add(candidate.hash.toLowerCase(Locale.ROOT))) {
                            options.add(candidate);
                        }
                    } catch (Exception ignored) {
                        // Captures without complete phone maps are not comparison candidates.
                    }
                }
                options.sort(Comparator.comparingLong((Capture c) -> c.date).reversed());
                ui(() -> {
                    setActionsEnabled(true);
                    if (options.isEmpty()) {
                        status.setText("Generate phone maps for another saved photo of the same eye first.");
                        return;
                    }
                    String[] labels = new String[options.size()];
                    for (int i = 0; i < labels.length; i++) {
                        Capture candidate = options.get(i);
                        labels[i] = candidate.label + " · " + candidate.directions + "/360 directions";
                    }
                    if (sweep) {
                        selectSweep(first, options, labels);
                        return;
                    }
                    new AlertDialog.Builder(this).setTitle("Choose a photo of the same eye")
                            .setItems(labels, (dialog, index) -> compare(first, options.get(index)))
                            .setNegativeButton("Cancel", null).show();
                });
            } catch (Exception error) {
                ui(() -> {
                    setActionsEnabled(true);
                    status.setText("Generate phone maps for the current capture first.");
                });
            }
        });
    }

    private void selectSweep(Capture first, List<Capture> options, String[] labels) {
        boolean[] selected = new boolean[labels.length];
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Choose one or two more photos of the same eye")
                .setMultiChoiceItems(labels, selected, (d, index, checked) -> selected[index] = checked)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Run check", null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            List<Capture> captures = new ArrayList<>();
            captures.add(first);
            for (int i = 0; i < selected.length; i++) if (selected[i]) captures.add(options.get(i));
            if (captures.size() < 2 || captures.size() > 3) {
                android.widget.Toast.makeText(this, "Select one or two additional photos.",
                        android.widget.Toast.LENGTH_SHORT).show();
                return;
            }
            dialog.dismiss();
            runSweep(captures);
        }));
        dialog.show();
    }

    private void runSweep(List<Capture> captures) {
        setActionsEnabled(false);
        results.removeAllViews();
        status.setText("Reading saved ring data…");
        worker.execute(() -> {
            try {
                List<int[]> masks = new ArrayList<>();
                for (Capture capture : captures) masks.add(readMask(capture));
                PhoneMapRepeatability result = PhoneMapRepeatability.calculate(masks,
                        message -> ui(() -> status.setText(message)));
                PhoneMapRepeatability.Outcome outcome = result.outcome();
                double shared = Math.min(
                        PhoneMapRepeatability.sharedFraction(result.axial, PhoneMapRepeatability.SIZE),
                        PhoneMapRepeatability.sharedFraction(result.tangential, PhoneMapRepeatability.SIZE));
                boolean sufficientCoverage = outcome != PhoneMapRepeatability.Outcome.INSUFFICIENT_COVERAGE;
                Bitmap axial = sufficientCoverage ? repeatabilityImage(result.axial) : null;
                Bitmap tangential = sufficientCoverage ? repeatabilityImage(result.tangential) : null;
                ui(() -> {
                    setActionsEnabled(true);
                    status.setText("Repeatability · " + captures.size() + " captures · " + result.runs + " reconstructions");
                    text(results, "Distance offsets: −3 to +3 mm around each capture estimate. Experimental results on a normalised grid.", 15);
                    if (!sufficientCoverage) {
                        text(results, "Inconclusive — too little shared ring coverage", 19);
                        text(results, String.format(Locale.US,
                                "%.1f%% of the map area was supported across all runs. At least %d%% is required. Choose another photo with more of the rings visible.",
                                shared * 100, PhoneMapRepeatability.MIN_SHARED_PERCENT), 16);
                        return;
                    }
                    text(results, outcome == PhoneMapRepeatability.Outcome.CONSISTENT_REGION
                            ? "Steep region found consistently"
                            : "Inconclusive — no consistent steep region confirmed", 19);
                    text(results, String.format(Locale.US, "Shared ring coverage across all runs: %.1f%%.",
                            shared * 100), 15);
                    StringBuilder sources = new StringBuilder();
                    for (Capture capture : captures) {
                        if (sources.length() > 0) sources.append('\n');
                        sources.append(capture.label);
                    }
                    text(results, sources.toString(), 14);
                    text(results, steepnessLabel("Axial", result.axial) + "\n"
                            + steepnessLabel("Tangential", result.tangential), 16);
                    pair(axial, tangential, "Axial repeatability map", "Tangential repeatability map");
                    text(results, "Green: top 20% in every run and at least 8% above the median at the same distance from the centre\nPurple: top 20% in every run, with contrast below 8% or too little data to check it\nAmber: top 20% in some runs\nPale blue: lower in every run\nGrey: missing ring support in at least one run", 15);
                    text(results, "These thresholds compare relative shape in experimental maps.", 14);
                });
            } catch (Exception | OutOfMemoryError error) {
                ui(() -> {
                    setActionsEnabled(true);
                    status.setText(error instanceof IllegalArgumentException
                            ? "Repeatability check incomplete. " + error.getMessage()
                            : "Could not complete the repeatability check. Choose another saved capture.");
                });
            }
        });
    }

    private static Bitmap repeatabilityImage(PhoneMapRepeatability.Result result) {
        int[] colors = {Color.WHITE, 0xffc9cdd1, 0xffe6eef1, 0xffe8a634, 0xff147b71, 0xff89689c};
        int[] pixels = new int[result.classes.length];
        for (int i = 0; i < pixels.length; i++) pixels[i] = colors[result.classes[i]];
        return Bitmap.createBitmap(pixels, PhoneMapRepeatability.SIZE, PhoneMapRepeatability.SIZE,
                Bitmap.Config.ARGB_8888);
    }

    private static String steepnessLabel(String name, PhoneMapRepeatability.Result result) {
        return String.format(Locale.US, "%s: %.1f%% of shared area met both checks in every run.",
                name, 100.0 * result.persistent / result.shared);
    }

    private Capture read(String id) throws Exception {
        File source = PhoneMapRecord.source(getFilesDir(), id);
        File folder = PhoneMapRecord.results(getFilesDir(), id);
        File reportFile = child(folder, "report.json");
        if (reportFile.length() > 256 * 1024) throw new IOException("Saved report is too large.");
        JSONObject report = new JSONObject(new String(Files.readAllBytes(reportFile.toPath()), StandardCharsets.UTF_8));
        File mask = child(folder, "ring-mask.bin");
        if (!"complete".equals(report.optString("status"))
                || !"assumed-geometry-native-port".equals(report.optString("mode"))
                || !id.equals(report.optString("capture_id"))
                || mask.length() != MASK_SIZE * MASK_SIZE) throw new IOException("Phone maps are incomplete.");
        String hash = report.getString("source_sha256");
        String preset = report.getString("preset");
        if (!hash.matches("[a-fA-F0-9]{64}") || preset.isEmpty()) throw new IOException("Capture details are missing.");
        return new Capture(mask, hash, preset, source.lastModified(), id, report.getInt("supported_meridians"));
    }

    private static File child(File folder, String name) throws IOException {
        File file = new File(folder, name).getCanonicalFile();
        if (!folder.equals(file.getParentFile()) || !file.isFile()) throw new IOException("Saved map data is unavailable.");
        return file;
    }

    private static PhoneMapMath.Maps calculate(Capture capture) throws IOException {
        return PhoneMapMath.generate(readMask(capture), MASK_SIZE, message -> {});
    }

    private static int[] readMask(Capture capture) throws IOException {
        byte[] bytes = Files.readAllBytes(capture.mask.toPath());
        if (bytes.length != MASK_SIZE * MASK_SIZE) throw new IOException("Ring data is incomplete.");
        int[] mask = new int[bytes.length];
        for (int i = 0; i < bytes.length; i++) mask[i] = bytes[i] & 255;
        return mask;
    }

    private void compare(Capture first, Capture second) {
        setActionsEnabled(false);
        results.removeAllViews();
        status.setText("Comparing saved ring data…");
        worker.execute(() -> {
            try {
                PhoneMapMath.Maps a = calculate(first), b = calculate(second);
                PhoneMapComparison comparison = new PhoneMapComparison(a, b);
                boolean weakA = !PhoneMapQuality.assess(a).consistent;
                boolean weakB = !PhoneMapQuality.assess(b).consistent;
                Bitmap axialA = PhoneMapsActivity.render(a.axial, a.supported, a.size, weakA, "Axial map A");
                Bitmap axialB = PhoneMapsActivity.render(b.axial, b.supported, b.size, weakB, "Axial map B");
                Bitmap tanA = PhoneMapsActivity.render(a.tangential, a.supported, a.size, weakA, "Tangential map A");
                Bitmap tanB = PhoneMapsActivity.render(b.tangential, b.supported, b.size, weakB, "Tangential map B");
                Bitmap coverage = coverageImage(comparison, a.size);
                Bitmap axial = differenceImage(comparison.axialDifference, a.size);
                Bitmap tangential = differenceImage(comparison.tangentialDifference, a.size);
                String overlap = comparison.union == 0 ? "Neither map had supported pixels."
                        : String.format(Locale.US, "Shared coverage: %.1f%% of the area supported by either map.",
                                100.0 * comparison.shared / comparison.union);
                ui(() -> {
                    setActionsEnabled(true);
                    status.setText(overlap);
                    text(results, "A · " + first.label + "\n" + PhoneMapCoverage.describe(a.meridians)
                            + "\n\nB · " + second.label + "\n" + PhoneMapCoverage.describe(b.meridians), 15);
                    if (weakA || weakB) text(results, "At least one map has a weak surface fit. Interpret the comparison with care.", 16);
                    text(results, "Axial maps", 19);
                    pair(axialA, axialB, "Axial map A", "Axial map B");
                    text(results, "Tangential maps", 19);
                    pair(tanA, tanB, "Tangential map A", "Tangential map B");
                    text(results, "Where the maps have ring data", 19);
                    text(results, "Green = both · Blue = A only · Orange = B only · Grey = neither", 15);
                    addImage(results, coverage, "Shared coverage. Green is both, blue is A only, orange is B only, grey is neither.", false);
                    text(results, "Differences in shared areas", 19);
                    text(results, "Left: axial. Right: tangential. Blue to red shows an absolute difference from 0 to 5 or more on the assumed power scale. Grey areas lack a comparison.", 15);
                    pair(axial, tangential, "Axial difference", "Tangential difference");
                    Button share = new Button(this);
                    share.setAllCaps(false);
                    share.setText("Share comparison image");
                    results.addView(share);
                    share.setOnClickListener(v -> shareComparison(share, overlap, first.label, second.label,
                            a.meridians, b.meridians, weakA, weakB, axialA, axialB, tanA, tanB, coverage, axial, tangential));
                });
            } catch (Exception | OutOfMemoryError error) {
                ui(() -> {
                    setActionsEnabled(true);
                    status.setText("Could not compare these saved maps. Reopen each capture and generate its maps again.");
                });
            }
        });
    }

    private void shareComparison(Button share, String overlap, String first, String second,
                                 int directionsA, int directionsB, boolean weakA, boolean weakB,
                                 Bitmap axialA, Bitmap axialB, Bitmap tanA, Bitmap tanB,
                                 Bitmap coverage, Bitmap axialDifference, Bitmap tangentialDifference) {
        share.setEnabled(false);
        setActionsEnabled(false);
        worker.execute(() -> {
            File export = null;
            Bitmap sheet = null;
            try {
                sheet = Bitmap.createBitmap(1040, 1930, Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(sheet);
                canvas.drawColor(Color.WHITE);
                Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
                paint.setColor(0xff10494f);
                paint.setTextSize(36);
                canvas.drawText("Keratoconus capture comparison", 24, 50, paint);
                paint.setTextSize(24);
                paint.setColor(Color.DKGRAY);
                canvas.drawText("Experimental phone maps with assumed distances", 24, 90, paint);
                canvas.drawText("A · " + first + " · " + directionsA + "/360 directions"
                        + (weakA ? " · Weak surface fit" : " · Fit passed"), 24, 130, paint);
                canvas.drawText("B · " + second + " · " + directionsB + "/360 directions"
                        + (weakB ? " · Weak surface fit" : " · Fit passed"), 24, 166, paint);
                canvas.drawText(overlap, 24, 205, paint);
                canvas.drawBitmap(axialA, 20, 224, paint);
                canvas.drawBitmap(axialB, 520, 224, paint);
                canvas.drawBitmap(tanA, 20, 856, paint);
                canvas.drawBitmap(tanB, 520, 856, paint);
                canvas.drawText("Coverage", 24, 1525, paint);
                canvas.drawText("Axial difference", 366, 1525, paint);
                canvas.drawText("Tangential difference", 708, 1525, paint);
                canvas.drawBitmap(coverage, null, new Rect(24, 1540, 344, 1860), paint);
                canvas.drawBitmap(axialDifference, null, new Rect(366, 1540, 686, 1860), paint);
                canvas.drawBitmap(tangentialDifference, null, new Rect(708, 1540, 1028, 1860), paint);
                paint.setTextSize(20);
                canvas.drawText("Green: both · Blue: A only · Orange: B only", 24, 1892, paint);
                canvas.drawText("Difference: blue 0 to red 5+ on assumed power scale", 477, 1892, paint);
                canvas.drawText("Grey: insufficient shared or individual coverage", 24, 1918, paint);
                File directory = new File(getCacheDir(), "exports");
                if (!directory.isDirectory() && !directory.mkdirs()) throw new IOException("Could not create export folder.");
                export = File.createTempFile("keratoconus-comparison-", ".png", directory);
                try (FileOutputStream output = new FileOutputStream(export)) {
                    if (!sheet.compress(Bitmap.CompressFormat.PNG, 100, output)) throw new IOException("PNG export failed.");
                }
                Uri uri = FileProvider.getUriForFile(this, BuildConfig.APPLICATION_ID + ".files", export);
                ui(() -> {
                    share.setEnabled(true);
                    setActionsEnabled(true);
                    Intent send = new Intent(Intent.ACTION_SEND).setType("image/png")
                            .putExtra(Intent.EXTRA_STREAM, uri)
                            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    send.setClipData(ClipData.newRawUri("Capture comparison", uri));
                    startActivity(Intent.createChooser(send, "Share comparison image"));
                });
            } catch (Exception | OutOfMemoryError error) {
                if (export != null) export.delete();
                ui(() -> {
                    share.setEnabled(true);
                    setActionsEnabled(true);
                    android.widget.Toast.makeText(this, "Could not prepare the comparison image.",
                            android.widget.Toast.LENGTH_LONG).show();
                });
            } finally {
                if (sheet != null) sheet.recycle();
            }
        });
    }

    private static Bitmap coverageImage(PhoneMapComparison comparison, int size) {
        int[] pixels = new int[comparison.coverage.length];
        for (int i = 0; i < pixels.length; i++) pixels[i] = COVERAGE_COLORS[comparison.coverage[i]];
        return Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888);
    }

    private static Bitmap differenceImage(double[] values, int size) {
        int[] pixels = new int[values.length];
        for (int i = 0; i < pixels.length; i++) {
            double value = values[i];
            if (Double.isFinite(value)) {
                double fraction = Math.min(1, value / 5);
                pixels[i] = android.graphics.Color.rgb((int) (35 + 185 * fraction), 65, (int) (180 - 145 * fraction));
            } else {
                pixels[i] = COVERAGE_COLORS[PhoneMapComparison.NEITHER];
            }
        }
        return Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888);
    }

    private void pair(Bitmap first, Bitmap second, String firstLabel, String secondLabel) {
        LinearLayout row = new LinearLayout(this);
        results.addView(row);
        addImage(row, first, firstLabel, true);
        addImage(row, second, secondLabel, true);
    }

    private void addImage(LinearLayout parent, Bitmap bitmap, String description, boolean paired) {
        ImageView image = new ImageView(this);
        image.setImageBitmap(bitmap);
        image.setContentDescription(description);
        image.setAdjustViewBounds(true);
        parent.addView(image, paired ? new LinearLayout.LayoutParams(0, -2, 1) : new LinearLayout.LayoutParams(-1, -2));
    }

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private TextView text(LinearLayout parent, String value, int size) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setPadding(0, dp(6), 0, dp(8));
        parent.addView(view);
        return view;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void ui(Runnable action) {
        runOnUiThread(() -> { if (!isFinishing() && !isDestroyed()) action.run(); });
    }

    @Override protected void onDestroy() {
        worker.shutdownNow();
        super.onDestroy();
    }

    private static final class Capture {
        final File mask;
        final String hash, preset, label;
        final long date;
        final int directions;

        Capture(File mask, String hash, String preset, long date, String id, int directions) {
            this.mask = mask;
            this.hash = hash;
            this.preset = preset;
            this.date = date;
            this.directions = directions;
            label = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(new Date(date))
                    + " · " + id.substring(0, 8);
        }
    }
}
