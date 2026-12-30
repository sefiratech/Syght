const {Resvg}=require('@resvg/resvg-js'),fs=require('fs');
const page=fs.readFileSync(__dirname+'/template.html','utf8'),s=page.slice(page.indexOf("const path="),page.indexOf("function createButtons"));
const draw=new Function('const pi=Math.PI,turn=pi*2;'+s+';return art;')();
for(let i=0;i<24;i++){
 const svg=draw(i).replace('<svg ','<svg xmlns="http://www.w3.org/2000/svg" ').replaceAll('currentColor','#ffffff');
 fs.writeFileSync(__dirname+'/../assets/'+i+'.png',new Resvg(svg,{fitTo:{mode:'width',value:300}}).render().asPng())
}
