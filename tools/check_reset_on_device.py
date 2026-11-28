"""Exercise the real reset button on the fresh CI emulator after instrumentation finishes.
Never run this against a personal emulator: it intentionally deletes the target app's data.
"""
import subprocess,time,re,xml.etree.ElementTree as ET
PKG='au.edu.jcu.shiruichen.starlitatlas'
def adb(*args,check=True):return subprocess.run(['adb',*args],check=check,capture_output=True,text=True,timeout=30).stdout
size=adb('shell','wm','size');numbers=re.findall(r'(\d+)x(\d+)',size);w,h=map(int,numbers[-1])
def tree():
 adb('shell','uiautomator','dump','/sdcard/atlas-reset.xml')
 raw=adb('shell','cat','/sdcard/atlas-reset.xml');return ET.fromstring(raw[raw.index('<?xml'):])
def find(label,scrolls=12):
 for _ in range(scrolls):
  root=tree()
  for n in root.iter('node'):
   if n.get('text')==label and n.get('enabled')=='true':
    b=list(map(int,re.findall(r'\d+',n.get('bounds',''))))
    if len(b)==4 and b[2]>b[0] and b[3]>b[1]:return b
  adb('shell','input','swipe',str(w//2),str(int(h*.78)),str(w//2),str(int(h*.26)),'350');time.sleep(.5)
 raise AssertionError('Control not reachable: '+label)
def tap(label):
 a,b,c,d=find(label);adb('shell','input','tap',str((a+c)//2),str((b+d)//2));time.sleep(.8)
def launch():adb('shell','am','start','-n',PKG+'/.MainActivity');time.sleep(2)
launch();tap('Settings');tap('Privacy & data');tap('Reset all local app data')
assert any(n.get('text')=='Reset everything on this device?' for n in tree().iter('node'))
tap('Reset all data');time.sleep(2)
# Android clears files and closes the package as part of clearApplicationUserData().
launch();tap('Settings');tap('Privacy & data')
find('Your saved activity');find('0 quiz rounds • 0 saved answers');root=tree();texts='\n'.join(n.get('text','') for n in root.iter('node'))
assert '0 quiz rounds' in texts and '0 saved answers' in texts and '0 ISS challenges' in texts,texts
find('Additional local data');find('0 APOD favourites · 0 searched-area forecast entries');root=tree();texts='\n'.join(n.get('text','') for n in root.iter('node'))
assert '0 pattern rounds' in texts and '0 earned badges' in texts and '0 active dates' in texts,texts
assert '0 APOD favourites' in texts and '0 searched-area forecast entries' in texts,texts
print('DEVICE_RESET_OK: real confirmation reset completed; quiz, ISS, recognition, journal, favourites and forecast counts are empty after relaunch.')
