import sys
from PIL import Image
from item_art import *; from content import *
L=[weapon(w[0],*[w[1]],*w[3:6]) for w in WEAPONS]
L+=[auto(r[0],ESS[r[1]],ramp(r[4]),spark=.08) for r in RAW]+[ingot(t[0],t[3],t[4]) for t in TIERS]
L+=[sigil(b[0],b[4],i) for i,b in enumerate(BOSSES)]+[bolt(*b) for b in BOLTS]+[book(),compass(),flask(),core()]
L+=[armor_item(t[0]+k,k,t[3],t[4]) for t in TIERS for k in ARMOR]+[egg(m[0],m[3],m[4]) for m in (MOBS+BOSSES)[:10]]
L+=[altar('top',True),altar('side',True),altar('side',False)]+[armor_layer(t[0],t[3],t[4],l) for t in TIERS for l in (0,1)]
S=Image.new('RGB',(14*84,8*84),(70,74,86))
for i,im in enumerate(L):
    if im.width==64: im=im.crop((0,0,64,32)); im=im.resize((80,40),0)
    else: im=im.resize((80,80),0)
    S.paste(im,(i%14*84,i//14*84),im)
S.save(sys.argv[1]); print(len(L))
