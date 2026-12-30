const A=require('all-the-cities'),W=require('world-countries'),tz=require('tz-lookup'),fs=require('fs');
const km=(a,b)=>{const r=Math.PI/180,p=Math.cos((a[1]+b[1])/2*r);return 111*Math.hypot(a[1]-b[1],(a[0]-b[0])*p)};
const C=W.filter(c=>c.unMember||['VA','PS','XK','TW'].includes(c.cca2));let out={},tot=0,few=[];
for(const c of C){const L=A.filter(x=>x.country==c.cca2&&!/PPLX|PPLH|PPLQ|PPLW/.test(x.featureCode||'')).sort((a,b)=>b.population-a.population);
 const U=L.reduce((s,x)=>s+x.population,0)/1e6,ar=c.area/1e6;
 let n=U>50||ar>2.5?10:U>30||ar>1.8?8:U>18||ar>1?6:U>9||ar>.6?5:U>4||ar>.3?4:U>1.2||ar>.08?3:2;
 const cap=L.find(x=>x.featureCode=='PPLC');const S=[];if(cap)S.push(cap);const md0=Math.min(130,Math.max(4,Math.sqrt(c.area)/9));
 for(let md=md0;S.length<n&&md>.8;md/=2)for(const x of L)if(S.length<n&&S.every(s=>km(s.loc.coordinates,x.loc.coordinates)>md))S.push(x);
 if(S.length<2)few.push(c.cca2+':'+S.map(x=>x.name));tot+=S.length;
 out[c.cca2]={n:c.translations.deu?.common||c.name.common,r:c.region,s:c.subregion,num:c.ccn3,c:S.map(x=>[x.name,+x.loc.coordinates[0].toFixed(2),+x.loc.coordinates[1].toFixed(2),x.population,tz(x.loc.coordinates[1],x.loc.coordinates[0])])}}
fs.writeFileSync('pick.json',JSON.stringify(out));console.log(C.length,tot,'wenig',few);
for(const k in out)console.log(k+' '+out[k].n+': '+out[k].c.map(x=>x[0]).join(', '));
