from PIL import Image, ImageDraw, ImageFont, ImageFilter
import numpy as np

FONT='/tmp/casc/cascadia-code-main/sources/vtt_data/CascadiaCode_VTT.ttf'
ADV_R=1200/2048
SS=8

def render(text,pitch):
    size=pitch/ADV_R
    f=ImageFont.truetype(FONT,int(round(size*SS)))
    asc,desc=f.getmetrics()
    W=int(f.getlength(text))+6*SS; H=asc+desc+6*SS
    img=Image.new('L',(W,H),0)
    ImageDraw.Draw(img).text((3*SS,3*SS+asc),text,font=f,fill=255,anchor='ls')
    a=np.array(img); ys,xs=np.where(a>0)
    crop=a[ys.min():ys.max()+1, xs.min():xs.max()+1]
    w=int(round(crop.shape[1]/SS)); h=int(round(crop.shape[0]/SS))
    im=Image.fromarray(crop).resize((w,h),Image.LANCZOS)
    im=im.filter(ImageFilter.GaussianBlur(0.35))
    return np.array(im).astype(np.float32)/255.0

def line_runs(a,xlim=930):
    ink=a[:,:xlim].max(axis=2)>45
    prof=ink.sum(axis=1)
    runs=[];inr=False
    for y,v in enumerate(prof):
        if v>2 and not inr: st=y;inr=True
        if v<=2 and inr: runs.append((st,y-1));inr=False
    if inr: runs.append((st,len(prof)-1))
    return [(y0,y1) for (y0,y1) in runs if 11<=(y1-y0+1)<=20]

FULL='[Попов Алексей]'; SHORT='[Алексей]'
NEWFULL='[Панишкин Ким]'; NEWSHORT='[Ким]'

def fit_line(a,y0,y1):
    """возвращает лучшую гипотезу для строки: dict(kind,x0,x1,pitch,err)"""
    ink=a[:,:930].max(axis=2)>45
    cols=np.where(ink[y0:y1+1].any(axis=0))[0]
    if not len(cols): return None
    xr=int(cols.max())
    gray=a[:,:930].mean(axis=2)
    best=None
    for kind,old in (('full',FULL),('short',SHORT)):
        for pitch in np.arange(8.2,10.01,0.1):
            arr=render(old,pitch)
            h,w=arr.shape
            x0=xr-w+1
            # вертикальное выравнивание: по низу чернил
            for dy in (-3,-2,-1,0,1,2,3):
                yy=y0+dy
                if yy<0 or yy+h>a.shape[0]: continue
                tgt=gray[yy:yy+h, x0:x0+w]
                if tgt.shape!=arr.shape: continue
                m=arr>0.08
                if m.sum()==0: continue
                err=float(np.abs(tgt[m]/255.0-arr[m]).mean())
                if best is None or err<best['err']:
                    best=dict(kind=kind,x0=int(x0),x1=xr,y=yy,h=h,w=w,pitch=float(pitch),err=err)
    return best

def apply(a,det):
    out=a.astype(np.float32).copy()
    y,x0,w,h=det['y'],det['x0'],det['w'],det['h']
    iy0,ix0,iy1,ix1=det['ink_y0'],det['ink_x0'],det['ink_y1'],det['ink_x1']
    # цвет обычного текста строки (слева от поля)
    body=out[y:y+h, max(0,ix0-260):max(0,ix0-25)].reshape(-1,3)
    br=body.max(axis=1)
    col=body[br>=np.percentile(br,97)].mean(axis=0) if len(br) else np.array([168,182,175],np.float32)
    new=NEWFULL if det['kind']=='full' else NEWSHORT
    arr=render(new,det['pitch'])
    h0,w0=arr.shape
    hh,w0h=h0,w0
    ww=w0h
    if hh>iy1-iy0+1+2:                     # не влезает в поле — чуть сжать по высоте
        hh=iy1-iy0+1; ww=max(1,int(round(w0*hh/h0)))
        arr=np.array(Image.fromarray((arr*255).astype('uint8')).resize((ww,hh),Image.LANCZOS)).astype(np.float32)/255.0
    # стираем ровно поле (скобки + пробелы вокруг)
    out[max(0,y-1):y+h+2, max(0,x0-1):x0+w+2]=0
    for c in range(3):
        dx=-0.35 if c==0 else (0.35 if c==2 else 0.0)
        ch=arr
        if dx:
            ch=np.array(Image.fromarray((ch*255).astype('uint8')).transform((ww,hh),Image.AFFINE,(1,0,-dx,0,1,0),resample=Image.BILINEAR)).astype(np.float32)/255.0
        y1=min(out.shape[0], iy0+hh); x1=min(out.shape[1], ix0+ww)
        seg=ch[:y1-iy0, :x1-ix0]
        out[iy0:y1, ix0:x1, c]=np.maximum(out[iy0:y1, ix0:x1, c], seg*col[c]*1.03)
    return out
