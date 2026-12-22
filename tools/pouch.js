// README 배너와 앱 아이콘에 쓰는 주머니 그림. 앱의 PouchArt.kt 와 같은 모양을 SVG로 그린다.
const lp=(a,b,t)=>a+(b-a)*t,HP=Math.PI/2,cl=(v,a,b)=>Math.max(a,Math.min(b,v));
const px=h=>[1,3,5].map(i=>parseInt(h.slice(i,i+2),16));
// 앱의 lerp(Color)처럼 Oklab에서 섞는다
const M1=[[.4122214708,.5363325363,.0514459929],[.2119034982,.6806995451,.1073969566],[.0883024619,.2817188376,.6299787005]],
 M2=[[4.0767416621,-3.3077115913,.2309699292],[-1.2684380046,2.6097574011,-.3413193965],[-.0041960863,-.7034186147,1.7076147010]];
const mul=(m,v)=>m.map(r=>r[0]*v[0]+r[1]*v[1]+r[2]*v[2]);
const lab=h=>mul(M1,px(h).map(v=>(v/=255)<=.04045?v/12.92:((v+.055)/1.055)**2.4)).map(Math.cbrt);
const mix=(a,b,t)=>{const A=lab(a),B=lab(b);return '#'+mul(M2,A.map((v,i)=>lp(v,B[i],t)**3)).map(v=>{v=cl(v,0,1);return Math.round((v<=.0031308?v*12.92:1.055*v**(1/2.4)-.055)*255).toString(16).padStart(2,'0')}).join('')};
const lum=h=>{const c=px(h).map(v=>v/255);return .3*c[0]+.59*c[1]+.11*c[2]};
let q=0;const BOT=188,F=v=>v.toFixed(2),FAN=7;
function shape(o,ear){
 const neckY=lp(60,58,o),n=lp(ear?17:15,46,o),topY=lp(27,41,o),tw=lp(ear?37:40,ear?52:53,o),arc=lp(5,9,o),frill=lp(3.4,0,o);
 const W=y=>{
  if(y<=neckY){const t=cl((neckY-y)/(neckY-topY),0,1);return lp(n,tw,ear?t:1-Math.pow(1-t,1.35))}
  const t=cl((y-neckY)/(BOT-neckY),0,1);
  if(ear){const k=[[0,n],[.40,84],[1,68]];for(let i=0;i<2;i++)if(t<=k[i+1][0])return lp(k[i][1],k[i+1][1],Math.pow((t-k[i][0])/(k[i+1][0]-k[i][0]),i?1:.82));return 68}
  const B=82,m=.57;if(t<m){const u=t/m;return lp(n,B,Math.pow(1-Math.pow(1-u,1.9),.82))}
  const u=(t-m)/(1-m);return B*Math.pow(1-Math.pow(u,2.25),.52)};
 return {neckY,n,topY,tw,arc,frill,W}}
// 입구 윗선: 부채처럼 접힌 꼭짓점. i 는 0..FAN*2
const tip=(P,i)=>{const u=i/FAN-1;return [100+P.tw*u,P.topY+P.arc*(1-u*u)+(i%2?P.frill:-P.frill*.5)]};
const ys=(P,a,b,n=50)=>Array.from({length:n+1},(_,i)=>lp(a,b,Math.sin(i/n*HP)));
const pt=a=>a.map(p=>p.map(F).join(',')).join(' L');
function outline(P){const Y=ys(P,P.topY,BOT,120).slice(1),T=[];for(let i=FAN*2;i>=0;i--)T.push(tip(P,i));
 return 'M'+pt([...Y.map(y=>[100-P.W(y),y]),...Y.map(y=>[100+P.W(y),y]).reverse(),...T])+' Z'}
