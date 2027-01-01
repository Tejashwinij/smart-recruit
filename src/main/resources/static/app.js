const $=s=>document.querySelector(s);
const esc=v=>String(v??'').replace(/[&<>"']/g,c=>`&#${c.charCodeAt(0)};`);
let user, jobList=[], appList=[];
const say=(t,type='info')=>$('#msg').innerHTML=`<div class="alert alert-${type}">${esc(t)}</div>`;
async function api(url,method='GET',body){
  const o={method,headers:{}};
  if(method!=='GET'){const t=await (await fetch('/api/csrf')).json();o.headers[t.header]=t.token;}
  if(body instanceof FormData||body instanceof URLSearchParams)o.body=body;
  else if(body){o.headers['Content-Type']='application/json';o.body=JSON.stringify(body);}
  const r=await fetch(url,o), text=await r.text();
  let data={}; try{data=text?JSON.parse(text):{};}catch(e){}
  if(!r.ok){const m=data.message||(r.status===401?'Check your email and password':'Request failed');say(m,'danger');throw new Error(m);}
  return data;
}
const field=(n,label,type='text',v='')=>`<label class="form-label w-100">${label}<input class="form-control" name="${n}" type="${type}" value="${esc(v)}"></label>`;
const values=f=>Object.fromEntries(new FormData(f));
const journey=`<svg viewBox="0 0 360 160" style="width:100%;max-width:30rem" role="img" aria-label="A person applies, attends an interview and gets selected">
<style>
.j *{animation-duration:9s;animation-iteration-count:infinite;animation-timing-function:linear}
.j text{fill:#fff;font-size:14px;text-anchor:middle}.j .dot{fill:#12343b;stroke:#fff;stroke-width:3}
.j .man{stroke:#fff;stroke-width:4;stroke-linecap:round;fill:none;transform:translateX(300px);animation-name:walk}
.j .s1{animation-name:on1}.j .s2{animation-name:on2}.j .s3{animation-name:on3}
.j .p1{opacity:0;animation-name:p1}.j .p2{opacity:0;animation-name:p2}.j .p3{animation-name:p3}.j .down{opacity:0;animation-name:down}
.j .l1,.j .l2{transform-origin:0 85px;animation-name:step}.j .l2{animation-name:step2}
@keyframes walk{0%,25%{transform:translateX(60px)}35%,58%{transform:translateX(180px)}68%,100%{transform:translateX(300px)}}
@keyframes on1{0%,5%{fill:#12343b}8%,100%{fill:#f2b84b}}
@keyframes on2{0%,36%{fill:#12343b}39%,100%{fill:#f2b84b}}
@keyframes on3{0%,69%{fill:#12343b}72%,100%{fill:#5fd0a8}}
@keyframes p1{0%,25%{opacity:1}26%,100%{opacity:0}}
@keyframes p2{0%,35%{opacity:0}36%,58%{opacity:1}59%,100%{opacity:0}}
@keyframes p3{0%,68%{opacity:0}69%,100%{opacity:1}}
@keyframes down{0%,68%{opacity:1}69%,100%{opacity:0}}
@keyframes step{0%,25%,35%,58%,68%,100%{transform:rotate(0)}27%,31%,60%,64%{transform:rotate(22deg)}29%,33%,62%,66%{transform:rotate(-22deg)}}
@keyframes step2{0%,25%,35%,58%,68%,100%{transform:rotate(0)}27%,31%,60%,64%{transform:rotate(-22deg)}29%,33%,62%,66%{transform:rotate(22deg)}}
@media(prefers-reduced-motion:reduce){.j *{animation:none!important}}
</style>
<g class="j"><path d="M60 125H300" stroke="#ffffff55" stroke-width="3"/>
<circle class="dot s1" cx="60" cy="125" r="9"/><circle class="dot s2" cx="180" cy="125" r="9"/><circle class="dot s3" cx="300" cy="125" r="9"/>
<text x="60" y="153">Applied</text><text x="180" y="153">Interview</text><text x="300" y="153">Selected</text>
<g class="man"><circle cx="0" cy="38" r="11"/><path d="M0 50V85"/><path class="l1" d="M0 85L-7 113"/><path class="l2" d="M0 85L7 113"/>
<path class="down" d="M0 58L-15 76M0 58L15 76"/>
<g class="p1"><rect x="16" y="64" width="18" height="23" fill="#fff"/><path d="M20 71h10M20 77h10" stroke="#12343b" stroke-width="2"/></g>
<g class="p2"><rect x="15" y="14" width="34" height="22" rx="8" fill="#f2b84b" stroke="none"/><path d="M23 25h.1M32 25h.1M41 25h.1" stroke="#12343b"/></g>
<g class="p3"><path d="M0 58L-19 36M0 58L19 36"/><path d="M-28 20l6 6M28 20l-6 6M0 8v9" stroke="#f2b84b"/></g></g></g></svg>`;
function landing(){
  document.body.classList.add('out'); $('#nav').innerHTML='';
  const skills=['Java','MySQL','HTML','CSS','REST API','Spring Boot'];
  $('#view').innerHTML=`<div class="land"><section class="pitch"><p class="fw-bold fs-4">Shortlist</p><h1>Hire on evidence you can check</h1>
  <p class="lead">Every match score shows which skills were found and which are missing.</p>
  ${journey}
  <div class="sheet"><div class="d-flex justify-content-between align-items-end"><span>Example: Java Developer</span><b class="fs-2">83.33%</b></div>
  <ul class="list-unstyled mb-2">${skills.map(k=>`<li>${k}${k==='Spring Boot'?'<span class="no">Missing</span>':'<span>Found</span>'}</li>`).join('')}</ul><small>Scores come from keyword matching, not AI.</small></div></section>
  <section class="entry"><div class="tabs mb-3"><button id="tin">Sign in</button><button id="tup">Create account</button></div>
  <form id="in">${field('username','Email','email')}${field('password','Password','password')}<button class="btn btn-primary w-100">Sign in</button></form>
  <form id="up">${field('name','Full name')}${field('email','Email','email')}${field('password','Password (8+ characters)','password')}
  <label class="w-100 mb-2">I am a<select class="form-select" name="role"><option value="CANDIDATE">Candidate looking for a job</option><option value="RECRUITER">Recruiter hiring people</option></select></label>${field('company','Company (recruiters only)')}<button class="btn btn-primary w-100">Create account</button></form></section></div>`;
  const tab=up=>{$('#up').hidden=!up;$('#in').hidden=up;$('#tup').setAttribute('aria-pressed',up);$('#tin').setAttribute('aria-pressed',!up);$('#msg').innerHTML='';};
  $('#tin').onclick=()=>tab(false); $('#tup').onclick=()=>tab(true); tab(false);
  $('#in').onsubmit=async e=>{e.preventDefault();await api('/api/login','POST',new URLSearchParams(new FormData(e.target)));start();};
  $('#up').onsubmit=async e=>{e.preventDefault();await api('/api/register','POST',values(e.target));e.target.reset();tab(false);say('Account created. Sign in now.','success');};
}
async function start(){
  const r=await fetch('/api/me'); if(!r.ok)return landing();
  user=await r.json(); document.body.classList.remove('out'); $('#msg').innerHTML='';
  const items=user.role==='RECRUITER'?{Dashboard:dashboard,Jobs:recruiterJobs}:{'Find jobs':findJobs,'My applications':myApps,'Profile and resume':profile};
  $('#nav').innerHTML='';
  for(const [name,fn] of Object.entries({...items,'Sign out':async()=>{await api('/api/logout','POST');landing();}})){
    const b=document.createElement('button');b.className='btn';b.textContent=name;b.onclick=()=>{$('#msg').innerHTML='';fn();};$('#nav').append(b);
  }
  Object.values(items)[0]();
}
const jobCard=(j,action)=>`<div class="card mb-3"><div class="card-body"><h5>${esc(j.title)}</h5><p class="mb-1">${esc(j.location)}, ${j.minExperience}+ years</p><p>${esc(j.description)}</p><p class="mb-1"><b>Skills:</b> ${esc(j.skills)}</p><p><b>Eligibility:</b> ${esc(j.qualifications)}</p>${action}</div></div>`;
async function findJobs(q=''){
  const jobs=await api('/api/jobs?q='+encodeURIComponent(q));
  $('#view').innerHTML=`<h1>Find jobs</h1><input id="q" class="form-control mb-3" placeholder="Search role, skill or location, then press Enter" value="${esc(q)}">`+(jobs.map(j=>jobCard(j,`<button class="btn btn-primary" onclick="applyJob(${j.id})">Apply</button>`)).join('')||'No matching jobs yet.');
  $('#q').onchange=e=>findJobs(e.target.value);
}
async function applyJob(id){await api('/api/candidate/apply/'+id,'POST');say('Application sent','success');}
async function myApps(){
  const a=await api('/api/applications');
  $('#view').innerHTML='<h1>My applications</h1>'+(a.map(x=>`<div class="card mb-2"><div class="card-body"><h5>${esc(x.job)}</h5><span class="badge text-bg-primary">${esc(x.status)}</span><div class="small mt-2">${x.history.map(esc).join('<br>')}</div></div></div>`).join('')||'You have not applied yet.');
}
async function profile(){
  const p=await api('/api/candidate/profile');
  $('#view').innerHTML=`<h1>Profile and resume</h1><form id="p">${field('headline','Headline','text',p.headline)}${field('phone','Phone','tel',p.phone)}${field('location','Location','text',p.location)}<button class="btn btn-primary">Save profile</button></form>
  <hr><form id="r"><input class="form-control mb-2" type="file" name="file" accept=".pdf,.docx" required aria-label="Resume file"><button class="btn btn-primary">Upload resume</button></form>`;
  $('#p').onsubmit=async e=>{e.preventDefault();await api('/api/candidate/profile','PUT',values(e.target));say('Profile saved','success');};
  $('#r').onsubmit=async e=>{e.preventDefault();const d=await api('/api/candidate/resume','POST',new FormData(e.target));say('Resume uploaded. Skills found: '+(d.skills.join(', ')||'none'),'success');};
}
async function recruiterJobs(){
  jobList=await api('/api/recruiter/jobs');
  $('#view').innerHTML='<h1>Jobs</h1><button class="btn btn-primary mb-3" onclick="jobForm()">New job</button>'+jobList.map(j=>jobCard(j,`<span class="badge text-bg-secondary me-2">${j.published?'Published':'Draft'}</span><button class="btn btn-sm btn-outline-dark" onclick="jobForm(${j.id})">Edit</button>`)).join('');
}
function jobForm(id){
  const j=jobList.find(x=>x.id===id)||{};
  $('#view').innerHTML=`<h1>${id?'Edit':'New'} job</h1><form id="j">${field('title','Title','text',j.title)}${field('location','Location','text',j.location)}${field('description','Description','text',j.description)}${field('qualifications','Qualifications','text',j.qualifications)}${field('minExperience','Minimum years','number',j.minExperience||0)}${field('skills','Required skills, comma separated','text',j.skills)}
  <label class="d-block mb-2"><input type="checkbox" name="published" ${j.published?'checked':''}> Publish</label><button class="btn btn-primary">Save job</button></form>`;
  $('#j').onsubmit=async e=>{e.preventDefault();const v=values(e.target);v.published=!!v.published;v.minExperience=Number(v.minExperience);await api('/api/recruiter/jobs'+(id?'/'+id:''),id?'PUT':'POST',v);recruiterJobs();};
}
async function dashboard(){
  const jobs=await api('/api/recruiter/jobs'); appList=await api('/api/applications');
  const count=s=>appList.filter(a=>s.includes(a.status)).length;
  const cards={'Job openings':jobs.length,'Applications':appList.length,'Resumes scanned':appList.filter(a=>a.score!=null).length,'Shortlisted':count(['SHORTLISTED']),'Awaiting review':count(['APPLIED','UNDER_REVIEW'])};
  $('#view').innerHTML=`<h1>Dashboard</h1><div class="row g-2 mb-3">${Object.entries(cards).map(([k,v])=>`<div class="col"><div class="card card-body"><b class="fs-3">${v}</b>${k}</div></div>`).join('')}</div>
  <input id="f" class="form-control mb-2" placeholder="Filter by name, job or status"><input id="min" type="number" class="form-control mb-2" placeholder="Minimum score %"><div class="table-responsive"><table class="table bg-white"><thead><tr><th>Rank</th><th>Candidate</th><th>Match</th><th>Skills</th><th>Actions</th></tr></thead><tbody id="rows"></tbody></table></div>`;
  $('#f').oninput=$('#min').oninput=rows; rows();
}
function rows(){
  const q=$('#f').value.toLowerCase(), min=Number($('#min').value);
  const stages=['APPLIED','UNDER_REVIEW','SHORTLISTED','INTERVIEW_SCHEDULED','SELECTED','REJECTED'];
  $('#rows').innerHTML=appList.filter(a=>(a.candidate+a.job+a.status).toLowerCase().includes(q)&&a.score>=min).map((a,i)=>`<tr><td>${i+1}</td><td><b>${esc(a.candidate)}</b><br>${esc(a.job)}<br><small>${esc(a.contact)}<br>${a.experience} years. ${esc(a.education)}</small></td>
  <td style="min-width:110px">${a.score}%<div class="progress"><div class="progress-bar" style="width:${a.score}%"></div></div></td><td><small>Matched: ${esc(a.matched)}<br><span class="text-danger">Missing: ${esc(a.missing)||'none'}</span></small></td>
  <td><select class="form-select form-select-sm mb-1" aria-label="Status" onchange="setStatus(${a.id},this.value)">${stages.map(s=>`<option ${s===a.status?'selected':''}>${s}</option>`).join('')}</select>
  <button class="btn btn-sm btn-primary" onclick="setStatus(${a.id},'SHORTLISTED')">Shortlist</button> <button class="btn btn-sm btn-outline-danger" onclick="setStatus(${a.id},'REJECTED')">Reject</button> <a href="/api/recruiter/applications/${a.id}/resume">Download resume</a></td></tr>`).join('');
}
async function setStatus(id,status){
  const notes=status==='INTERVIEW_SCHEDULED'?prompt('Interview date, time and details')||'':'';
  await api('/api/recruiter/applications/'+id,'PUT',{status,notes});dashboard();
}
start();
