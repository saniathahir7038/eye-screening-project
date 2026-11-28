"""Validate this evidence package without running models or requiring a phone."""
from pathlib import Path
import collections
import csv
import hashlib
import json
import re
import zipfile

ROOT = Path(__file__).resolve().parent
checks = []
def check(ok, description):
    if not ok:
        raise ValueError(description)
    checks.append(description)

rows = list(csv.DictReader((ROOT/'checklist.csv').open(encoding='utf-8')))
check(len(rows) == 43 and len({r['id'] for r in rows}) == 43, '43 unique checklist requirements')
check(set(r['status'] for r in rows) <= {'Added', 'Partial', 'Pending', 'Missing'}, 'Explicit status on every requirement')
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
check(approved['permission']['public_repository_publication_confirmed_by_user'] is True, 'Public screenshot publication permission recorded')
approved_paths = set()
for record in approved['screenshots']:
    p = (ROOT/record['file']).resolve()
    check(p.is_relative_to(ROOT.resolve()) and p.is_file(), 'Approved screenshot path: '+record['file'])
    check(record['publication_permission_confirmed'] is True and hashlib.sha256(p.read_bytes()).hexdigest() == record['sha256'], 'Approved screenshot permission and hash: '+record['file'])
    approved_paths.add(p)
restricted = [p for p in ROOT.rglob('*') if p.is_file() and p.suffix.lower() in {'.jpg', '.jpeg', '.mp4', '.bin', '.apk'}]
check(all(p.resolve() in approved_paths for p in restricted), 'Only individually approved eye screenshots present; no other restricted media')
check(len(approved_paths) == len(approved['screenshots']) and len(approved_paths) > 0, 'Approved screenshot records are unique and match the files')
result = {'date': '2026-11-28', 'scope': 'Evidence integrity only; not clinical validation or a new model evaluation', 'checklist_items': len(rows), 'status_counts': dict(collections.Counter(r['status'] for r in rows)), 'checks_passed': len(checks), 'checks': checks}
(ROOT/'validation.json').write_text(json.dumps(result, indent=2)+'\n', encoding='utf-8')
print(json.dumps({k:v for k,v in result.items() if k != 'checks'}, indent=2))
