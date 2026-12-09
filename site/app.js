const $=id=>document.getElementById(id)
const themes={Graphite:["#121212","#1c1c1c","#f2f2f2","#9a9a9a","#c8f169","#121212"],Paper:["#f2efe9","#e8e4db","#1c1c1c","#625e56","#1c1c1c","#f2efe9"],Midnight:["#0b1020","#141b30","#e8ecfa","#8d98ba","#7c9cff","#0b1020"],Ember:["#1a0f0d","#261815","#f7e9e4","#a89089","#ff7a59","#1a0f0d"],Mist:["#e3eaec","#d5dee1","#14262c","#48606a","#2f5d6e","#e3eaec"],Plum:["#17101c","#221828","#f1e8f7","#a18fad","#d6a8ff","#17101c"],Glass:["#0b1220","#1c2a40","#f4f8ff","#a9b8cf","#8fd3ff","#0b1220"]}
const names=["Phone","Photos","Maps","Music","Notes","Mail","Clock","Camera","Files","Books","Chat","Wallet"]
const colors=["#2eae5a","#e8903a","#3d7ee8","#d8486b"]
let clock="Stack",senior=false
const press=(id,name)=>[...$(id).children].forEach(b=>b.setAttribute("aria-pressed",b.textContent===name))
function theme(name){["bg","card","ink","muted","accent","on"].forEach((k,i)=>document.documentElement.style.setProperty("--"+k,themes[name][i]));press("themes",name)}
function time(){const d=new Date(),h=d.getHours(),m=d.getMinutes(),p=n=>String(n).padStart(2,"0"),el=$("clock"),style=senior&&clock==="Stack"?"Line":clock
el.className=style.toLowerCase()
el.innerHTML=style==="Analog"?`<div class="dial"><i style="transform:rotate(${h*30+m/2}deg)"></i><i style="transform:rotate(${m*6}deg)"></i></div>`:p(h)+(style==="Stack"?"<br>":":")+p(m)}
function icons(){const item=(n,i,label)=>`<span class="app" style="--c:${colors[i%4]}">${label?n:""}</span>`
$("apps").innerHTML=names.slice(4,senior?10:12).map((n,i)=>item(n,i,true)).join("")
$("dock").innerHTML=names.slice(0,senior?3:4).map((n,i)=>item(n,i,senior)).join("")}
function fill(id,list,action){list.forEach(n=>{const b=document.createElement("button");b.textContent=n;b.onclick=()=>action(n);$(id).append(b)})}
fill("themes",Object.keys(themes),theme)
fill("clocks",["Stack","Line","Analog"],n=>{clock=n;press("clocks",n);time()})
$("senior").onclick=e=>{senior=!senior;e.target.setAttribute("aria-pressed",senior);$("phone").classList.toggle("senior",senior);icons();time()}
theme("Graphite")
press("clocks",clock)
icons()
time()
setInterval(time,10000)
