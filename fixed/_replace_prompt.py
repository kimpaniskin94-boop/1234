from PIL import Image
import numpy as np, os, json, shutil

U='/tmp/arena-coding-uploads/'
OUT='/home/user/1234/fixed/'
os.makedirs(OUT,exist_ok=True)

src=Image.open(U+'image-2.png').convert('RGB')
PREFIX_X=148; PROTO_ROWS=(12,29)
prefix=np.array(src.crop((0,PROTO_ROWS[0],PREFIX_X,PROTO_ROWS[1]))).astype(np.float32)
prefix[prefix.max(axis=2)<22]=0
PROTO_TOP_OFFSET=PROTO_ROWS[0]-14
REF_GREEN_W=198

def rescale(f,s):
    if abs(s-1)<1e-3: return f.copy()
    lin=(f/255.0)**2.2; h,w,_=lin.shape
    ch=[np.array(Image.fromarray(lin[:,:,c]).resize((max(1,int(round(w*s))),max(1,int(round(h*s)))),Image.LANCZOS)) for c in range(3)]
    return (np.clip(np.stack(ch,axis=2),0,1)**(1/2.2))*255.0

GREEN=lambda a:(a[:,:,1]>60)&(a[:,:,1]>a[:,:,0]+40)&(a[:,:,1]>a[:,:,2]+40)
CYAN =lambda a:(a[:,:,2]>70)&(a[:,:,1]>70)&(a[:,:,2]>=a[:,:,0]+55)&(a[:,:,1]>=a[:,:,0]+50)
MAG  =lambda a:(a[:,:,0]>50)&(a[:,:,2]>50)&(a[:,:,0]>a[:,:,1]+30)&(a[:,:,2]>a[:,:,1]+20)
BRIGHT=lambda a:a.max(axis=2)>55

def process(a):
    H,W,_=a.shape
    g=GREEN(a)
    prof=g[:,:260].sum(axis=1)
    runs=[];inr=False
    for y,v in enumerate(prof):
        if v>0 and not inr: st=y;inr=True
        if v==0 and inr: runs.append((st,y-1));inr=False
    if inr: runs.append((st,len(prof)-1))
    lines=[]
    for (y0,y1) in runs:
        sub=BRIGHT(a[y0-4:y1+4,3:13]); rr=np.where(sub.any(axis=1))[0]
        if not len(rr): continue
        T=int(y0-4+rr.min())
        if T<45: continue
        gc=np.where(g[max(0,T-4):T+17,3:260].any(axis=0))[0]
        if not len(gc) or gc.max()-gc.min()+1<100: continue
        lines.append((T,int(gc.max()-gc.min()+1)))
    if not lines: return a,None,[]
    s=float(np.median([w/REF_GREEN_W for _,w in lines]))
    pre=rescale(prefix,s); ph,pw,_=pre.shape
    out=a.astype(np.float32).copy(); used=[]
    for T,w in lines:
        band=slice(max(0,T-4),min(H,T+14))
        cy=CYAN(a[band,:]); cm=CYAN(a[band,:])|MAG(a[band,:])
        ccols=np.where(cy.any(axis=0))[0]
        tail=None; erase_to=None
        if len(ccols):
            x0,x1=int(ccols.min()),int(ccols.max())+1
            if x1-x0<=210 and x0>160:                 # компактный хвост-ветка/HEAD
                rr=np.where(cy[:,x0:x1].any(axis=1))[0]
                ty0,ty1=band.start+int(rr.min()),band.start+int(rr.max())+1
                tail=(a[ty0:ty1,x0:x1].astype(np.float32),ty0,x0)
        allb=np.where(BRIGHT(a[band,:]).any(axis=0))[0]
        erase_to=(int(allb.max())+2 if len(allb) else 320)+8
        out[max(0,T-7):min(H,T+15), 2:min(erase_to,W-3)]=0
        dy=max(0,int(round(T+PROTO_TOP_OFFSET*s))); dx=3
        hh=min(ph,H-dy); ww=min(pw,W-dx)
        out[dy:dy+hh,dx:dx+ww]=np.clip(pre[:hh,:ww],0,255)
        if tail is not None:
            tl,ty0,_=tail
            tx=dx+int(round((PREFIX_X-3)*s))          # сразу за новым префиксом
            w2=min(tl.shape[1],W-tx)
            out[ty0:ty0+tl.shape[0],tx:tx+w2]=tl[:,:w2]
        used.append(T)
    return out,s,used

rep={}
for n in range(1,22):
    im=Image.open(U+f'image-{n}.png').convert('RGB')
    a=np.array(im).astype(int)
    out,s,used=process(a)
    if s is None:
        rep[n]='untouched'; shutil.copy(U+f'image-{n}.png',OUT+f'image-{n}-fixed.png'); continue
    Image.fromarray(np.clip(out,0,255).astype('uint8')).save(OUT+f'image-{n}-fixed.png')
    rep[n]=dict(s=round(s,3),lines=used)
print(json.dumps(rep,default=int))
