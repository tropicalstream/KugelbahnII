"""Edit the original TapKugelbahn samples into the 12 s intro. Needs numpy and soundfile."""
from pathlib import Path
import numpy as np
import soundfile as sf

ROOT = Path(__file__).resolve().parents[1]
(ROOT / "media").mkdir(exist_ok=True)
RATE = 48000
L = RATE * 12
mix = np.zeros((L,2))
sends = np.zeros_like(mix)
source = {f.stem: sf.read(f) for f in (ROOT / "tools/intro").glob("*.wav")}
# Original six SoundPool rates from the Xylophone stairs in Track.kt, before the 0.75 multiplier.
stairs = [1,1.122,1.26,1.335,1.498,1.682]

def slice_pcm(key, start=0, end=None, speed=1, cutoff=18000, ramp=0, tail=.022):
    a,sr=source[key]
    x=a[round(sr*start):None if end is None else round(sr*end)]
    if speed<0: x=x[::-1]
    t=np.arange(int(len(x)*RATE/(sr*abs(speed))))/RATE
    pos=(t+(.026*ramp)*(1-np.exp(-t/.026)))*sr*abs(speed)
    y=np.interp(pos,np.arange(len(x)),x,right=0)
    if cutoff<15000:
        spec=np.fft.rfft(y)
        f=np.fft.rfftfreq(len(y),1/RATE)
        y=np.fft.irfft(spec/(1+(f/cutoff)**6),len(y))
    y*=np.minimum(1,t/.001)*np.minimum(1,(t[-1]-t)/tail)
    return y/max(.00001,np.max(abs(y)))

def put(seconds,x,level,pan,send=0):
    i=round(seconds*RATE)
    if i>=L:return
    m=min(len(x),L-i)
    u=np.linspace(pan[0],pan[1],m) if isinstance(pan,tuple) else np.full(m,pan)
    y=x[:m,None]*level*np.stack([np.sqrt(.5-.5*u),np.sqrt(.5+.5*u)],axis=1)
    mix[i:i+m]+=y
    sends[i:i+m]+=y*send

# A rolling sweep and the full three-strike source introduce the staircase.
put(0,slice_pcm("roll_loop",speed=1.28,cutoff=4400,tail=.35),.16,(-1,1),.45)
put(.015,slice_pcm("xylo",speed=.75),.42,(-.93,.98),.74)
put(.724,slice_pcm("drop",0,.3,speed=.84),.36,.97,.74)
put(1.15,slice_pcm("ratchet",speed=-.6,tail=.025),.1,(1,-1),.4)
# Resample and sweep the original low knock for the kick, and use its sustained partial for bass.
kick=slice_pcm("drop",.036,.123,.078,cutoff=250,ramp=2.8,tail=.2)
kick*=np.exp(-np.arange(len(kick))/RATE*12)
kick/=np.max(abs(kick))
clap=slice_pcm("clack",0,.154,.68,cutoff=4600)
hat=slice_pcm("ratchet",.182,.27,1.35,cutoff=9300)
for j in range(4):
    at=2+2*j
    side=1 if j%2 else -1
    for b in ([0,1.5,2.5,3] if j==1 else [0,1,2,3]):
        put(at+b*.5,kick,.65,0)
    for b in [1,3]:
        put(at+b*.5,clap,.26,.27*side,.68)
        put(at+b*.5+.017,clap,.15,-.85*side,.45)
    for b in range(8):
        put(at+.125+.25*b,hat,.08 if b%2==0 else .14,side*(.94 if b%2 else -.94),.36)
    bass=slice_pcm("drop",.039,.11,.098*stairs[[0,3,5,4][j]],cutoff=270,tail=.16)
    for b in [.25,.75,1.25,1.625]:
        put(at+b,bass[:14000]*np.hanning(28000)[14000:],.258,0)
    for i,ratio in enumerate(stairs):
        p=side*(.99-i*.396) if j<2 else (-.97 if i%2==0 else .97)
        offset=[0,.25,.5,.75,1,1.25][i] if j%2==0 else [0,.375,.625,.875,1.375,1.5][i]
        put(at+offset,slice_pcm("xylo",0,.218,.75*ratio,cutoff=5300),.40,p,.9)
        if j>=2:
            put(at+offset+.029,slice_pcm("xylo",.225,.359,.375*ratio,cutoff=3100),.23,-p,.72)
    put(at+1.75,slice_pcm("ding",0,.35, .53+j*.094),.096,side*.91,.74)
for i in range(6):
    put(1.0+i*.125,slice_pcm("xylo",0,.16,.75*stairs[i]),.31,-.98+i*.392,.84)
put(9.06,slice_pcm("roll_loop",1.16,2.2,-1.05,cutoff=5200,tail=.03),.20,(1,-1),.6)
put(10,kick,.63,0)
put(10,slice_pcm("xylo",speed=.75),.54,(.94,-1),.85)
put(10.55,slice_pcm("ding",speed=.4),.11,(-.98,.97),.7)
# Tempo-synced ping pong and an asymmetric short room. No polarity cancellation trick.
for i,(delay,level) in enumerate([(.1875,.42),(.375,.265),(.5625,.154),(.75,.09),(1.125,.048)]):
    n=round(delay*RATE)
    mix[n:]+=sends[:-n,::-1 if i%2==0 else 1]*level
for n,level in [(1109,.091),(1801,.078),(2557,.055),(3719,.048),(4817,.043)]:
    mix[n:]+=sends[:-n,::-1]*level
mix[-RATE:]*=np.cos(np.linspace(0,np.pi*.5,RATE))[:,None]**2
# Spread the mechanical transients, keeping the kick and deepest harmonics centered.
side=(mix[:,0]-mix[:,1])*.5
freq=np.fft.rfftfreq(len(side),1/RATE)
spread=np.fft.irfft(np.fft.rfft(side)*(.84*(1-1/(1+(freq/210)**4))))
mix[:,0]+=spread
mix[:,1]-=spread
mix=np.tanh(1.54*mix)
mix*=.837/abs(mix).max()
master=np.rint(mix*32767).astype("<i2")
master.tofile(ROOT / 'media/Six-Steps.pcm')
sf.write(ROOT / 'media/Six-Steps.wav',master,RATE)
# Two short live voices for the six-bar staircase and the engine's exhaust stroke.
bar=slice_pcm('xylo',0,.225,.75,cutoff=6600,tail=.046)
chuff=slice_pcm('roll_loop',.47,1.2,1.58,cutoff=4800,tail=.18)
chuff*=np.exp(-np.arange(len(chuff))/RATE*7)
for name,a in [('bar',bar),('exhaust',chuff)]:
    np.round(28672*a).astype("<i2").tofile(ROOT / ('app/src/main/res/raw/'+name+'.pcm'))
print('RMS',np.mean(mix*mix,axis=0)**.5,'stereo correlation',np.corrcoef(mix.T)[0,1])
