package com.eyescreening.pterygium;

import android.app.Activity;
import android.content.ClipData;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.MediaController;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.VideoView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class DryEyeActivity extends AppCompatActivity {
    private static final String STATE_VIDEO_URI = "dry_eye_video_uri";
    private static final int MAX_RECORDING_SECONDS = 15;

    private Spinner eyeSpinner;
    private VideoView videoPreview;
    private TextView statusText;
    private Button shareButton;
    private ProgressBar progressBar;
    private Uri capturedVideoUri;
    private File analysisReport;
    private boolean technicalSample;
    private Spinner[] symptomSpinners;
    private TextView reviewText;
    private DryEyeVideoAnalyzer.Result lastResult;
    private String analysedEye;
    private final ActivityResultLauncher<String[]> videoPicker=registerForActivityResult(
            new ActivityResultContracts.OpenDocument(),uri->{
                if(uri==null)return;
                try{getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(SecurityException ignored){}
                capturedVideoUri=uri;technicalSample=false;showCapturedVideo();
            });
    private final ExecutorService analysisExecutor = Executors.newSingleThreadExecutor();

    private final ActivityResultLauncher<Intent> videoCapture = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && capturedVideoUri != null) {
                    technicalSample = false;
                    showCapturedVideo();
                } else {
                    capturedVideoUri = null;
                    statusText.setText(R.string.dry_eye_capture_failed);
                    shareButton.setVisibility(View.GONE);
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dry_eye);

        eyeSpinner = findViewById(R.id.dryEyeSideSpinner);
        videoPreview = findViewById(R.id.dryEyeVideoPreview);
        statusText = findViewById(R.id.dryEyeStatusText);
        shareButton = findViewById(R.id.shareDryEyeVideoButton);
        progressBar = findViewById(R.id.dryEyeProgress);

        ArrayAdapter<CharSequence> eyeAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.eye_sides,
                android.R.layout.simple_spinner_item);
        eyeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        eyeSpinner.setAdapter(eyeAdapter);
        reviewText = findViewById(R.id.dryEyeReviewText);
        symptomSpinners = new Spinner[]{findViewById(R.id.dryEyeDryness),
                findViewById(R.id.dryEyeBurning), findViewById(R.id.dryEyeBlur)};
        int[] savedAnswers = savedInstanceState == null ? null : savedInstanceState.getIntArray("dry_eye_symptoms");
        for (int i = 0; i < symptomSpinners.length; i++) {
            Spinner spinner = symptomSpinners[i];
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_item, DryEyeReview.ANSWERS);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinner.setAdapter(adapter);
            if (savedAnswers != null && savedAnswers.length == symptomSpinners.length
                    && savedAnswers[i] >= 0 && savedAnswers[i] < DryEyeReview.ANSWERS.length) {
                spinner.setSelection(savedAnswers[i]);
            }
            spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    refreshReview();
                }
                @Override public void onNothingSelected(AdapterView<?> parent) { refreshReview(); }
            });
        }
        findViewById(R.id.dryEyeShowBlink).setOnClickListener(v ->
                playAround(lastResult == null ? Double.NaN : lastResult.blinkSeconds));
        findViewById(R.id.dryEyeShowChange).setOnClickListener(v ->
                playAround(lastResult == null ? Double.NaN
                        : lastResult.blinkSeconds + lastResult.signalIntervalSeconds));
        findViewById(R.id.shareDryEyeSummary).setOnClickListener(v -> shareSummary());

        MediaController controller = new MediaController(this);
        controller.setAnchorView(videoPreview);
        videoPreview.setMediaController(controller);

        if (savedInstanceState != null) {
            String savedUri = savedInstanceState.getString(STATE_VIDEO_URI);
            if (savedUri != null) {
                technicalSample=savedInstanceState.getBoolean("technical_sample",false);
                capturedVideoUri = Uri.parse(savedUri);
                showCapturedVideo();
            }
        }

        findViewById(R.id.recordDryEyeVideoButton).setOnClickListener(
                view -> recordVideo());
        findViewById(R.id.runDryEyeSampleButton).setOnClickListener(view -> runTechnicalSample());
        findViewById(R.id.chooseDryEyeVideoButton).setOnClickListener(view -> videoPicker.launch(new String[]{"video/*"}));
        shareButton.setOnClickListener(view -> shareVideo());
        findViewById(R.id.shareDryEyeReportButton).setOnClickListener(view -> shareReport());
        findViewById(R.id.backFromDryEyeButton).setOnClickListener(view -> finish());
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putBoolean("technical_sample",technicalSample);
        outState.putIntArray("dry_eye_symptoms", symptomAnswers());
        super.onSaveInstanceState(outState);
        if (capturedVideoUri != null) {
            outState.putString(STATE_VIDEO_URI, capturedVideoUri.toString());
        }
    }

    private void recordVideo() {
        lastResult = null;
        refreshReview();
        analysisReport=null;
        findViewById(R.id.shareDryEyeReportButton).setVisibility(View.GONE);
        try {
            File directory = new File(getCacheDir(), "captured-eye-videos");
            if (!directory.exists() && !directory.mkdirs()) {
                throw new IOException("Could not create video directory");
            }

            String eye = eyeSpinner.getSelectedItemPosition() == 0 ? "left" : "right";
            File videoFile = File.createTempFile("dry-eye-" + eye + "-", ".mp4", directory);
            capturedVideoUri = FileProvider.getUriForFile(
                    this, BuildConfig.APPLICATION_ID + ".files", videoFile);

            Intent intent = new Intent(MediaStore.ACTION_VIDEO_CAPTURE);
            intent.putExtra(MediaStore.EXTRA_OUTPUT, capturedVideoUri);
            intent.putExtra(MediaStore.EXTRA_DURATION_LIMIT, MAX_RECORDING_SECONDS);
            intent.putExtra(MediaStore.EXTRA_VIDEO_QUALITY, 1);
            intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    | Intent.FLAG_GRANT_READ_URI_PERMISSION);

            if (intent.resolveActivity(getPackageManager()) == null) {
                throw new IOException("No video camera is available");
            }
            videoCapture.launch(intent);
        } catch (IOException error) {
            capturedVideoUri = null;
            statusText.setText(R.string.dry_eye_capture_failed);
            shareButton.setVisibility(View.GONE);
        }
    }

    private void showCapturedVideo() {
        lastResult = null;
        refreshReview();
        analysisReport=null;
        findViewById(R.id.shareDryEyeReportButton).setVisibility(View.GONE);
        videoPreview.setVideoURI(capturedVideoUri);
        videoPreview.setOnPreparedListener(player -> { player.setLooping(false); videoPreview.seekTo(1); });
        videoPreview.setVisibility(View.VISIBLE);
        statusText.setText(technicalSample
                ? "Synthetic technical sample loaded. Analysing failure handling..."
                : "Following the reflected rings and checking the usable video after a blink...");
        shareButton.setVisibility(technicalSample ? View.GONE : View.VISIBLE);
        analyseVideo();
    }

    private void runTechnicalSample() {
        technicalSample = true;
        capturedVideoUri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.dry_eye_synthetic_oriented);
        showCapturedVideo();
    }

    private void analyseVideo() {
        progressBar.setVisibility(View.VISIBLE);
        findViewById(R.id.recordDryEyeVideoButton).setEnabled(false);
        findViewById(R.id.runDryEyeSampleButton).setEnabled(false);
        findViewById(R.id.chooseDryEyeVideoButton).setEnabled(false);
        Uri uri = capturedVideoUri;
        boolean sample = technicalSample;
        analysedEye = eyeSpinner.getSelectedItemPosition() == 0 ? "Left eye" : "Right eye";
        analysisExecutor.execute(() -> {
            DryEyeVideoAnalyzer.Result result = DryEyeVideoAnalyzer.analyse(this, uri);
            runOnUiThread(() -> { if(!isFinishing()&&!isDestroyed())showAnalysis(result,sample); });
        });
    }

    private void showAnalysis(DryEyeVideoAnalyzer.Result result, boolean sample) {
        progressBar.setVisibility(View.GONE);
        findViewById(R.id.recordDryEyeVideoButton).setEnabled(true);
        findViewById(R.id.runDryEyeSampleButton).setEnabled(true);
        findViewById(R.id.chooseDryEyeVideoButton).setEnabled(true);
        analysisReport=result.reportZip;
        findViewById(R.id.shareDryEyeReportButton).setVisibility(analysisReport!=null?View.VISIBLE:View.GONE);
        if (sample) {
            statusText.setText("Technical sample completed\n\n" + result.detail
                    + "\n\nExpected use: verify that a non-clinical video is rejected or marked inconclusive.");
            return;
        }
        lastResult = result;
        refreshReview();
        String footer="\n\nResearch demonstration only. This image-signal method is not the full desktop DEDector implementation, clinically validated NIBUT, or a dry-eye diagnosis.";
        if(result.state==DryEyeVideoAnalyzer.State.INCONCLUSIVE) {
            statusText.setText("Inconclusive - no timing result\n\n"+result.detail+footer);
        } else if(result.state==DryEyeVideoAnalyzer.State.PARTIAL_OBSERVATION) {
            statusText.setText(String.format(Locale.US,"Partial observation - no reliable timing result\n\nRings followed for %.2f seconds after a candidate blink.\nCandidate blink reopening: %.2f seconds into the recording.\n%s\n\nAt least 10 continuous usable seconds are needed to report no sustained signal change. This short section cannot establish tear-film breakup time.%s",
                    result.signalIntervalSeconds,result.blinkSeconds,result.detail,footer));
        } else if(result.state==DryEyeVideoAnalyzer.State.EARLY_SIGNAL_CHANGE || result.state==DryEyeVideoAnalyzer.State.SIGNAL_CHANGE) {
            statusText.setText(String.format(Locale.US,"%s\n\nTime until image-signal change: %.2f seconds\nCandidate blink reopening: %.2f seconds into the recording\n%s%s",
                    "Ring-signal change - cause unconfirmed",
                    result.signalIntervalSeconds,result.blinkSeconds,result.detail,footer));
        } else {
            statusText.setText(String.format(Locale.US,"No sustained ring-signal change observed\n\nObserved after candidate blink: at least %.2f seconds\n%s%s",
                    result.signalIntervalSeconds,result.detail,footer));
        }
        if(result.reportError!=null)statusText.append("\n\nAnalysis report could not be saved ("+result.reportError+"). The analysis result above is retained.");
        else if(analysisReport!=null)statusText.append("\n\nUse Share analysis report to send the frame checks for review. The ZIP contains eye-image previews.");
    }

    private int[] symptomAnswers() {
        if (symptomSpinners == null) return new int[]{0, 0, 0};
        int[] answers = new int[symptomSpinners.length];
        for (int i = 0; i < answers.length; i++) answers[i] = symptomSpinners[i].getSelectedItemPosition();
        return answers;
    }

    private void refreshReview() {
        if (reviewText == null) return;
        boolean available = lastResult != null && !technicalSample;
        reviewText.setVisibility(available ? View.VISIBLE : View.GONE);
        findViewById(R.id.shareDryEyeSummary).setVisibility(available ? View.VISIBLE : View.GONE);
        boolean blink = available && Double.isFinite(lastResult.blinkSeconds);
        boolean change = available && (lastResult.state == DryEyeVideoAnalyzer.State.EARLY_SIGNAL_CHANGE
                || lastResult.state == DryEyeVideoAnalyzer.State.SIGNAL_CHANGE);
        findViewById(R.id.dryEyeShowBlink).setVisibility(blink ? View.VISIBLE : View.GONE);
        findViewById(R.id.dryEyeShowChange).setVisibility(change ? View.VISIBLE : View.GONE);
        if (!available) return;
        DryEyeReview.Result review = DryEyeReview.assess(lastResult.state.name(), symptomAnswers());
        reviewText.setText(analysedEye + "\n\n" + review.heading + "\n\n" + review.explanation
                + "\n\nExperimental review using an unscored symptom checklist and image-signal timing. Clinical dry-eye accuracy remains unmeasured.");
        findViewById(R.id.shareDryEyeSummary).setEnabled(review.complete);
    }

    private void playAround(double seconds) {
        if (!Double.isFinite(seconds)) return;
        videoPreview.seekTo((int) Math.max(0, Math.round((seconds - .75) * 1000)));
        videoPreview.start();
    }

    private void shareSummary() {
        if (lastResult == null || technicalSample) return;
        int[] answers = symptomAnswers();
        DryEyeReview.Result review = DryEyeReview.assess(lastResult.state.name(), answers);
        if (!review.complete) return;
        StringBuilder text = new StringBuilder("Dry-eye prototype review\n")
                .append(analysedEye).append("\nApp version ").append(BuildConfig.VERSION_NAME)
                .append("\n\n").append(review.heading).append("\n").append(review.explanation)
                .append("\n\nSymptoms during the past seven days");
        for (int i = 0; i < answers.length; i++) {
            text.append("\n").append(DryEyeReview.QUESTIONS[i]).append(" — ")
                    .append(DryEyeReview.ANSWERS[answers[i]]);
        }
        text.append("\n\nVideo result ").append(lastResult.state.name());
        if (Double.isFinite(lastResult.blinkSeconds)) text.append(String.format(Locale.US,
                "\nEstimated blink reopening %.2f seconds into video", lastResult.blinkSeconds));
        if (Double.isFinite(lastResult.signalIntervalSeconds)) text.append(String.format(Locale.US,
                "\n%s %.2f seconds",
                lastResult.state == DryEyeVideoAnalyzer.State.PARTIAL_OBSERVATION
                        || lastResult.state == DryEyeVideoAnalyzer.State.NO_SIGNAL_CHANGE
                        ? "Usable observation after blink" : "Time until ring-signal change",
                lastResult.signalIntervalSeconds));
        text.append("\n").append(lastResult.detail)
                .append("\n\nThe checklist is unscored. This prototype has no established clinical diagnostic accuracy.");
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("text/plain");
        share.putExtra(Intent.EXTRA_TEXT, text.toString());
        startActivity(Intent.createChooser(share, "Share symptom and video summary"));
    }

    private void shareReport() {
        if(analysisReport==null||!analysisReport.isFile())return;
        Uri uri=FileProvider.getUriForFile(this,BuildConfig.APPLICATION_ID+".files",analysisReport);
        Intent share=new Intent(Intent.ACTION_SEND);
        share.setType("application/zip");share.putExtra(Intent.EXTRA_STREAM,uri);
        share.setClipData(ClipData.newRawUri("Dry-eye analysis report",uri));
        share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(share,"Share analysis report"));
    }

    private void shareVideo() {
        if (capturedVideoUri == null) {
            return;
        }
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("video/mp4");
        share.putExtra(Intent.EXTRA_STREAM, capturedVideoUri);
        share.setClipData(ClipData.newRawUri("Dry Eye hardware test video", capturedVideoUri));
        share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(share, getString(R.string.share_test_video)));
    }

    @Override
    protected void onDestroy() {
        analysisExecutor.shutdownNow();
        super.onDestroy();
    }
}
