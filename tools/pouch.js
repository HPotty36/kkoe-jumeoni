// README 배너에 쓰는 주머니 그림. 앱의 PouchArt.kt 와 같은 모양을 SVG로 그린다.
const lp=(a,b,t)=>a+(b-a)*t,HP=Math.PI/2,cl=(v,a,b)=>Math.max(a,Math.min(b,v));
const px=h=>[1,3,5].map(i=>parseInt(h.slice(i,i+2),16));
const mix=(a,b,t)=>'#'+px(a).map((v,i)=>Math.round(lp(v,px(b)[i],t)).toString(16).padStart(2,'0')).join('');
const lum=h=>{const c=px(h).map(v=>v/255);return .3*c[0]+.59*c[1]+.11*c[2]};
let q=0;const BOT=182;
function shape(o,ear){const neckY=lp(60,56,o),n=lp(ear?17:12,ear?44:42,o),topY=lp(27,40,o),tw=lp(ear?33:36,ear?49:50,o);
 return {neckY,n,topY,tw,ear,arc:lp(3.2,9,o),W(y){
  if(y<=neckY){const t=cl((neckY-y)/(neckY-topY),0,1);return lp(n,tw,ear?t:1-Math.pow(1-t,1.5))}
  const t=(y-neckY)/(BOT-neckY);
  if(ear){const k=[[0,n],[.24,lp(44,54,o)],[.5,82],[1,60]];for(let i=0;i<3;i++)if(t<=k[i+1][0])return lp(k[i][1],k[i+1][1],(t-k[i][0])/(k[i+1][0]-k[i][0]));return 60}
  // 어깨가 빨리 벌어지고 아래가 둥글게 닫히는 두루주머니
  const B=80,m=.58;if(t<m){const u=t/m;return lp(n,B,Math.pow(Math.sin(u*HP),.88))}const u=(t-m)/(1-m);return B*Math.pow(1-Math.pow(u,2.3),.5)}}}
const ys=(P,st=1.5)=>{const a=[];for(let y=P.topY;y<BOT;y+=st)a.push(y);a.push(BOT);return a};
function outline(P){const Y=ys(P,1),L=[],R=[];for(const y of Y){const w=P.W(y);L.push([100-w,y]);R.push([100+w,y])}
 // 입구 윗선은 앞자락이라 아래로 살짝 처진 호
 return 'M'+L.map(p=>p.map(v=>v.toFixed(2)).join(',')).join(' L')+' L'+R.reverse().map(p=>p.map(v=>v.toFixed(2)).join(',')).join(' L')+` Q100,${P.topY+P.arc*2} ${100-P.tw},${P.topY} Z`}
const F=v=>v.toFixed(2);
function lines(P,weave,big){const N=big?{fine:20,pair:13,stitch:14,band:9}[weave]:{fine:12,pair:8,stitch:9,band:7}[weave];const us=[];
 for(let i=-N;i<=N;i++){const c=i/(N+.5);if(weave==='pair'){us.push(c-.16/N,c+.16/N)}else us.push(c)}
 return us.map(c=>{const e=cl(c,-1,1),u=lp(e,Math.sin(e*HP),.82);return 'M'+ys(P,3).map(y=>{const top=y<P.topY+P.arc?P.arc*(1-u*u)*cl(1-(y-P.topY)/14,0,1):0;return F(100+P.W(y)*u)+','+F(y+top)}).join(' L')})}
