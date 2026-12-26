"""Bake two independent, periodic scalar noise fields for the mobile GPU."""
import numpy as np
from pathlib import Path
rng=np.random.default_rng(1807)
def field(freq):
    grid=rng.standard_normal((freq,freq))
    f=np.arange(512)*freq/512
    i=f.astype(int)
    w=f-i
    w=w*w*(3-2*w)
    for _ in range(2):grid=((1-w)*grid[:,i]+w*grid[:,(i+1)%freq]).T
    return grid
def fbm():
    n=sum(field(4<<i)*.70**i for i in range(8))
    return np.clip(.5+.21*n/n.std(),0,1)
data=np.stack((fbm(),fbm()),-1)
np.rint(255*data).astype('uint8').tofile(Path(__file__).resolve().parents[2]/'app/src/main/assets/gl/field.bin')
