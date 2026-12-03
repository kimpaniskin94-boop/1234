import sys; sys.path.insert(0,'/tmp')
import numpy as np
import names_final as nf

XLIM=932

def line_info(a,y0,y1):
    ink=a[:,:XLIM].max(axis=2)>45
    cols=np.where(ink[y0:y1+1].any(axis=0))[0]
    if not len(cols): return None
    return int(cols.max())

def bracket_ok(a, y, x, h=14):
    ink=a.max(axis=2)>45
    if y+h>a.shape[0]: return False
    for xx in range(max(0,x-2), min(a.shape[1]-5, x+4)):
        if ink[y:y+h, xx].mean()<0.8: continue
        if ink[y+4:y+h-4, xx+1:xx+4].any(): continue
        return True
    return False

def best_fit(a,y0,y1,xr,kind,old):
    best=None
    for pitch in np.arange(8.2,10.01,0.1):
        arr=nf.render(old,pitch); h,w=arr.shape
        x0=xr-w+1
        for dy in (-2,-1,0,1,2):
            yy=y0+dy
            if yy<0 or yy+h>a.shape[0]: continue
            tgt=a[yy:yy+h, x0:x0+w].mean(axis=2)/255.0
            if tgt.shape!=arr.shape: continue
            m=arr>0.10
            e=float(np.abs(tgt[m]-arr[m]).mean())
            if best is None or e<best['err']:
                best=dict(err=e,kind=kind,pitch=float(pitch),x0=int(x0),x1=int(xr),y=int(yy),h=h,w=w)
    return best

def detect(a):
    out=[]
    for (y0,y1) in nf.line_runs(a):
        xr=line_info(a,y0,y1)
        if xr is None: continue
        f=best_fit(a,y0,y1,xr,'full',nf.FULL)
        s=best_fit(a,y0,y1,xr,'short',nf.SHORT)
        if f is None or s is None: continue
        pick = f if f['err']<=0.315 else s
        if pick['err']>0.315: continue
        if not bracket_ok(a, pick['y'], pick['x0']): continue
        box=a[pick['y']:pick['y']+pick['h'], pick['x0']:pick['x1']+1].max(axis=2)
        cov=(box>45).sum(axis=1)
        rows=np.where(cov>=0.4*cov.max())[0]
        pick['base']=pick['y']+int(rows.max())+1
        yy0=max(0,pick['y']-3); yy1=min(a.shape[0],pick['y']+pick['h']+3)
        reg=a[yy0:yy1, pick['x0']:pick['x1']+3].max(axis=2)
        rows_=np.where((reg>45).any(axis=1))[0]; cols_=np.where((reg>45).any(axis=0))[0]
        pick['ink_y0']=yy0+int(rows_.min()); pick['ink_y1']=yy0+int(rows_.max())
        pick['ink_x0']=pick['x0']+int(cols_.min()); pick['ink_x1']=pick['x0']+int(cols_.max())
        pick['err']=round(pick['err'],3)
        out.append(pick)
    return out
