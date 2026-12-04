#!/usr/bin/env python3
"""Approved brass chip identity; deterministic programmatic artwork."""
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
root = Path(__file__).resolve().parent
S = 4
def gradient(size, stops):
    w,h=size
    im=Image.new("RGB",size)
    pix=im.load()
    for y in range(h):
        for x in range(w):
            t=(x/max(1,w-1)+y/max(1,h-1))/2
            for (a,c),(b,d) in zip(stops,stops[1:]):
                if t <= b:
                    f=(t-a)/(b-a)
                    pix[x,y]=tuple(round(u+(v-u)*f) for u,v in zip(c,d))
                    break
    return im
def chip():
    mask=Image.new("L",(256*S,256*S))
    d=ImageDraw.Draw(mask)
    def rr(box,r,fill):
        d.rounded_rectangle(tuple(int(v*S) for v in box),radius=r*S,fill=fill)
    for p in (69,105,141,177):
        rr((p,19,p+12,54),3,255)
        rr((p,202,p+12,237),3,255)
        rr((19,p,54,p+12),3,255)
        rr((202,p,237,p+12),3,255)
    pins=gradient(mask.size,[(0,(211,161,54)),(.55,(175,119,22)),(1,(132,85,14))]).convert("RGBA")
    pins.putalpha(mask)
    mask=Image.new("L",mask.size)
    d=ImageDraw.Draw(mask)
    rr((43,43,213,213),24,255)
    d.polygon([(x*S,y*S) for x,y in [(116,76),(140,76),(140,128),(168,128),(128,168),(88,128),(116,128)]],fill=0)
    d.rectangle((85*S,179*S,171*S,190*S),fill=0)
    im=gradient(mask.size,[(0,(248,222,165)),(.55,(217,185,119)),(1,(184,145,76))]).convert("RGBA")
    im.putalpha(mask)
    pins.alpha_composite(im)
    return pins
g=chip()
g.resize((256,256),Image.Resampling.LANCZOS).save(root/"icon.png")
tile=gradient((600*S,200*S),[(0,(44,43,39)),(1,(21,22,24))]).convert("RGBA")
tile.alpha_composite(g.resize((156*S,156*S),Image.Resampling.LANCZOS),(22*S,22*S))
d=ImageDraw.Draw(tile)
d.rectangle((0,0,600*S-1,6*S-1),fill="#C9A14D")
font_path="/usr/share/fonts/truetype/dejavu/DejaVuSansMono-Bold.ttf"
text_layer=Image.new("RGBA",tile.size)
td=ImageDraw.Draw(text_layer)
for word, y, size, color, tracking in [
    ("FIRMWARE",87,45,"#F1D49A",1),("DUMPER",143,52,"#F5F1E8",3)]:
    font=ImageFont.truetype(font_path,size*S)
    x=227*S
    for ch in word:
        td.text((x,y*S),ch,font=font,anchor="lm",fill=color)
        x+=td.textlength(ch,font=font)+tracking*S
    assert x < 590*S
bounds=text_layer.getbbox()
assert bounds is not None
block=text_layer.crop(bounds)
# Center actual visible lettering on the chip centerline, not font metrics.
tile.alpha_composite(block,(bounds[0],(tile.height-block.height)//2))
tile.resize((600,200),Image.Resampling.LANCZOS).convert("RGB").save(root/"tile.png")
