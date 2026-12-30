"""Run on a fresh, disposable Pixel 9a emulator only. Requires wire.py and installed debug APK."""
import os
import re
import sqlite3
import subprocess
import tempfile
import time
import xml.etree.ElementTree as ET
from pathlib import Path

assert os.environ['ANDROID_SERIAL'].startswith('emulator-')
pkg = 'dev.briefly'
flag = Path('work/publish')
flag.parent.mkdir(exist_ok=True)
assert not flag.exists()


def adb(*args):
    return subprocess.check_output(['adb', *args])


def shell(*args):
    return adb('shell', *args).decode().strip()


def wait_for(check, seconds=30):
    deadline = time.monotonic() + seconds
    while time.monotonic() < deadline:
        value = check()
        if value:
            return value
        time.sleep(1)
    raise AssertionError(check)


def find(text):
    shell('uiautomator', 'dump', '/sdcard/briefly.xml')
    root = ET.fromstring(adb('exec-out', 'cat', '/sdcard/briefly.xml'))
    for node in root.iter('node'):
        if text in node.get('text', ''):
            return node.attrib
    return None


def click(text):
    node = wait_for(lambda: find(text))
    x, y, right, bottom = map(int, re.findall(r'\d+', node['bounds']))
    shell('input', 'tap', str((x + right) // 2), str((y + bottom) // 2))


def query(path, sql):
    with tempfile.TemporaryDirectory() as folder:
        db = Path(folder) / 'copy'
        for suffix in ['', '-wal']:
            source = path + suffix
            if shell('run-as', pkg, 'ls', source) == source:
                Path(str(db) + suffix).write_bytes(adb('exec-out', 'run-as', pkg, 'cat', source))
        with sqlite3.connect(db) as connection:
            return connection.execute(sql).fetchone()


def snapshot():
    return query('databases/news', 'SELECT count(*), count(distinct id), max(id), '
                 '(SELECT count(*) FROM Saved WHERE id=18) FROM Story')


def job():
    return query('no_backup/androidx.work.workdb',
                 "SELECT state FROM WorkSpec JOIN WorkName ON id=work_spec_id WHERE name='catch-up'")


def launch():
    return shell('am', 'start', '-W', '-n', pkg + '/.MainActivity')


title = 'The river ferry returns'
print(launch())
wait_for(lambda: find(title))
Path('work/feed.png').write_bytes(adb('exec-out', 'screencap', '-p'))
click(title)
body = wait_for(lambda: find('permanent timetable'))['text']
click('Save')
wait_for(lambda: find('Remove'))
click('Back')
for _ in range(14):
    if find('second life for rooftop'):
        break
    shell('input swipe 550 1880 550 630 420')
else:
    raise AssertionError('Last story missing')
print('online', snapshot())
assert snapshot() == (18, 18, 18, 1)
try:
    shell('cmd connectivity airplane-mode enable')
    shell('svc wifi disable')
    shell('svc data disable')
    time.sleep(4)
    assert shell("cmd connectivity airplane-mode") == "enabled"
    shell('am', 'force-stop', pkg)
    print(launch())
    click('Saved')
    wait_for(lambda: find(title))
    Path('work/saved.png').write_bytes(adb('exec-out', 'screencap', '-p'))
    click(title)
    assert wait_for(lambda: find('permanent timetable'))['text'] == body
    print('offline identical body', len(body), snapshot(), 'worker', job())
    assert job() == (0,)
    Path('work/offline.png').write_bytes(adb('exec-out', 'screencap', '-p'))
    shell('input keyevent HOME')
    flag.touch()
    time.sleep(3)
    assert snapshot() == (18, 18, 18, 1)
finally:
    start = time.monotonic()
    shell('cmd connectivity airplane-mode disable')
    shell('svc wifi enable')
    shell('svc data enable')
wait_for(lambda: job() == (2,), 150)
print('background recovery seconds', round(time.monotonic() - start, 2), snapshot())
assert snapshot() == (19, 19, 19, 1)
shell('am', 'force-stop', pkg)
print(launch())
wait_for(lambda: find('Footbridge opens'))
time.sleep(3)
print('replay', snapshot())
assert snapshot() == (19, 19, 19, 1)
