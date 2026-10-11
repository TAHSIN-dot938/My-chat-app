const express = require("express");
const http = require("http");
const crypto = require("crypto");
const fs = require("fs");
const path = require("path");
const { Server } = require("socket.io");

const app = express();
const server = http.createServer(app);
const io = new Server(server);

app.use(express.json());
app.use(express.static("public"));

const file = path.join(__dirname, "keys.json");
const users = new Map();
const sessions = new Map();
const adminPassword = process.env.ADMIN_PASSWORD || crypto.randomBytes(24).toString("hex");

function readKeys() {
  try {
    return JSON.parse(fs.readFileSync(file, "utf8"));
  } catch {
    return [];
  }
}

let keys = readKeys();

function saveKeys() {
  fs.writeFileSync(file, JSON.stringify(keys, null, 2));
}

if (!process.env.ADMIN_PASSWORD) console.log("LOCAL ADMIN PASSWORD:", adminPassword);
console.log("Keep it private.");

app.get("/", (req, res) => {
  res.send(`<!DOCTYPE html>
<html>
<head>
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>My Chat</title>
<style>
body{font-family:Arial;background:#101827;color:white;padding:20px;max-width:600px;margin:auto}
input,button{padding:12px;margin:5px 0;border:0;border-radius:8px;box-sizing:border-box}
input{width:100%;background:#263449;color:white}
button{background:#3978f6;color:white;cursor:pointer}
#chat{display:none}
#users button{background:#263449;display:block;width:100%;text-align:left}
#messages{height:250px;overflow:auto;background:#182437;padding:10px;border-radius:10px}
</style>
</head>
<body>
<h2>My Chat</h2>
<div id="login">
<input id="key" placeholder="Access Key">
<input id="username" placeholder="Choose a username">
<button onclick="login()">Enter Chat</button>
<p id="status"></p>
</div>
<div id="chat">
<h3 id="welcome"></h3>
<h4>Online Users</h4>
<div id="users"></div>
<h3 id="target">Select a user</h3>
<div id="messages"></div>
<input id="msg" placeholder="Write a private message">
<button onclick="send()">Send</button>
</div>
<script src="/socket.io/socket.io.js"></script>
<script>
let socket, selected="";
async function login(){
 const key=document.getElementById("key").value.trim();
 const username=document.getElementById("username").value.trim();
 const r=await fetch("/api/login",{method:"POST",headers:{"Content-Type":"application/json"},body:JSON.stringify({key,username})});
 const d=await r.json();
 if(!r.ok){document.getElementById("status").textContent=d.error;return;}
 document.getElementById("login").style.display="none";
 document.getElementById("chat").style.display="block";
 document.getElementById("welcome").textContent="Welcome, "+d.username;
 socket=io({auth:{token:d.token}});
 socket.on("connect_error",e=>alert(e.message));
 socket.on("users",list=>{
  const box=document.getElementById("users");box.replaceChildren();
  list.filter(u=>u!==d.username).forEach(u=>{
   const b=document.createElement("button");b.textContent=u;
   b.onclick=()=>{selected=u;document.getElementById("target").textContent="Private chat with "+u;document.getElementById("messages").replaceChildren();socket.emit("open-private",u);};
   box.appendChild(b);
  });
 });
 socket.on("private-message",m=>{
  if((m.from===selected||m.to===selected)){
   const p=document.createElement("p");p.textContent=m.from+": "+m.text;
   document.getElementById("messages").appendChild(p);
  }
 });
}
function send(){
 const el=document.getElementById("msg"),text=el.value.trim();
 if(socket&&selected&&text){socket.emit("private-message",{to:selected,text});el.value="";}
}
</script>
</body></html>`);
});

app.get("/admin", (req, res) => {
 res.send('<h2>Admin Login</h2><input id="p" type="password" placeholder="Admin password"><button onclick="go()">Login</button><pre id="o"></pre><script>async function go(){const r=await fetch("/api/admin/login",{method:"POST",headers:{"Content-Type":"application/json"},body:JSON.stringify({password:document.getElementById("p").value})});const d=await r.json();if(!d.token){o.textContent=d.error;return}const h={Authorization:d.token};async function create(){const x=await fetch("/api/admin/keys",{method:"POST",headers:h});o.textContent=JSON.stringify(await x.json(),null,2)}const b=document.createElement("button");b.textContent="Generate Access Key";b.onclick=create;document.body.appendChild(b)}</script>');
});

app.post("/api/admin/login",(req,res)=>{
 if(req.body.password!==adminPassword)return res.status(401).json({error:"Wrong password"});
 const token=crypto.randomBytes(32).toString("hex");
 sessions.set(token,{admin:true});
 res.json({token});
});

app.post("/api/admin/keys",(req,res)=>{
 const session=sessions.get(req.headers.authorization);
 if(!session?.admin)return res.status(403).json({error:"Admin login required"});
 const key="CHAT-"+crypto.randomBytes(12).toString("hex").toUpperCase();
 keys.push({key,active:true,createdAt:new Date().toISOString()});
 saveKeys();
 res.json({key,active:true});
});

app.post("/api/login",(req,res)=>{
 const key=String(req.body.key||"").trim();
 const username=String(req.body.username||"").trim();
 if(!/^[a-zA-Z0-9_]{3,20}$/.test(username))return res.status(400).json({error:"Username must be 3-20 letters, numbers or underscores"});
 const item=keys.find(k=>k.key===key&&k.active);
 if(!item)return res.status(401).json({error:"Invalid or inactive access key"});
 if(item.usedBy && item.usedBy !== username)return res.status(409).json({error:"This key is already assigned"});
 if([...users.values()].some(u=>u.username.toLowerCase()===username.toLowerCase()))return res.status(409).json({error:"Username already online"});
 item.usedBy=username;
 saveKeys();
 const token=crypto.randomBytes(32).toString("hex");
 sessions.set(token,{key,username});
 res.json({token,username});
});

io.use((socket,next)=>{
 const s=sessions.get(socket.handshake.auth.token);
 if(!s||s.admin)return next(new Error("Unauthorized"));
 const item=keys.find(k=>k.key===s.key&&k.active&&k.usedBy===s.username);
 if(!item)return next(new Error("Invalid access key"));
 socket.data.user=s;
 next();
});

io.on("connection",socket=>{
 const {username}=socket.data.user;
 users.set(socket.id,{username,key:socket.data.user.key});
 function broadcast(){io.emit("users",[...new Set([...users.values()].map(u=>u.username))]);}
 broadcast();
 socket.on("open-private",target=>{
  if(typeof target!=="string"||target===username)return;
  socket.data.target=target;
 });
 socket.on("private-message",data=>{
  if(!data||typeof data.to!=="string"||typeof data.text!=="string")return;
  const text=data.text.trim().slice(0,500);
  if(!text||data.to===username||socket.data.target!==data.to)return;
  const target=[...users.entries()].find(([,u])=>u.username===data.to);
  if(!target)return;
  const msg={from:username,to:data.to,text};
  socket.emit("private-message",msg);
  io.to(target[0]).emit("private-message",msg);
 });
 socket.on("disconnect",()=>{
  users.delete(socket.id);
  broadcast();
 });
});

server.listen(process.env.PORT || 3000,"0.0.0.0",()=>console.log("Chat server running on port "+(process.env.PORT || 3000)));
