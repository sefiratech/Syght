import {mkdirSync} from "node:fs"; mkdirSync("out",{recursive:true});
import {readFileSync as read,writeFileSync as write} from 'node:fs';
import {execFileSync as run} from 'node:child_process';
run('blood',['build','engine','--target','wasm32-unknown-unknown','--emit','cdylib','--offline','-o','../out/mirror.wasm'],{cwd:'engine',stdio:'inherit'});
const binary=read('out/mirror.wasm');
if(WebAssembly.Module.imports(new WebAssembly.Module(binary)).length)throw Error('unexpected host imports');
const notices=['LICENSE','THIRD-PARTY-NOTICES.md','UNICODE-LICENSE.txt'].map(f=>read('assets/blood/'+f,'utf8')).join('\n').replaceAll('--','- -');
write('reference/index.html',read('reference/template.html','utf8').replace('__BLOOD__',binary.toString('base64'))+'\n<!-- Blood runtime\n'+notices+'\n-->\n');
