const $ = (id) => document.getElementById(id);
const DAYS = ['Sun','Mon','Tue','Wed','Thu','Fri','Sat'];
let alarms = JSON.parse(localStorage.getItem('sakuraAlarms') || '[]');
let editingId = null;

function persist(){ localStorage.setItem('sakuraAlarms', JSON.stringify(alarms)); }
function toast(message){ const el=$('toast'); el.textContent=message; el.classList.add('show'); setTimeout(()=>el.classList.remove('show'),2400); }
function clock(){
  const now=new Date();
  $('liveClock').textContent=now.toLocaleTimeString([], {hour:'2-digit',minute:'2-digit',hour12:false});
  $('todayLabel').textContent=now.toLocaleDateString([], {weekday:'long',month:'long',day:'numeric'});
}
setInterval(clock,1000); clock();

function render(){
  const list=$('alarmList');
  const active=alarms.filter(a=>a.enabled).length;
  $('alarmCount').textContent=`${active} active`;
  if(!alarms.length){list.innerHTML='<div class="empty">No alarms yet 🌸<br>Add your first little reminder!</div>';return;}
  list.innerHTML=alarms.map(a=>{
    const repeat=a.days.length ? a.days.map(d=>DAYS[(d-1)%7]).join(' · ') : 'Once';
    return `<article class="alarm-card">
      <div><div class="alarm-time">${a.time}</div><div class="alarm-label">${escapeHtml(a.label||'Wake up with Yuki ♡')}</div><div class="alarm-meta">${repeat}</div></div>
      <div class="alarm-actions"><button class="delete-btn" data-delete="${a.id}" aria-label="Delete alarm">✕</button><button class="switch ${a.enabled?'on':''}" data-toggle="${a.id}" aria-label="Toggle alarm"></button></div>
    </article>`;
  }).join('');
}
function escapeHtml(s){return String(s).replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));}
function nativeCall(method,...args){
  try{
    if(window.SakuraNative && typeof window.SakuraNative[method]==='function') return window.SakuraNative[method](...args);
  }catch(e){console.warn(e);}
  return null;
}
function syncAlarm(a){
  if(!a.enabled){nativeCall('cancelAlarm',a.id);return;}
  const [hour,minute]=a.time.split(':').map(Number);
  const result=nativeCall('scheduleAlarm',a.id,hour,minute,a.days.join(','),a.label||'Wake up with Yuki ♡');
  if(result){try{const parsed=JSON.parse(result);if(!parsed.ok)toast(parsed.error||'Could not schedule alarm');}catch(e){}}
  else toast('Preview mode: native alarm is available in the installed APK.');
}
function openModal(alarm=null){
  editingId=alarm?.id??null;
  $('modalTitle').textContent=alarm?'Edit alarm':'New alarm';
  $('alarmTime').value=alarm?.time||'07:00';
  $('alarmLabel').value=alarm?.label||'';
  document.querySelectorAll('#dayPicker button').forEach(b=>b.classList.toggle('selected',alarm?.days?.includes(Number(b.dataset.day))||false));
  $('alarmModal').classList.remove('hidden');
}
function closeModal(){$('alarmModal').classList.add('hidden');}
$('addAlarmBtn').addEventListener('click',()=>openModal());
$('closeModal').addEventListener('click',closeModal);
$('alarmModal').addEventListener('click',e=>{if(e.target===$('alarmModal'))closeModal();});
$('dayPicker').addEventListener('click',e=>{if(e.target.matches('button'))e.target.classList.toggle('selected');});
$('saveAlarm').addEventListener('click',()=>{
  const time=$('alarmTime').value;
  if(!time){toast('Choose an alarm time first');return;}
  const days=[...document.querySelectorAll('#dayPicker button.selected')].map(b=>Number(b.dataset.day));
  let alarm=alarms.find(a=>a.id===editingId);
  if(!alarm){alarm={id:Date.now()%2147483000,enabled:true};alarms.push(alarm);}
  alarm.time=time;alarm.days=days;alarm.label=$('alarmLabel').value.trim()||'Wake up with Yuki ♡';alarm.enabled=true;
  persist();syncAlarm(alarm);render();closeModal();toast('Your alarm is saved ♡');
});
$('alarmList').addEventListener('click',e=>{
  const del=e.target.closest('[data-delete]');
  const toggle=e.target.closest('[data-toggle]');
  if(del){const id=Number(del.dataset.delete);nativeCall('cancelAlarm',id);alarms=alarms.filter(a=>a.id!==id);persist();render();toast('Alarm removed');}
  if(toggle){const id=Number(toggle.dataset.toggle);const a=alarms.find(x=>x.id===id);if(a){a.enabled=!a.enabled;persist();syncAlarm(a);render();}}
});
$('settingsBtn').addEventListener('click',()=>{
  const allowed=nativeCall('canScheduleExactAlarms');
  if(allowed===false){toast('Please allow exact alarms in Android settings');nativeCall('openExactAlarmSettings');}
  else toast('Yuki says: have a lovely day! 🌸');
});
render();
