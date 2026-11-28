"""Real reset-button journey on the fresh CI emulator after instrumentation.
Intentionally deletes target app data: never use a personal installation.
"""
import subprocess,time,re,xml.etree.ElementTree as ET
PKG='au.edu.jcu.shiruichen.starlitatlas'
def adb(*args):
 r=subprocess.run(['adb',*args],capture_output=True,text=True,timeout=30)
 if r.returncode:raise RuntimeError('ADB '+str(args)+': '+r.stdout+' '+r.stderr)
 return r.stdout
numbers=re.findall(r'(\d+)x(\d+)',adb('shell','wm','size'));w,h=map(int,numbers[-1])
def tree():
 adb('shell','uiautomator','dump','/sdcard/atlas-reset.xml')
 raw=adb('shell','cat','/sdcard/atlas-reset.xml');return ET.fromstring(raw[raw.index('<?xml'):])
def find_matching(predicate,description,scrolls=12):
 for _ in range(scrolls):
  for n in tree().iter('node'):
   if predicate(n) and n.get('enabled')=='true':
    bounds=list(map(int,re.findall(r'\d+',n.get('bounds',''))))
    if len(bounds)==4 and bounds[2]>bounds[0] and bounds[3]>bounds[1]:return bounds
  adb('shell','input','swipe',str(w//2),str(int(h*.78)),str(w//2),str(int(h*.26)),'350');time.sleep(.5)
 raise AssertionError('Control not reachable: '+description)
def find(label):return find_matching(lambda n:n.get('text')==label,label)
def tap_bounds(bounds):
 a,b,c,d=bounds;adb('shell','input','tap',str((a+c)//2),str((b+d)//2));time.sleep(.8)
def tap(label):tap_bounds(find(label))
def launch():adb('shell','am','start','-W','-n',PKG+'/.MainActivity');time.sleep(2)
launch()
# Create real data even if the instrumentation runner removed its earlier installation.
tap('Begin a four-question mission');tap('Start constellations')
for i in range(4):
 tap_bounds(find_matching(lambda n:n.get('class')=='android.widget.RadioButton','a quiz answer'))
 tap('Next question' if i<3 else 'Finish')
tap('Settings');tap('Privacy & data')
find_matching(lambda n:bool(re.match(r'[1-9]\d* quiz rounds',n.get('text',''))),'a saved quiz round')
print('DEVICE_RESET_SEEDED: a genuine completed quiz is present before reset.')
tap('Reset all local app data')
assert any(n.get('text')=='Reset everything on this device?' for n in tree().iter('node'))
tap('Reset all data');time.sleep(2)
launch();tap('Settings');tap('Privacy & data')
find('0 quiz rounds • 0 saved answers');root=tree();texts='\n'.join(n.get('text','') for n in root.iter('node'))
assert '0 ISS challenges' in texts,texts
find('0 APOD favourites · 0 searched-area forecast entries');root=tree();texts='\n'.join(n.get('text','') for n in root.iter('node'))
assert '0 pattern rounds' in texts and '0 earned badges' in texts and '0 active dates' in texts,texts
tap('Progress');find('Foreground learning time: 0m 0s')
print('DEVICE_RESET_OK: real reset confirmed; saved quiz, ISS, recognition, journal, favourites, forecasts and foreground time are empty after relaunch.')