const S1=c=>Math.sin(cl(c,-1,1)*HP);
// 목에서 바닥 쪽으로 좁아지는 접힌 면
function fold(P,a,b,end){const Y=ys(P,P.neckY,lp(P.neckY,BOT,end),40),A=[],B=[];Y.forEach(y=>{const t=(y-P.neckY)/(lp(P.neckY,BOT,end)-P.neckY),w=P.W(y);A.push([100+w*S1(a),y]);B.push([100+w*S1(lp(b,a,t)),y])});return 'M'+pt([...A,...B.reverse()])+' Z '}
function strip(P,a,b){const Y=ys(P,P.neckY,BOT,50);return 'M'+pt([...Y.map(y=>[100+P.W(y)*S1(a),y]),...Y.map(y=>[100+P.W(y)*S1(b),y]).reverse()])+' Z '}
function pouch(p,w,o=0,opt={}){const [silk,cd,lin,weave='plain',ear=0]=p,P=shape(o,ear),id='n'+(q++),d=outline(P);
 const L=lum(silk),dark=L>.2?mix(silk,'#000000',L>.6?.12:L>.25?.16:.32):mix(silk,'#ffffff',.12),th=L>.6?mix(silk,'#000000',.38):mix(silk,'#ffffff',.55);
 let g='';
 if(weave==='band'){let s='';for(let i=-3.5;i<3.5;i++)if((i+3.5)%2==0)s+=strip(P,i/3.5,(i+1)/3.5);g+=`<path d="${s}" fill="${dark}"/>`}
 if(weave==='hem'){const y0=lp(P.neckY,BOT,.62);g+=`<path d="M0,${y0} Q100,${y0+26} 200,${y0} V210 H0 Z" fill="${dark}"/>`}
 if(weave!=='band'){let s='';[[-.78,.16,.50],[-.42,.17,.86],[-.08,.15,.62],[.26,.17,.94],[.62,.15,.56]].forEach(([a,b,e])=>s+=fold(P,a,a+b*1.25,e));g+=`<path d="${s}" fill="${weave==='hem'?mix(dark,silk,.25):dark}"/>`}
 if(weave==='stitch'){let s='';for(const u of [-.62,-.25,.08,.43,.77])s+='M'+pt(ys(P,P.neckY+8,BOT-4,60).map(y=>[100+P.W(y)*S1(u),y]))+' ';g+=`<path d="${s}" fill="none" stroke="${th}" stroke-width="2" stroke-dasharray="6 5"/>`}
 let r='';for(let i=0;i<FAN*2;i+=2){const a=tip(P,i),b=tip(P,i+1),na=100+P.n*(i/FAN-1),nb=100+P.n*((i+1)/FAN-1);r+='M'+pt([a,b,[nb,P.neckY],[na,P.neckY]])+' Z '}
 const T=[];for(let i=0;i<=FAN*2;i++)T.push(tip(P,i));
 g+=`<path d="${r}" fill="${dark}"/>`+`<path d="M${pt(T)}" fill="none" stroke="${cd}" stroke-width="4.4" stroke-linejoin="round"/>`;
 const my=P.topY+P.arc+4,hid=P.W(my)-2,mouth=`M${100-P.tw},${P.topY} Q100,${P.topY-P.arc*2} ${100+P.tw},${P.topY} L${100+hid},${my} H${100-hid} Z`;
 const back=`<path d="${mouth}" fill="${mix(lin,'#000000',lum(cd)<.2?.2:.42)}"/>`;
 const slip=opt.rise?`<rect x="78" y="${P.topY-78*opt.rise}" width="44" height="${78*opt.rise+12}" fill="#FBFBFA"/>`:'';
 const y=P.neckY,nn=P.n-1.5,k=cl(1-o/.5,0,1),ky=y+2,e=opt.len||y+66;
 const cord=`<g fill="none" stroke="${cd}" stroke-linecap="round" stroke-linejoin="round"><path d="M${100-nn},${y-2} Q100,${y+4+o*5} ${100+nn},${y-2}" stroke-width="6.4"/>`+
  (k>0?`<path d="M100,${ky} C${100-10*k},${ky-12*k} ${100-40*k},${ky-4*k} ${100-39*k},${ky+17*k} C${100-38*k},${ky+34*k} ${100-14*k},${ky+22*k} 100,${ky} M100,${ky} C${100+12*k},${ky+5*k} ${100+24*k},${ky+22*k} ${100+27*k},${ky+48*k}" stroke-width="3.6"/>`:'')+
  `<path d="M100,${ky} C${100-5*k},${ky+22} ${100+4*k},${e-24} 100,${e}" stroke-width="3.6"/></g><path d="M100,${ky-7} L108,${ky+1.5} L100,${ky+10} L92,${ky+1.5} Z" fill="${cd}" stroke="${cd}" stroke-width="2" stroke-linejoin="round"/>`+
  `<g transform="translate(100 ${e})"><path d="M0,-5 L5,0 L0,5 L-5,0 Z" fill="${cd}" stroke="${cd}" stroke-width="1.6" stroke-linejoin="round"/><path d="M-3.8,6.5 H3.8 L5.6,38 H-5.6 Z" fill="${cd}"/></g>`;
 return `<svg viewBox="8 14 184 184" width="${w}" height="${w}" overflow="visible"><defs><clipPath id="${id}"><path d="${d}"/></clipPath></defs>${back}${slip}<path d="${d}" fill="${silk}"/><g clip-path="url(#${id})">${g}</g>${cord}</svg>`}
const NV='#1F3A73',SO='#EDE8DC',CH='#E0A72E',HG='#D2452F',OK='#8FC0B0',PK='#E39AA6',ME='#29282D',JA='#5B2140',GR='#1D4638',BL='#5C97CC',OR='#D9762F',YG='#A3B44E',IN='#1E3A5C',WH='#FBFBFA';
// [겉감, 끈, 안감, 짜임]. Looks.kt 의 미리 싸 둔 주머니 순서
const SET=[
[NV,CH,'#B83A28','plain'],[OK,WH,'#7A3A5C','hem'],[SO,OR,'#2A4C97','stitch'],[ME,CH,'#A92A20','plain'],[SO,ME,'#1F6B52','plain'],[HG,CH,'#27478F','band'],[JA,PK,'#356F63','stitch'],[CH,WH,'#8E2C2A','hem'],[OR,SO,'#1F3F78','hem'],[GR,CH,'#8A5A12','band'],[BL,SO,'#83324D','stitch'],[IN,SO,'#7A5A14','band'],[PK,SO,'#2C5E4C','plain'],[YG,SO,'#8F2B49','plain'],['#B33A33',SO,'#2B3F66','stitch']];
