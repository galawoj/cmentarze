import sys, math, json
from vec import render, xml
from PIL import Image, ImageDraw
F=lambda v: ('%.2f'%v).rstrip('0').rstrip('.')
def P(pts): return ' '.join(F(x)+','+F(y) for x,y in pts)
def lerp(a,b,t): return (a[0]+(b[0]-a[0])*t, a[1]+(b[1]-a[1])*t)
def qpt(a,c,b,t): return ((1-t)**2*a[0]+2*(1-t)*t*c[0]+t*t*b[0], (1-t)**2*a[1]+2*(1-t)*t*c[1]+t*t*b[1])
def C(*pts): return 'C'+P(pts)

def wing(base_out, base_in, top_in, tip, ctrl, n=8, tooth=2.2, mirror=False, top_bulge=1.2):
    sgn = 1 if mirror else -1
    edge=[]; ribs=[]
    for i in range(n):
        t0=i/n; t1=(i+1)/n
        A=qpt(tip,ctrl,base_out,t0); B=qpt(tip,ctrl,base_out,t1)
        tw=tooth*(1-0.6*t0)
        M=lerp(A,B,0.15); M=(M[0]+sgn*tw, M[1]+0.8)
        N=lerp(A,B,0.6)
        edge += [A, M, N]; ribs.append((N,t0))
    edge.append(base_out)
    tm=lerp(top_in,tip,0.5); tm=(tm[0],tm[1]-top_bulge)
    shape='M'+P([base_in, top_in])+' Q'+P([tm, tip])+' L'+P(edge[1:])+' Z'
    rib=''
    for (p,t) in ribs[:-1]:
        q=lerp(top_in, base_in, t*0.92+0.05)
        q=lerp(p,q,0.72-0.3*t)
        w=0.6*(1-0.4*t)
        rib+='M'+P([(p[0],p[1]-w),(q[0],q[1]+0.35),(p[0],p[1]+w)])+' Z '
    return shape, rib

L_shape,L_rib = wing(base_out=(46.3,78), base_in=(50.6,78), top_in=(50.2,33.5), tip=(31,30), ctrl=(41,63))
R_shape,R_rib = wing(base_out=(61.7,78), base_in=(57.4,78), top_in=(57.8,32), tip=(77.5,28), ctrl=(67,63), mirror=True)

cx=54
def flame(top, bot, w):
    h=bot-top
    return ('M'+P([(cx,top)])+C((cx+w*0.25,top+h*0.25),(cx+w,top+h*0.45),(cx+w,top+h*0.7))
            +C((cx+w,top+h*0.88),(cx+w*0.55,bot),(cx,bot))
            +C((cx-w*0.55,bot),(cx-w,top+h*0.88),(cx-w,top+h*0.7))
            +C((cx-w,top+h*0.45),(cx-w*0.25,top+h*0.25),(cx,top))+' Z')
flame_out=flame(41.5,61,3.7)
flame_in=flame(49,60.2,1.9)
glow=flame(36,66,9.5)
lid=('M'+P([(cx-5.6,66.2),(cx+5.6,66.2),(cx+4.6,63.6),(cx-4.6,63.6)])+' Z '
     'M'+P([(cx-2.2,63.6),(cx+2.2,63.6),(cx+1.6,62.3),(cx-1.6,62.3)])+' Z')
body=('M'+P([(cx-5,66.8)])+C((cx-6.8,70.5),(cx-6.6,75),(cx-4.8,77.2))+' L'+P([(cx+4.8,77.2)])
      +C((cx+6.6,75),(cx+6.8,70.5),(cx+5,66.8))+' Z')
shine=('M'+P([(cx-3.2,68.3)])+C((cx-4.4,70.8),(cx-4.3,73.8),(cx-3.2,75.6))+' L'+P([(cx-2.2,75.6)])+C((cx-3.1,73.8),(cx-3.1,70.8),(cx-2.2,68.3))+' Z')
base=('M'+P([(cx-6.2,77.2),(cx+6.2,77.2),(cx+5.6,79.4),(cx-5.6,79.4)])+' Z')
ribbon=('M'+P([(36,82.2)])+C((44,79.4),(50,80.6),(56,81.4))+C((63,82.3),(68,82),(73,79.6))
        +' L'+P([(73.4,80.6)])+C((68.5,84),(62.5,84.3),(55.6,83.3))+C((49.5,82.4),(43,81.6),(36,82.2))+' Z')

PAL=dict(GOLD='#D6B575', GOLD_D='#8A6E44', RED='#A3313A', RED_L='#C9535B', LID='#D6B575', LID_D='#8A6E44',
         FL='#F2A443', FL_C='#FFF3D2', GLOW='#40F2A443', BG='#18202F')
def layers(p=PAL, rib=True, ribbonon=True):
    L=[dict(name='skrzydło lewe', fill=p['GOLD'], d=L_shape),
       dict(name='skrzydło prawe', fill=p['GOLD'], d=R_shape)]
    if rib: L+=[dict(name='żebra skrzydeł', fill=p['GOLD_D'], d=L_rib+R_rib)]
    if ribbonon: L+=[dict(name='wstęga', fill=p['GOLD'], d=ribbon)]
    L+=[dict(name='płomień', fill=p['FL'], d=flame_out),
        dict(name='jądro płomienia', fill=p['FL_C'], d=flame_in),
        dict(name='pokrywka znicza', fill=p['LID'], d=lid),
        dict(name='szkło znicza', fill=p['RED'], d=body),
        dict(name='refleks', fill=p['RED_L'], d=shine),
        dict(name='podstawa znicza', fill=p['LID_D'], d=base)]
    return L

def sheet(L, bg, out):
    big=render(L,size=540,bg=bg)
    d=ImageDraw.Draw(big); s=540/108
    for r,c in ((36,(255,0,0,255)),(33,(0,255,0,255))):
        d.ellipse([(54-r)*s,(54-r)*s,(54+r)*s,(54+r)*s],outline=c)
    sh=Image.new('RGBA',(540+20+216+20+96+20+48+20,540),(235,235,235,255))
    sh.paste(big,(0,0)); x=560
    for sz in (216,96,48):
        c=int(round(sz*108/72)); im=render(L,size=c,bg=bg); off=(c-sz)//2
        im=im.crop((off,off,off+sz,off+sz))
        m=Image.new('L',(sz,sz),0); ImageDraw.Draw(m).rounded_rectangle([0,0,sz-1,sz-1],radius=sz*0.3,fill=255)
        sh.paste(im,(x,0),m)
        m2=Image.new('L',(sz,sz),0); ImageDraw.Draw(m2).ellipse([0,0,sz-1,sz-1],fill=255)
        sh.paste(im,(x,sz+20),m2); x+=sz+20
    sh.save(out)

if __name__=='__main__':
    L=layers(); sheet(L,PAL['BG'],sys.argv[1])
    open(sys.argv[1].replace('.png','.xml'),'w',encoding='utf-8').write(xml(L))
