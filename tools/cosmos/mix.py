"""Render Light Years stereo score and spatial emitters. Requires numpy and soundfile."""
from pathlib import Path
import numpy as np
import soundfile as sf
root=Path(__file__).resolve().parent
raw=root.parents[1]/"app/src/main/res/raw"
def read(name):
    x,s=sf.read(root/(name+'.wav'))
    assert s==48000
    return x
def render(name,x,level,fade=.1):
    f=min(len(x)//2,int(48000*fade))
    r=np.sin(np.linspace(0,np.pi/2,f))**2
    if x.ndim==2:r=r[:,None]
    x[:f]*=r
    x[-f:]*=1-r
    (32767*level*x/max(abs(x).max(),1e-4)).round().astype('<i2').tofile(raw/(name+'.pcm'))
x=read('score')[:49*48000]
# Bring the opening celesta forward without hard limiting the brass.
rms=np.sqrt((x.reshape(49,-1)**2).mean(1))
gain=np.interp(np.arange(len(x))/48000,np.arange(49)+.5,np.clip((.08/rms)**.58,.65,1.58))
render('lightyears',(x*gain[:,None])[:round(48.850076111*48000)],.84,.32)
s=read('signals').mean(axis=1)
render('gravity',s[23040:153600],.80)
render('stardust',s[403200:],.62,.26)
# An audible 30 Hz train of filtered clicks represents the Crab pulsar's spin.
t=np.arange(86400)/48000
p=t%(1/30)
pulse=np.sin(2*np.pi*910*p)+.34*np.sin(2*np.pi*1740*p)
render('pulsar',pulse*np.exp(-p*310)*np.sin(2*np.pi*.278*t),.62,.12)