function bands(P){const N=8.5;let s='';for(let i=-8.5;i<N;i+=2){const a=Math.sin(i/N*HP),b=Math.sin((i+1)/N*HP);const Y=ys(P,3);s+='M'+Y.map(y=>F(100+P.W(y)*a)+','+F(y)).join(' L')+' L'+Y.slice().reverse().map(y=>F(100+P.W(y)*b)+','+F(y)).join(' L')+' Z '}return s}
function tas(x,y,c,s=1){return `<g transform="translate(${x} ${y}) scale(${s})"><rect x="-3" y="0" width="6" height="5.4" rx="1.2" fill="${c}"/><g stroke="${c}" stroke-width="1.15" stroke-linecap="round">${[-2.4,-1.2,0,1.2,2.4].map(d=>`<path d="M${d},5 L${d*1.35},${24-Math.abs(d)*.5}"/>`).join('')}</g></g>`}
function cord(P,c,o,big,len){const y=P.neckY,n=P.n+1,k=cl(1-o/.5,0,1),x=100+(P.ear?0:0);
 let s=`<g fill="none" stroke="${c}" stroke-linecap="round"><path d="M${100-n},${y-2} Q100,${y+2.6+o*4} ${100+n},${y-2}" stroke-width="2.3"/><path d="M${100-n},${y+1.4} Q100,${y+6+o*4} ${100+n},${y+1.4}" stroke-width="2.3"/>`;
 const ky=y+2.6+o*2;
 if(k>0)s+=`<path d="M${x},${ky} C${x-9*k},${ky-5*k} ${x-25*k},${ky+1*k} ${x-25*k},${ky+12*k} C${x-25*k},${ky+22*k} ${x-10*k},${ky+14*k} ${x},${ky}" stroke-width="2"/><path d="M${x},${ky} C${x+6*k},${ky+6*k} ${x+11*k},${ky+16*k} ${x+12*k},${ky+30*k}" stroke-width="2"/>`;
 const e=len;s+=`<path d="M${x},${ky} C${x-4*k},${ky+18} ${x+3*k},${e-20} ${x},${e}" stroke-width="2"/></g><ellipse cx="${x}" cy="${ky}" rx="4.2" ry="3.6" fill="${c}"/>`;return s+tas(x,e,c,big?1.15:1.1)}
function pouch(p,w,o=0,opt={}){const [silk,lin,weave='fine',ear=0]=p,P=shape(o,ear),id='n'+(q++),d=outline(P),big=w>200;
 const ln=lum(silk)>.60?mix(silk,'#000000',.22):mix(silk,'#ffffff',lum(silk)<.2?.30:.36);
 const st=weave==='stitch'?' stroke-dasharray="4.2 2.2"':'';
 const back=`<path d="M${100-P.tw},${P.topY} Q100,${P.topY-P.arc*2} ${100+P.tw},${P.topY} Q100,${P.topY+P.arc*2} ${100-P.tw},${P.topY} Z" fill="${lin}"/><path d="M${100-P.tw},${P.topY} Q100,${P.topY-P.arc*2} ${100+P.tw},${P.topY} Q100,${P.topY+P.arc*2} ${100-P.tw},${P.topY} Z" fill="#000" fill-opacity="${.22}"/>`;
 const slip=opt.rise?`<path d="M80,${P.topY+3} V${P.topY-70*opt.rise} H120 V${P.topY+3} Q100,${P.topY+P.arc*1.0} 80,${P.topY+3} Z" fill="#FBFBFA"/>`+[1,2,3].map(i=>{const y=P.topY-70*opt.rise+i*20;return y<P.topY?`<path d="M80,${y} H120" stroke="#000" stroke-opacity=".12" stroke-width=".7"/>`:''}).join(''):'';
 return `<svg viewBox="8 14 184 184" width="${w}" height="${w}" overflow="visible"><defs><clipPath id="${id}"><path d="${d}"/></clipPath></defs>${back}${slip}<path d="${d}" fill="${silk}"/><g clip-path="url(#${id})">${weave==='band'?`<path d="${bands(P)}" fill="${mix(silk,lum(silk)>.6?'#000000':'#ffffff',lum(silk)>.6?.08:.10)}"/>`:`<path d="${lines(P,weave,big).join(' ')}" fill="none" stroke="${ln}" stroke-width="${big?.8:1.05}"${st}/>`}<path d="M${100-P.tw-2},${P.topY} Q100,${P.topY+P.arc*2} ${100+P.tw+2},${P.topY}" fill="none" stroke="${lin}" stroke-width="5"/></g>${cord(P,lin,o,big,opt.len||(P.neckY+66))}</svg>`}
const NV='#1F3A73',RD='#CF4630',OK='#7FA89C',WN='#5F2343',HG='#B23A2B',IN='#1E3A5C',SO='#E7E4DC',GR='#2E6A52',ME='#29282D',CH='#D9A63A',PK='#D58A97',BL='#5C8DB8',OR='#C4692F',YG='#8E9F4A';
const SET=[[NV,RD],[OK,WN,'pair'],[SO,'#2A4C97','stitch'],[HG,IN,'band'],[SO,GR],[ME,'#C03A28'],[ '#5B2140',OK,'stitch'],[CH,'#7C2430','pair'],[PK,'#2F5E4E'],['#2F6650',CH,'band'],[BL,'#7A2F4A','stitch'],[IN,CH],[OR,NV,'pair'],[YG,'#8F2B49'],['#8C2F2A','#E9DFC9','stitch']];
