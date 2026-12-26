"""Prepare the game-only score and mono emitters at native mix rate. Run with Python + numpy + soundfile."""
from pathlib import Path
import numpy as np
import soundfile as sf

here=Path(__file__).resolve().parent
raw=here.parents[1]/"app/src/main/res/raw"
rate=48000
def read(name):
    x,s=sf.read(here/name)
    assert s==rate and x.shape[1]==2
    return x

def save(name,x):
    assert np.isfinite(x).all() and abs(x).max() < 1
    (x*32767).round().astype('<i2').tofile(raw/(name+'.pcm'))

# An overlap in the sustain before the first pulse keeps the loop click-free.
music=read("odyssey.wav")
n=round(.032*rate)
f=np.linspace(0,np.pi/2,n)[:,None]
music[:n]=music[:n]*np.sin(f)+music[-n:]*np.cos(f)
music=music[:-n]
side=(music[:,0]-music[:,1])*.075
music+=np.stack((side,-side),1)
save("odyssey",music*min(.119/music.std(),.91/abs(music).max()))

take=read('fx.wav').mean(axis=1)
def cut(start,end):
    return take[round(start*rate):round(end*rate)]
def clock(sec):
    return np.arange(round(sec*rate))/rate
def effect(name,x,peak=.72):
    t=np.arange(len(x))/rate
    ramp=np.minimum(1,t/.0018)*np.minimum(1,t[::-1]/min(.055,len(t)/rate*.23))
    x=(x-x.mean())*ramp
    save(name,x*peak/max(abs(x)))

# Direct cuts from the original Sound effects session.
effect('laser',cut(.029,1.42))
effect('race',cut(3.97,7.12))
# Lower, reversed beam feeding a second dry beam.
x=cut(9.97,11.25)
effect('warp',np.r_[x[::-1],x]*.65+np.r_[x,np.zeros_like(x)]*.35)
# Short hardware-like event signals. Phase is integrated for sweeps.
def phase(hz):return np.cumsum(hz)*(np.pi*2/rate)
def chip(p):return np.sin(p)+.31*np.sin(3*p)+.135*np.sin(5*p)
t=clock(.135)
effect('bat',chip(t*2*np.pi*482)*np.exp(-t*12),.56)
t=clock(.295)
effect('jump',chip(phase(268+990*t**.69+28*np.sin(t*24)))*np.exp(-3*t),.61)
t=clock(.42)
effect('token',np.sin(phase(988+494*(t>.061)))*np.exp(-7*t)+.27*np.sin(2*np.pi*t*2964)*np.exp(-13*t),.61)
t=clock(.53)
effect('packet',np.sin(t*3640+2.7*np.sin(t*8003)*np.exp(-t*11))*np.exp(-9*t),.7)
t=clock(.24)
rng=np.random.default_rng(1962)
noise=np.repeat(rng.standard_normal(len(t)//8),8)
effect('place',(.34*noise+chip(phase(86+268*np.exp(-32*t))))*np.exp(-17*t))
t=clock(.99)
effect('credit',(np.sin(phase(528+210*(1-np.exp(-6*t)))+np.sin(t*13700)*np.exp(-8*t))+ .6*np.sin(phase(810+290*(1-np.exp(-4*t)))))*np.exp(-3*t),.73)
