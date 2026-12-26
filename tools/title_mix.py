"""Render TapKugelbahn's first 12 seconds from its own 120 Hz GameHost trace.
Run from any directory with Python 3, NumPy and SoundFile.
Columns in title-events.txt = tick, SoundPool index, playback rate, gain.
"""
from pathlib import Path
import numpy as np
import soundfile as sf
ROOT = Path(__file__).resolve().parents[1]
sources = ROOT / "tools/intro"
(ROOT/"media").mkdir(exist_ok=True)
events = np.loadtxt(sources/"title-events.txt")
names = ["roll_loop","clack","xylo","ratchet","ding","drop"]
samples = [sf.read(sources/(name+".wav")) for name in names]
hz = 48000
interval = hz//120
n = hz*12
timeline = np.arange(n)/hz
mix = np.zeros((n,2))
returns = mix.copy()

def place(x,index,pan,send):
    b = min(n,index+len(x))
    lr = np.stack([np.sqrt(1-pan),np.sqrt(1+pan)],axis=-1)
    stem = x[:,None]*lr
    mix[index:b] += stem[:b-index]
    returns[index:b] += stem[:b-index]*send

# Carry the fractional playback position across successive rate changes.
flow = events[events[:,1]==0]
assert np.array_equal(flow[:,0],np.arange(1440))
x,sr = samples[0]
rate = np.repeat(flow[:,2],interval)
vol = np.repeat(flow[:,3],interval)
phase = (np.cumsum(rate)-rate)*sr/hz
roll = np.interp(phase,np.arange(len(x)),x,period=len(x))
place(.9*vol*roll,0,.91*np.sin(timeline*2.1-1.32+.75*np.sin(timeline*1.2)),.32)
i = 0
for tick,id,pitch,gain in events[events[:,1]!=0]:
    key = int(id)
    x,sr = samples[key]
    data = np.interp(np.arange(0,len(x),pitch*sr/hz),np.arange(len(x)),x)
    if key==2:
        side = [-.98,.92,-.73,.71,-.91,.99][i]
        pan = side*np.cos(np.minimum(1,np.arange(len(data))/hz/.42)*np.pi*.67)
        i += 1
    else:
        pan = .88*np.cos(tick*2.4)
    place(data*.9*gain,round(tick)*interval,pan,.75 if key==2 else .52)
# Keep the dry strikes intact and send their reflections to the opposite ear.
for sec,g,swap in [(.017,.16,True),(.037,.11,False),(.10833,.37,True),
                   (.21667,.24,False),(.325,.14,True),(.43333,.091,False),(.65,.065,True)]:
    lag=round(hz*sec)
    mix[lag:]+=returns[:-lag,::-1 if swap else 1]*g
mix *= (np.minimum(1,timeline/.012)*np.minimum(1,(12-timeline)/.16))[:,None]
mix=np.tanh(1.92*mix)
mix*=.856/np.abs(mix).max()
master=np.rint(mix*32767).astype("<i2")
master.tofile(ROOT/"app/src/main/res/raw/title_run.pcm")
sf.write(ROOT/"media/Title-Run.wav",master,hz)
print("L/R RMS",np.mean(mix*mix,axis=0)**.5,"correlation",np.corrcoef(mix.T)[0,1])
