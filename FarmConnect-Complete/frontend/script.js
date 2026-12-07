"use strict";
const API_URL = window.FARMCONNECT_API_URL || "http://localhost:8080/api";
const views = [...document.querySelectorAll(".page-view")];
const navLinks = [...document.querySelectorAll(".nav-link")];
function showView(name) {
  const target = document.querySelector(`.page-view[data-section="${name}"]`);
  if (!target) return;
  views.forEach(v => v.hidden = v !== target);
  navLinks.forEach(a => { const active = a.dataset.view === name; a.classList.toggle("active", active); if(active) a.setAttribute("aria-current","page"); else a.removeAttribute("aria-current"); });
  document.getElementById("mainNav")?.classList.remove("open");
  document.querySelector(".nav-buttons")?.classList.remove("open");
  document.getElementById("menuToggle")?.setAttribute("aria-expanded","false");
  if (history.replaceState) history.replaceState(null,"",`#${name}`);
  window.scrollTo({top:0,behavior:"smooth"});
}
document.querySelectorAll("[data-view]").forEach(el => el.addEventListener("click", e => { e.preventDefault(); showView(el.dataset.view); }));
document.getElementById("menuToggle")?.addEventListener("click", () => { const nav=document.getElementById("mainNav"), buttons=document.querySelector(".nav-buttons"); const opening=!nav.classList.contains("open"); nav.classList.toggle("open",opening); buttons.classList.toggle("open",opening); document.getElementById("menuToggle").setAttribute("aria-expanded",String(opening)); });
function feedback(id, message, error=false) { const el=document.getElementById(id); el.textContent=message; el.className=`feedback ${error?"error":"success"}`; }
async function request(path, options={}) {
  let response;
  try { response = await fetch(`${API_URL}${path}`, { ...options, headers:{"Content-Type":"application/json",...(options.headers||{})} }); }
  catch { throw new Error("Cannot connect to the backend. Start Spring Boot and check the API URL."); }
  const text = await response.text(); let body=null; try { body=text?JSON.parse(text):null; } catch { body=text; }
  if(!response.ok) throw new Error(body?.error || body?.message || (typeof body === "string" ? body : `Request failed (${response.status})`));
  return body;
}
function openDashboard(auth) {
  localStorage.setItem("farmconnectToken", auth.token);
  localStorage.setItem("farmconnectUser", JSON.stringify({id:auth.id,fullName:auth.fullName,mobile:auth.mobile,role:auth.role}));
  window.location.href = auth.role === "FARMER" ? "farmer-dashboard.html" : "buyer-dashboard.html";
}
document.getElementById("loginForm").addEventListener("submit", async e => {
  e.preventDefault(); const form=e.currentTarget; const data=Object.fromEntries(new FormData(form));
  try { const auth=await request("/auth/login",{method:"POST",body:JSON.stringify(data)}); feedback("loginFeedback","Login successful. Opening your dashboard…"); openDashboard(auth); }
  catch(err) { feedback("loginFeedback",err.message,true); }
});
document.getElementById("registerForm").addEventListener("submit", async e => {
  e.preventDefault(); const form=e.currentTarget; const data=Object.fromEntries(new FormData(form)); data.fullName=data.fullName.trim();
  try { const auth=await request("/auth/register",{method:"POST",body:JSON.stringify(data)}); feedback("registerFeedback","Account created. Opening your dashboard…"); openDashboard(auth); }
  catch(err) { feedback("registerFeedback",err.message,true); }
});
const initial=location.hash.slice(1); showView(["home","about","contact","login","register"].includes(initial)?initial:"home");
