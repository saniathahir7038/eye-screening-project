"""Validate this evidence package without running models or requiring a phone."""
from pathlib import Path
import collections
import csv
import hashlib
import json
import re
import zipfile
from pathlib import PurePosixPath

ROOT = Path(__file__).resolve().parent
checks = []
def check(ok, description):
    if not ok:
        raise ValueError(description)
    checks.append(description)

rows = list(csv.DictReader((ROOT/'checklist.csv').open(encoding='utf-8')))
check(len(rows) == 43 and len({r['id'] for r in rows}) == 43, '43 unique checklist requirements')
check(set(r['status'] for r in rows) <= {'Added', 'Partial', 'Pending', 'Missing', 'Deferred'}, 'Explicit status on every requirement')
for p in ROOT.rglob('*.json'):
    json.loads(p.read_text(encoding='utf-8'))
check(True, 'All JSON files parse')
for record in json.loads((ROOT/'provenance.json').read_text()):
    if record['operation'] == 'byte-for-byte copy':
        p = ROOT/record['file']
        check(hashlib.sha256(p.read_bytes()).hexdigest() == record['source_sha256'], 'Copied source hash: '+record['file'])
for r in csv.DictReader((ROOT/'pterygium/metrics.csv').open()):
    tp, tn, fp, fn = (int(r[k]) for k in ['tp', 'tn', 'fp', 'fn'])
    check(tp+tn+fp+fn == int(r['n']), 'Confusion-count denominator: '+r['dataset']+' / '+r['model'])
    expected = dict(accuracy=(tp+tn)/(tp+tn+fp+fn), precision=tp/(tp+fp), recall=tp/(tp+fn), specificity=tn/(tn+fp), f1=2*tp/(2*tp+fp+fn))
    check(all(abs(float(r[k])-v) < 1e-12 for k, v in expected.items()), 'Metrics recompute from saved counts: '+r['dataset']+' / '+r['model'])
for folder in ['similarity-0917', 'brightness-guard-094', 'before-brightness-guard-093']:
    p = ROOT/'dry-eye'/folder
    d = json.loads((p/'report.json').read_text())
    trace = list(csv.DictReader((p/'trace.csv').open()))
    check(len(trace) == d['exported_samples'], 'Trace sample count: '+folder)
    archive = ROOT/'dry-eye'/('numeric-extract-'+folder+'.zip')
    with zipfile.ZipFile(archive, 'w', zipfile.ZIP_DEFLATED) as z:
        def put(name, data):
            info = zipfile.ZipInfo(name, date_time=(2026, 11, 26, 0, 0, 0))
            info.compress_type = zipfile.ZIP_DEFLATED
            z.writestr(info, data)
        for name in ['report.json', 'summary.txt', 'trace.csv']:
            put(name, (p/name).read_bytes())
        put('EXTRACT-NOT-ORIGINAL.txt', 'Numerical extract only. Original export eye media and binary crops are excluded. See ../provenance.json in the repository for original archive identification.\n')
    with zipfile.ZipFile(archive) as z:
        check(set(z.namelist()) == {'report.json', 'summary.txt', 'trace.csv', 'EXTRACT-NOT-ORIGINAL.txt'}, 'Numerical-only archive: '+folder)
for p in ROOT.rglob('*.md'):
    for target in re.findall(r'!?\[[^\]]*\]\(([^)]+)\)', p.read_text(encoding='utf-8')):
        if not target.startswith(('https:', 'http:', '#')):
            if (p.parent/target).resolve() == (ROOT/'validation.json').resolve():
                continue  # This report is written after all input checks pass.
            check((p.parent/target.split('#')[0]).exists(), 'Markdown link resolves: '+p.relative_to(ROOT).as_posix()+' -> '+target)
approved = json.loads((ROOT/'approved-media.json').read_text(encoding='utf-8'))
check(approved['permission']['public_repository_publication_confirmed_by_user'] is True, 'Public media publication permission recorded')
approved_paths = set()
for record in approved['screenshots']:
    p = (ROOT/record['file']).resolve()
    check(p.is_relative_to(ROOT.resolve()) and p.is_file(), 'Approved screenshot path: '+record['file'])
    check(record['publication_permission_confirmed'] is True and hashlib.sha256(p.read_bytes()).hexdigest() == record['sha256'], 'Approved screenshot permission and hash: '+record['file'])
    approved_paths.add(p)
