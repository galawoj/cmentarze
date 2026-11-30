# Mini-renderer for Android-vector-like paths (M L C Q Z H V absolute), evenOdd/nonZero via masks.
import re, numpy as np
from PIL import Image, ImageDraw
TOK=re.compile(r'[MLCQZHVmlcqzhv]|-?\d*\.?\d+(?:e-?\d+)?')
def parse(d):
    t=TOK.findall(d); i=0; subs=[]; cur=[]; x=y=0; cmd=None; sx=sy=0
    def num():
        nonlocal i; v=float(t[i]); i+=1; return v
    while i<len(t):
        if t[i].isalpha(): cmd=t[i]; i+=1
        if cmd in 'Mm':
            nx,ny=num(),num()
            if cmd=='m': nx+=x; ny+=y
            if cur: subs.append(cur)
            cur=[(nx,ny)]; x,y=nx,ny; sx,sy=x,y; cmd='L' if cmd=='M' else 'l'
        elif cmd in 'Ll':
            nx,ny=num(),num()
            if cmd=='l': nx+=x; ny+=y
            cur.append((nx,ny)); x,y=nx,ny
        elif cmd in 'Hh':
            nx=num(); nx = nx+x if cmd=='h' else nx; cur.append((nx,y)); x=nx
        elif cmd in 'Vv':
            ny=num(); ny = ny+y if cmd=='v' else ny; cur.append((x,ny)); y=ny
        elif cmd in 'Cc':
            p=[num() for _ in range(6)]
            if cmd=='c': p=[p[0]+x,p[1]+y,p[2]+x,p[3]+y,p[4]+x,p[5]+y]
            for k in range(1,25):
                s=k/24; a=(1-s)**3; b=3*(1-s)**2*s; c=3*(1-s)*s*s; e=s**3
                cur.append((a*x+b*p[0]+c*p[2]+e*p[4], a*y+b*p[1]+c*p[3]+e*p[5]))
            x,y=p[4],p[5]
        elif cmd in 'Qq':
            p=[num() for _ in range(4)]
            if cmd=='q': p=[p[0]+x,p[1]+y,p[2]+x,p[3]+y]
            for k in range(1,25):
                s=k/24; a=(1-s)**2; b=2*(1-s)*s; e=s*s
                cur.append((a*x+b*p[0]+e*p[2], a*y+b*p[1]+e*p[3]))
            x,y=p[2],p[3]
        elif cmd in 'Zz':
            if cur: subs.append(cur); cur=[]
            x,y=sx,sy; cmd=None
            if i<len(t) and not t[i].isalpha(): raise ValueError('num after Z')
    if cur: subs.append(cur)
    return subs
def hexrgba(c):
    c=c.lstrip('#')
    if len(c)==6: c='FF'+c
    return (int(c[2:4],16),int(c[4:6],16),int(c[6:8],16),int(c[0:2],16))
def render(layers,size=512,bg=None,ss=3,clip_circle=False):
    S=size*ss; k=S/108
    img=np.zeros((S,S,4),float)
    if bg: img[:]=np.array(hexrgba(bg),float)/255
    for L in layers:
        mask=np.zeros((S,S),bool)
        for sub in parse(L['d']):
            m=Image.new('1',(S,S),0); ImageDraw.Draw(m).polygon([(px*k,py*k) for px,py in sub],fill=1)
            mask ^= np.array(m)
        col=np.array(hexrgba(L['fill']),float)/255
        a=col[3]*mask[...,None]
        img[...,:3]=img[...,:3]*(1-a)+col[:3]*a
        img[...,3:]=img[...,3:]*(1-a)+a
    if clip_circle:
        yy,xx=np.mgrid[0:S,0:S]; r=S*0.5*(72/108)*1.0
        img[(xx-S/2)**2+(yy-S/2)**2>(S/2*(66/108)/(66/108))**2*1.0]*=1
    im=Image.fromarray((img*255).astype('uint8'),'RGBA').resize((size,size),Image.LANCZOS)
    return im
def xml(layers,comment=''):
    out=['<?xml version="1.0" encoding="utf-8"?>']
    if comment: out.append('<!-- %s -->'%comment)
    out.append('<vector xmlns:android="http://schemas.android.com/apk/res/android"\n    android:width="108dp"\n    android:height="108dp"\n    android:viewportWidth="108"\n    android:viewportHeight="108">')
    for L in layers:
        if L.get('name'): out.append('    <!-- %s -->'%L['name'])
        out.append('    <path\n        android:fillColor="#%s"\n        android:fillType="evenOdd"\n        android:pathData="%s" />'%(L['fill'].lstrip('#') if len(L['fill'].lstrip('#'))==8 else 'FF'+L['fill'].lstrip('#'),L['d']))
    out.append('</vector>')
    return '\n'.join(out)+'\n'
