from PIL import Image
import numpy as np, json, sys
sys.path.insert(0,'/home/user/1234/fixed')
U='/tmp/arena-coding-uploads/'
OUT='/home/user/1234/fixed/'

src=Image.open(U+'image-2.png').convert('RGB')
PROTO_ROWS=(12,29); PREFIX_X=148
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
        if T<40: continue
        gc=np.where(g[max(0,T-4):T+17,3:260].any(axis=0))[0]
        if not len(gc) or gc.max()-gc.min()+1<100: continue
        lines.append((T,int(gc.max()-gc.min()+1)))
    if not lines: return a,None,[]
    s=float(np.median([w/REF_GREEN_W for _,w in lines]))
    pre=rescale(prefix,s); ph,pw,_=pre.shape
    out=a.astype(np.float32).copy(); used=[]
    for T,w in lines:
        band=slice(max(0,T-4),min(H,T+14))
        cy=CYAN(a[band,:]); tail=None
        ccols=np.where(cy.any(axis=0))[0]
        if len(ccols):
            x0,x1=int(ccols.min()),int(ccols.max())+1
            if x1-x0<=210 and x0>160:
                rr=np.where(cy[:,x0:x1].any(axis=1))[0]
                ty0,ty1=band.start+int(rr.min()),band.start+int(rr.max())+1
                tail=(a[ty0:ty1,x0:x1].astype(np.float32),ty0,x0)
        allb=np.where(BRIGHT(a[band,:915]).any(axis=0))[0]
        erase_to=(int(allb.max())+2 if len(allb) else 320)+8
        erase_to=min(erase_to, 912)          # не задевать полосу прокрутки у правого края
        y0e=max(0,T-7); y1e=min(H,T+15); x1e=min(erase_to,W-3)
        # фон строки: берём вне зоны стирания (там фон/разделитель окна)
        tail_cols=list(range(x1e+3, min(W,920)))
        head_cols=list(range(0,2))
        for yy in range(y0e,y1e):
            cols_bg=tail_cols if len(tail_cols)>=5 else head_cols
            bg=np.median(a[yy, cols_bg, :], axis=0) if cols_bg else np.zeros(3)
            out[yy, 2:x1e, :]=bg
        dy=max(0,int(round(T+PROTO_TOP_OFFSET*s))); dx=3
        hh=min(ph,H-dy); ww=min(pw,W-dx)
        out[dy:dy+hh,dx:dx+ww]=np.clip(pre[:hh,:ww],0,255)
        if tail is not None:
            tl,ty0,_=tail
            tx=dx+int(round((PREFIX_X-3)*s))
            w2=min(tl.shape[1],W-tx)
            out[ty0:ty0+tl.shape[0],tx:tx+w2]=tl[:,:w2]
        used.append(T)
    return out,s,used

