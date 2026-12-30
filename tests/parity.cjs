const fs=require('node:fs'),assert=require('node:assert/strict');
const mod=new WebAssembly.Module(fs.readFileSync('out/mirror.wasm'));
assert.deepEqual(WebAssembly.Module.imports(mod),[]);
const b=new WebAssembly.Instance(mod).exports;
b.__wasm_call_ctors();
const rows=fs.readFileSync('out/positions.txt','utf8').trim().split('\n');
assert.equal(rows.length,2880);
for(const row of rows){
 const [w,h,s,d,live,i,x,y,z]=row.split(' ').map(Number);
 const m=Math.min(w,h),r=b.syght_span(m,s,d);
 const rx=b.syght_radius(w,m,r,d,live,4),ry=b.syght_radius(h,m,r,d,live,4);
 assert(Math.abs(z-r)<1e-6&&Math.abs(b.syght_x(w,rx,i)-x)<1e-6&&Math.abs(b.syght_y(h,ry,i)-y)<1e-6);
}
console.log('PASS native and WebAssembly geometry match');
