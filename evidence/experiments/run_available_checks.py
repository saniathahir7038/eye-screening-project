"""Reproduce PC evidence checks without training or changing the APK."""
from pathlib import Path
import csv
import hashlib
import io
import json
import os
import subprocess
import sys
import zipfile

import cv2
import numpy as np
from PIL import Image, ImageEnhance, ImageFilter

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / 'evidence/experiments'
WORK = ROOT / 'tmp/evidence-experiments'
OUT.mkdir(exist_ok=True)
WORK.mkdir(parents=True, exist_ok=True)
sys.path.insert(0, str(ROOT / 'pterygium'))
from screening import assess_image_quality


def write_json(path, value):
    path.write_text(json.dumps(value, indent=2, allow_nan=False) + '\n', encoding='utf-8')


def quality_check():
    rows = []
    base = ROOT / 'pterygium/android_app/app/src/main/res/drawable-nodpi'
    for source in sorted(base.glob('pterygium_*.png')):
        image = Image.open(source).convert('RGB')
        variants = {
            'reference': image,
            'blurred': image.resize((224, 224), Image.Resampling.BILINEAR)
                .filter(ImageFilter.GaussianBlur(8)).resize(image.size, Image.Resampling.BILINEAR),
            'dark': ImageEnhance.Brightness(image).enhance(.15),
        }
        for condition, variant in variants.items():
            result = assess_image_quality(variant)
            rows.append(dict(source=source.name, source_sha256=hashlib.sha256(source.read_bytes()).hexdigest(),
                             condition=condition, accepted=result.accepted,
                             brightness=result.brightness, contrast=result.contrast,
                             sharpness=result.sharpness, issues='; '.join(result.issues)))
    with (OUT / 'quality-comparison.csv').open('w', newline='', encoding='utf-8') as f:
        writer = csv.DictWriter(f, fieldnames=rows[0].keys())
        writer.writeheader()
        writer.writerows(rows)
    write_json(OUT / 'quality-comparison.json', {
        'date': '2026-11-28', 'method': 'Existing production Python screening.assess_image_quality, no model fitting',
        'scope': 'Four bundled reference images and deterministic degradations; desktop quality-gate experiment, not an Android UI test or a clinical cohort.',
        'blur': 'Resize to 224x224, Gaussian radius 8 pixels, resize to source dimensions',
        'darkness': 'Multiply RGB intensity by 0.15',
        'results': {condition: {'n': sum(x['condition'] == condition for x in rows),
                               'accepted': sum(x['condition'] == condition and x['accepted'] for x in rows)}
                    for condition in ['reference', 'blurred', 'dark']},
        'limitations': 'Python and Android use different grayscale/resampling/Laplacian implementations; these numbers are not phone pixel parity. No new eye media is generated for publication.'})
    print('Quality comparison complete', flush=True)


JAVA = r'''
package com.eyescreening.pterygium;
import java.nio.file.*;
import java.io.*;
import java.util.*;
public final class EvidenceReplay {
 public static void main(String[] args) throws Exception {
  Path input=Paths.get(args[0]),out=Paths.get(args[1]);
  for(String mode:new String[]{"registered","fixed","phone_exact"}) {
   TrackedTearSignal timeline=new TrackedTearSignal(0,0,160);
   List<String> rows=Files.readAllLines(input.resolve("samples.csv"));
   for(int i=1;i<rows.size();i++) {
    String[] f=rows.get(i).split(",");long time=Long.parseLong(f[0]);
    double[] image=new double[160*160];
    try(DataInputStream in=new DataInputStream(new BufferedInputStream(Files.newInputStream(input.resolve(mode+"-"+time+".bin"))))) {
     for(int j=0;j<image.length;j++)image[j]=in.readDouble();
    }
    boolean pass=Boolean.parseBoolean(f[1]);
    timeline.addMeasuredSample(time,new RingVideoTracker.Sample(image,Double.parseDouble(f[2]),Double.parseDouble(f[3]),Double.parseDouble(f[4]),pass,Double.parseDouble(f[5]),Double.parseDouble(f[6])));
   }
   TearSignalTimeline.Result result=timeline.analyse();
   Files.writeString(out.resolve("motion-"+mode+"-trace.csv"),timeline.traceCsv());
   try(PrintWriter writer=new PrintWriter(out.resolve("motion-"+mode+"-result.csv").toFile())) {
    writer.println("kind,interval_seconds,blink_seconds,baseline_index");
    writer.printf(Locale.US,"%s,%s,%s,%d%n",result.kind,result.intervalSeconds,result.blinkSeconds,result.baselineIndex);
   }
   Files.writeString(out.resolve("motion-"+mode+"-detail.txt"),result.detail);
   System.out.println(mode+": "+result.kind+" interval="+result.intervalSeconds+" blink="+result.blinkSeconds);
  }
 }
}
'''


def warp(gray, cx, cy, side, angle):
    yy, xx = np.mgrid[:160, :160]
    dx, dy = (xx + .5 - 80) * side / 160, (yy + .5 - 80) * side / 160
    cosine, sine = np.cos(np.deg2rad(angle)), np.sin(np.deg2rad(angle))
    x = np.clip(cx + cosine * dx - sine * dy - .5, 0, gray.shape[1] - 1)
    y = np.clip(cy + sine * dx + cosine * dy - .5, 0, gray.shape[0] - 1)
    ix, iy = x.astype(int), y.astype(int)
    nx, ny = np.minimum(ix + 1, gray.shape[1] - 1), np.minimum(iy + 1, gray.shape[0] - 1)
    fx, fy = x - ix, y - iy
    return (1-fy)*((1-fx)*gray[iy,ix]+fx*gray[iy,nx])+fy*((1-fx)*gray[ny,ix]+fx*gray[ny,nx])


