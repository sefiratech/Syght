const {JSDOM}=require("jsdom"),assert=require('node:assert/strict'), fs=require('fs');
const html=fs.readFileSync(require('path').join(__dirname,'../reference/index.html'),'utf8');
let {window:w}=new JSDOM(html,{url:'https://syght.invalid/',runScripts:'outside-only',pretendToBeVisual:true});
let d=w.document,g=s=>d.getElementById(s),act=(id)=>g(id).click(),list=s=>Array.from(d.querySelectorAll(s));
let wh=[400,867],clock=new Map(),t=1;
let now=100;w.performance.now=()=>now;
w.setTimeout=(fn,ms)=>{clock.set(++t,[fn,ms]);return t};
w.clearTimeout=k=>clock.delete(k);
w.ResizeObserver=class{observe(){}};
w.scrollTo=()=>{};w.confirm=()=>true;
w.HTMLDialogElement.prototype.showModal=function(){this.open=true};
w.HTMLDialogElement.prototype.close=function(){this.open=false};
Object.defineProperties(g('space'),{clientWidth:{get:()=>wh[0]},clientHeight:{get:()=>wh[1]}});
w.eval(html.split('<script>')[1].split('</script>')[0]+'\nwindow.testHooks={syghtBack,layout,start,stop,edit,pick,controls,st};');
const {syghtBack,layout,start,stop,edit,pick,controls,st}=w.testHooks;
assert.equal(list('.sigil').length,8);assert.equal(g('expand').hidden,true);
act('guideBtn');assert(g('guide').open);assert(syghtBack());assert(!g('guide').open);
edit(3);pick("M10 20L40 20L60 10");assert.equal(g('set').selectedIndex,3);
g('set').selectedIndex=1;g('set').onchange();assert.equal(st.items[0],8);
g('set').selectedIndex=3;g('set').onchange();assert.equal(st.items[3],"M10 20L40 20L60 10");
assert.equal(JSON.parse(w.localStorage.getItem("syght.v1")).items[3],st.items[3]);
act("begin");assert(d.body.classList.contains('live'));assert.equal(d.title,"Syght Session");assert.equal(g('frame').innerHTML,"");assert.equal(clock.size,1);
assert(syghtBack());assert(!syghtBack());assert.equal(clock.size,0);
list('#duration button')[0].click();start();let [done,ms]=Array.from(clock.values())[0];assert(ms>=299900&&ms<=300000);now+=2000;done();assert(!g('finish').open);[done,ms]=Array.from(clock.values())[0];assert.equal(ms,298000);now+=ms;done();assert(g('finish').open);assert(syghtBack());
list('#duration button')[3].click();start();assert.equal(clock.size,0);
let count=0;
for(wh of [[412,915],[915,412],[320,640],[1024,768],[540,1170],[345,775]])for(let size of [50,100,150])for(let radius of [50,88,100])for(let ring of [true,false]){
 Object.assign(st,{size,radius,ring});layout();
 let r=parseFloat(g('stage').style.getPropertyValue('--sz'))/2;
 for(let el of list('.sigil')){let x=parseFloat(el.style.left),y=parseFloat(el.style.top);
 assert(x>=r&&y>=r&&x+r<=wh[0]&&y+r<=wh[1]);assert(Math.hypot(x-wh[0]/2,y-wh[1]/2)>r*2);}
 assert.equal(g('frame').innerHTML.length>0,ring);count++;
}
act('stage');assert(!d.body.classList.contains('live'));assert.equal(clock.size,0);
console.log('PASS settings, dialogs, storage, native title, Back, tap, short and untimed timer logic, '+count+' geometry cases');
w.close();
