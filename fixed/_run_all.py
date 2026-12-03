import sys; sys.path.insert(0,'/tmp')
import numpy as np, json
from PIL import Image
import names_final as nf, name_detect as nd
from prompt_step import process as prompt_process

U='/tmp/arena-coding-uploads/'; OUT='/home/user/1234/fixed/'
rep={}
for n in range(23,34):
    a0=np.array(Image.open(U+f'image-{n}.png').convert('RGB')).astype(int)
    out1,s,_=prompt_process(a0)
    a1=a0.astype(np.float32) if s is None else np.clip(out1,0,255).astype(np.float32)
    dets=nd.detect(a1)
    out=a1
    for d in sorted(dets,key=lambda d:-d['y']):
        out=nf.apply(out,d)
    Image.fromarray(np.clip(out,0,255).astype('uint8')).save(OUT+f'image-{n}-fixed.png')
    rep[n]=dict(prompt=None if s is None else round(s,3),
                names=[(d['kind'],d['y']) for d in dets])
print(json.dumps(rep,default=int,ensure_ascii=False))