def motion_check():
    report = json.loads((ROOT / 'evidence/dry-eye/phone-review-0918/report.json').read_text())
    trace = list(csv.DictReader((ROOT / 'evidence/dry-eye/phone-review-0918/trace.csv').open()))
    video = ROOT / 'evidence/dry-eye/original-video/dryeyesproof2.mp4'
    assert hashlib.sha256(video.read_bytes()).hexdigest() == report['source_sha256']
    cap = cv2.VideoCapture(str(video))
    fps = cap.get(cv2.CAP_PROP_FPS)
    assert fps > 0
    first = trace[0]
    cx, cy = float(first['centre_x']), float(first['centre_y'])
    side = report['anchor']['source_side']
    decode_rows = []
    with zipfile.ZipFile(ROOT / 'evidence/dry-eye/phone-review-0918/analysis-report.zip') as archive:
        for row in trace:
            time = int(row['requested_time_ms'])
            frame_index = round(time * fps / 1000)
            cap.set(cv2.CAP_PROP_POS_FRAMES, frame_index)
            ok, bgr = cap.read()
            if not ok:
                raise RuntimeError('Could not decode requested frame at ' + str(time))
            decoded_time = cap.get(cv2.CAP_PROP_POS_MSEC)
            rgb = cv2.cvtColor(cv2.resize(bgr, (720, 1280), interpolation=cv2.INTER_LINEAR), cv2.COLOR_BGR2RGB)
            gray = .299*rgb[:,:,0] + .587*rgb[:,:,1] + .114*rgb[:,:,2]
            registered = warp(gray, float(row['centre_x']), float(row['centre_y']), side*float(row['tracking_scale']), float(row['tracking_angle_degrees']))
            fixed = warp(gray, cx, cy, side, 0)
            for mode, image in [('registered', registered), ('fixed', fixed)]:
                image.astype('>f8').tofile(WORK / f'{mode}-{time}.bin')
            # Retain the exact phone pixels as an independent replay control.
            (WORK / f'phone_exact-{time}.bin').write_bytes(archive.read(f'sample-{time:05d}.bin'))
            decode_rows.append(dict(requested_time_ms=time, nominal_frame_index=frame_index, decoder_position_ms=decoded_time))
    cap.release()
    with (WORK / 'samples.csv').open('w', newline='') as f:
        writer=csv.writer(f)
        writer.writerow(['time','template_pass','x','y','correlation','scale','angle'])
        for row in trace:
            writer.writerow([row['requested_time_ms'],row['template_pass'],row['centre_x'],row['centre_y'],row['template_correlation'],row['tracking_scale'],row['tracking_angle_degrees']])
    with (OUT / 'motion-decoder-times.csv').open('w', newline='') as f:
        writer=csv.DictWriter(f,fieldnames=decode_rows[0].keys());writer.writeheader();writer.writerows(decode_rows)
    (WORK / 'EvidenceReplay.java').write_text(JAVA, encoding='utf-8')
    package = ROOT / 'pterygium/android_app/app/src/main/java/com/eyescreening/pterygium'
    classes = ['RingVideoTracker.java','VideoMotionCheck.java','TearSignalTimeline.java','TrackedTearSignal.java']
    jdk = Path(os.environ.get('JAVA_HOME', 'C:/Program Files/Java/jdk-23')) / 'bin'
    javac = str(jdk/'javac.exe') if (jdk/'javac.exe').exists() else 'javac'
    java = str(jdk/'java.exe') if (jdk/'java.exe').exists() else 'java'
    subprocess.run([javac,'-d',str(WORK),*[str(package/name) for name in classes],str(WORK/'EvidenceReplay.java')],check=True)
    subprocess.run([java,'-cp',str(WORK),'com.eyescreening.pterygium.EvidenceReplay',str(WORK),str(OUT)],check=True)
    results = {}
    for mode in ['registered','fixed','phone_exact']:
        item = next(csv.DictReader((OUT / f'motion-{mode}-result.csv').open()))
        item['detail'] = (OUT / f'motion-{mode}-detail.txt').read_text()
        results[mode] = {k: (None if v=='NaN' else float(v)) if k in ['interval_seconds','blink_seconds'] else v for k,v in item.items()}
    assert results['phone_exact']['kind']=='CHANGE' and results['phone_exact']['interval_seconds']==report['interval_seconds']
    write_json(OUT/'motion-comparison.json',dict(date='2026-11-28',source_video_sha256=report['source_sha256'],samples=len(trace),fps=fps,
        production_sources_sha256={p.relative_to(ROOT).as_posix(): hashlib.sha256(p.read_bytes()).hexdigest() for p in [ROOT/'pterygium/screening.py', *[package/name for name in classes]]},
        method='Same OpenCV-decoded frames; apply recorded phone translation/scale/rotation versus fixed crop, then run unchanged production Java signal, brightness and residual-motion checks.',
        frozen_parameters='Phone-recorded registration transforms and template-pass flags held fixed. Segmentation and tracker search are not refitted or rerun.',
        control='Exact exported double-precision phone crops replayed independently and required to reproduce 6.625 seconds.',results=results,
        scope='Offline controlled registration-application experiment on one existing recording, not a fresh Android capture or clinical validation.',
        limitations=['OpenCV frame selection and resizing differ from Android MediaMetadataRetriever; decoder times are exported.',
                    'Recorded template flags remain in both arms; turning off correction does not disable the downstream residual-motion or brightness safeguards.',
                    'A different outcome demonstrates algorithm sensitivity, not proof of tear-film breakup or better diagnostic accuracy.']))


if __name__ == '__main__':
    quality_check()
    motion_check()