restricted = [p for p in ROOT.rglob('*') if p.is_file() and p.suffix.lower() in {'.jpg', '.jpeg', '.mp4', '.bin', '.apk'}]
check(all(p.resolve() in approved_paths for p in restricted), 'Only individually authorized photographs, video and screenshots present')
check(len(approved_paths) == len(approved['screenshots']) and len(approved_paths) > 0, 'Approved screenshot records are unique and match the files')
archive_paths = set()
for record in approved.get('archives', []):
    p = (ROOT/record['file']).resolve()
    check(p.is_relative_to(ROOT.resolve()) and p.is_file(), 'Approved archive path: '+record['file'])
    check(record['publication_permission_confirmed'] is True and hashlib.sha256(p.read_bytes()).hexdigest() == record['sha256'], 'Approved media archive permission and hash: '+record['file'])
    with zipfile.ZipFile(p) as z:
        names = z.namelist()
        check(all(not PurePosixPath(n.replace('\\', '/')).is_absolute() and '..' not in PurePosixPath(n.replace('\\', '/')).parts for n in names), 'Archive member paths remain relative: '+record['file'])
        check(len(names) == len(set(names)) == record['member_count'], 'Archive member count and uniqueness: '+record['file'])
        check(z.testzip() is None, 'Original media archive CRC check: '+record['file'])
        check(not any(n.lower().endswith(('.mp4', '.mov', '.avi')) for n in names), 'Report archive has no undeclared original video')
        check(json.loads(z.read('report.json')) == json.loads((p.parent/'report.json').read_text(encoding='utf-8')), 'Archive report matches extracted report')
        if record['module'] == 'dry-eye':
            check(z.read('trace.csv') == (p.parent/'trace.csv').read_bytes(), 'Archive trace matches exact extracted bytes')
        elif record['module'] == 'keratoconus':
            check({'ring-mask.bin', 'axial.png', 'tangential.png', 'rings.png'} <= set(names), 'Keratoconus export includes masks and maps')
    archive_paths.add(p)
for p in ROOT.rglob('*.zip'):
    with zipfile.ZipFile(p) as z:
        contains_media = any(n.lower().endswith(('.png', '.jpg', '.jpeg', '.mp4', '.mov', '.bin')) for n in z.namelist())
        check(not contains_media or p.resolve() in archive_paths, 'Media-bearing ZIP is individually approved: '+p.relative_to(ROOT).as_posix())
for record in approved.get('supplementary_files', []):
    p = (ROOT/record['file']).resolve()
    check(p.is_relative_to(ROOT.resolve()) and p.is_file() and record['publication_permission_confirmed'] is True and hashlib.sha256(p.read_bytes()).hexdigest() == record['sha256'], 'Approved symptom text permission and hash: '+record['file'])
latest = ROOT/'dry-eye/phone-review-0918'
latest_report = json.loads((latest/'report.json').read_text(encoding='utf-8'))
latest_trace = list(csv.DictReader((latest/'trace.csv').open(encoding='utf-8')))
check(len(latest_trace) == latest_report['exported_samples'] == 206, 'New 0.9.18 report contains 206 trace samples')
check(latest_report['interval_seconds'] == 6.625 and latest_report['candidate_blink_seconds'] == 1, 'New report matches displayed dry-eye interval and blink candidate')
check((latest/'trace.csv').read_bytes() == (ROOT/'dry-eye/similarity-0917/trace.csv').read_bytes(), '0.9.18 trace is the same saved-video trace as 0.9.17; not an independent case')
video = ROOT/'dry-eye/original-video/dryeyesproof2.mp4'
check(hashlib.sha256(video.read_bytes()).hexdigest() == latest_report['source_sha256'], 'Original dry-eye MP4 matches the 0.9.18 report source SHA-256')
exports = json.loads((ROOT/'keratoconus/phone-exports/index.json').read_text(encoding='utf-8'))
check(len(exports['photos']) == len(exports['reports']) == 3, 'Three supplied photographs and three complete keratoconus exports indexed')
for record in exports['photos']:
    check(hashlib.sha256((ROOT/record['file']).read_bytes()).hexdigest() == record['sha256'], 'Indexed original photo hash: '+record['file'])
experiment_root = ROOT/'experiments'
quality_rows = list(csv.DictReader((experiment_root/'quality-comparison.csv').open(encoding='utf-8')))
check(len(quality_rows) == 12 and len({r['source'] for r in quality_rows}) == 4, 'Controlled quality experiment contains four matched reference/blur/dark triplets')
for condition, expected in [('reference', 4), ('blurred', 0), ('dark', 0)]:
    check(sum(r['condition'] == condition and r['accepted'] == 'True' for r in quality_rows) == expected, 'Controlled quality acceptance count: '+condition)
motion = json.loads((experiment_root/'motion-comparison.json').read_text(encoding='utf-8'))
check(motion['source_video_sha256'] == latest_report['source_sha256'] and motion['samples'] == 206, 'Motion comparison uses the same verified video and 206 sample requests')
check(motion['results']['phone_exact']['interval_seconds'] == motion['results']['registered']['interval_seconds'] == 6.625, 'Exact phone replay control and recorded-correction arm reproduce the 6.625-second interval')
check(motion['results']['fixed']['kind'] == 'INCONCLUSIVE' and motion['results']['fixed']['interval_seconds'] is None, 'Fixed-crop arm has no inferred interval')
for mode in ['registered', 'fixed', 'phone_exact']:
    check(len(list(csv.DictReader((experiment_root/f'motion-{mode}-trace.csv').open()))) == 206, 'Complete motion experiment trace: '+mode)
result = {'date': '2026-11-28', 'scope': 'Evidence integrity only; not clinical validation or a new model evaluation', 'checklist_items': len(rows), 'status_counts': dict(collections.Counter(r['status'] for r in rows)), 'checks_passed': len(checks), 'checks': checks}
(ROOT/'validation.json').write_text(json.dumps(result, indent=2)+'\n', encoding='utf-8')
print(json.dumps({k:v for k,v in result.items() if k != 'checks'}, indent=2))
