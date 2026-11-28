const $=id=>document.getElementById(id),make=(tag,txt)=>{const e=document.createElement(tag);if(txt!=null)e.textContent=txt;return e};
const norm=x=>String(x||'').trim().toLowerCase(),valid=x=>typeof x==='string'&&/^https?:\/\//i.test(x);
const key=x=>norm(x.name)+'|'+norm(x.version),uid=x=>x.id?'store:'+x.id:x.downloadURL;
const tabs={all:'الكتالوج',saved:'المفضلة',recent:'شوهدت مؤخرًا'};
let tab='all',store=[],lib=[],matches=new Map(),limit=36,saved,historyIds,catalogError=false;
function load(k){try{return JSON.parse(localStorage.getItem('nextipa-'+k))||[]}catch{return []}}
function persist(k,v){try{localStorage.setItem('nextipa-'+k,JSON.stringify(v))}catch{}}
saved=new Set(load('fav'));historyIds=load('history');
function icon(x){const e=make('span',(x.name||'IPA').slice(0,2));e.className='icon';if(valid(x.icon||x.iconURL)){const im=new Image();im.alt='';im.loading='lazy';im.referrerPolicy='no-referrer';im.onload=()=>e.replaceChildren(im);im.src=x.icon||x.iconURL}return e}
function show(x){const id=uid(x);historyIds=[id,...historyIds.filter(v=>v!==id)].slice(0,100);persist('history',historyIds);
const d=$('detail');d.replaceChildren(icon(x),make('h2',x.name));const size=typeof x.size==='number'?(x.size/1e6).toFixed(1)+' MB':x.size;
d.append(make('small',[x.category,x.version&&'الإصدار '+x.version,size,x.os&&'iOS '+x.os,x.date?.slice(0,10)].filter(Boolean).join(' · ')));
if(x.text)d.append(make('p',x.text));const box=make('div');box.className='actions';const direct=x.downloadURL;
const a=make('a','تنزيل ملف IPA');a.className='btn';a.href=direct;a.rel='noreferrer';box.append(a);const fav=make('button');function label(){fav.textContent=saved.has(id)?'★ إزالة من المفضلة':'☆ حفظ في المفضلة'}label();fav.onclick=()=>{saved.has(id)?saved.delete(id):saved.add(id);persist('fav',[...saved]);label();if(tab==='saved')render()};box.append(fav);d.append(box);
if(x.photos?.length){d.append(make('h3','صور التطبيق'));const gallery=make('div');gallery.className='photos';for(const url of x.photos){if(!valid(url))continue;const im=new Image();im.alt=x.name;im.loading='lazy';im.referrerPolicy='no-referrer';im.src=url;gallery.append(im)}d.append(gallery)}$('dlg').showModal()}
function select(t){tab=t;limit=36;$('sub').replaceChildren(new Option('كل التصنيفات',''));if(false){for(const c of [...new Set(store.filter(x=>t==='all'||x.group===t).map(x=>x.category).filter(Boolean))].sort())$('sub').add(new Option(c,c))}$('sub').hidden=$('sub').length<2;render()}
function render(){const term=norm($('q').value);let a=tab==='links'?lib:tab==='saved'||tab==='recent'?store:store;const hist=new Map(historyIds.map((v,i)=>[v,i]));a=a.filter(x=>(tab==='saved'?saved.has(uid(x)):tab==='recent'?hist.has(uid(x)):tab==='custom'?x.custom:['apps','games','tools'].includes(tab)?x.group===tab:true)&&(!$('sub').value||x.category===$('sub').value)&&(!term||norm(x.name+' '+(x.bundleIdentifier||'')).includes(term)));
if($('sort').value==='name')a.sort((x,y)=>x.name.localeCompare(y.name));else if($('sort').value==='date')a.sort((x,y)=>String(y.date||y.versionDate||'').localeCompare(x.date||x.versionDate||''));else if(tab==='recent')a.sort((x,y)=>hist.get(uid(x))-hist.get(uid(y)));
$('heading').textContent=tabs[tab];$('status').textContent=catalogError?'الكتالوج غير متاح حالياً':a.length?a.length.toLocaleString('ar-IQ')+' نتيجة':'ماكو نتائج';$('grid').replaceChildren();for(const x of a.slice(0,limit)){const b=make('button');b.className='card';const info=make('span');info.className='info';const n=make('b',x.name);n.dir='auto';info.append(n,make('small',[x.category,x.version].filter(Boolean).join(' · ')||'IPA'));b.append(icon(x),info);b.onclick=()=>show(x);$('grid').append(b)}$('more').hidden=a.length<=limit;document.querySelectorAll('[data-tab]').forEach(b=>b.classList.toggle('sel',b.dataset.tab===tab))}
for(const [id,name] of Object.entries(tabs)){const b=make('button',name);b.dataset.tab=id;b.onclick=()=>select(id);$('tabs').append(b)}
$('my').onclick=()=>{select('saved');$('browse').scrollIntoView()};$('explore').onclick=()=>{$('browse').scrollIntoView();$('q').focus()};$('close').onclick=()=>$('dlg').close();$('more').onclick=()=>{limit+=48;render()};$('sub').onchange=$('sort').onchange=()=>{limit=36;render()};let timer;$('q').oninput=()=>{clearTimeout(timer);timer=setTimeout(()=>{limit=36;render()},140)};
function setCatalog(doc){
 if(!doc || !Array.isArray(doc.apps)) throw new Error('Invalid catalog');
 catalogError=false;
 store=doc.apps.filter(x=>valid(x.downloadURL));lib=store;
 const picks=[];const seen=new Set();
 for(const app of store){const n=norm(app.name);if(app.iconURL&&!seen.has(n)){picks.push(app);seen.add(n)}if(picks.length===6)break}
 $('gallery').replaceChildren();for(const x of picks){const b=make('button');b.setAttribute('aria-label',x.name);b.onclick=()=>show(x);b.append(icon(x));$('gallery').append(b)}
 select(tab)
}
async function read(url){const r=await fetch(url);if(!r.ok)throw Error(r.status);return r.json()}
(async()=>{try{setCatalog(await read('library.json'))}catch{catalogError=true;render();$('status').textContent='الكتالوج غير متاح حالياً. يرجى المحاولة لاحقاً.'}})();
