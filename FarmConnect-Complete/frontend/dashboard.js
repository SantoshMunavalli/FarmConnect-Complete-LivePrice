"use strict";
const API_URL = window.FARMCONNECT_API_URL || "http://localhost:8080/api";
const role = document.body.dataset.role;
const $ = id => document.getElementById(id);
const token = localStorage.getItem("farmconnectToken");
let user = null, myCrops = [], myOrders = [], editCropId = null;
try { user = JSON.parse(localStorage.getItem("farmconnectUser") || "null"); } catch {}
if (!token || !user || user.role !== role) { window.location.replace("index.html#login"); }
const cropOptions = ["Tomato","Onion","Potato","Carrot","Rice","Cabbage","Banana","Mango","Wheat","Maize","Beans","Chilli"];
function esc(v) { return String(v ?? "").replace(/[&<>"']/g, c => ({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c])); }
function money(v) { return "₹" + Number(v || 0).toLocaleString("en-IN", {minimumFractionDigits:2,maximumFractionDigits:2}); }
function notify(message) { const el=$("toast"); if(!el) return alert(message); el.textContent=message; el.classList.add("show"); setTimeout(()=>el.classList.remove("show"),3200); }
async function api(path, options={}) {
  let response;
  try { response=await fetch(`${API_URL}${path}`, { ...options, headers:{"Content-Type":"application/json", ...(token?{Authorization:`Bearer ${token}`} : {}), ...(options.headers||{})} }); }
  catch { throw new Error("Cannot connect to the backend. Start Spring Boot and verify config.js."); }
  const raw=await response.text(); let body=null; try { body=raw?JSON.parse(raw):null; } catch { body=raw; }
  if(!response.ok) throw new Error(body?.error || body?.message || (typeof body==="string"?body:`Request failed (${response.status})`));
  return body;
}
function makeTable(headers, rows) { if(!rows.length) return '<p class="empty">No records available yet.</p>'; return `<div class="table-wrap"><table><thead><tr>${headers.map(h=>`<th>${h}</th>`).join("")}</tr></thead><tbody>${rows.join("")}</tbody></table></div>`; }
function setOptions(select, values, includeAll=false) { if(!select) return; const old=select.value; select.innerHTML=(includeAll?'<option value="">All crops</option>':'')+values.map(v=>`<option value="${esc(v)}">${esc(v)}</option>`).join(""); if(values.includes(old)) select.value=old; }
function showSection(name) { const target=document.querySelector(`[data-section="${name}"]`); if(!target)return; document.querySelectorAll("main [data-section]").forEach(s=>s.hidden=s!==target); document.querySelectorAll("[data-view]").forEach(b=>b.classList.toggle("active",b.dataset.view===name)); if(name==="overview") renderOverview(); if(name==="crops") renderCrops(); if(name==="orders") renderOrders(); if(name==="contacts") loadProfile(); if(name==="prediction") loadPredictionOptions(); }
document.querySelectorAll("[data-view]").forEach(b=>b.addEventListener("click",()=>showSection(b.dataset.view)));
$("logoutButton")?.addEventListener("click",()=>{localStorage.removeItem("farmconnectToken");localStorage.removeItem("farmconnectUser");window.location.href="index.html#login";});
if(user){ $("userName").textContent=user.fullName; $("avatar").textContent=(user.fullName||role).charAt(0).toUpperCase(); }
setOptions($("cropName"),cropOptions); setOptions($("predCrop"),cropOptions);
async function loadData() {
  try {
    const [crops,orders] = await Promise.all([
      api(role==="FARMER"?"/crops/my":"/crops"), api("/orders/my")
    ]);
    myCrops = role==="FARMER"?crops:(crops||[]); myOrders=orders||[];
    renderOverview(); renderCrops(); renderOrders();
  } catch(e) { notify(e.message); }
}
function renderOverview() {
  const stats=$("stats"); if(!stats)return;
  const count=role==="FARMER"?myCrops.filter(c=>c.available).length:myCrops.length;
  const pending=myOrders.filter(o=>o.status==="PENDING").length;
  const total=role==="FARMER"?myOrders.filter(o=>o.status==="ACCEPTED"||o.status==="DELIVERED").reduce((n,o)=>n+Number(o.totalAmount),0):myOrders.reduce((n,o)=>n+Number(o.totalAmount),0);
  const tiles=role==="FARMER"?[["🌱","Active Listings",count],["📦","Incoming Orders",myOrders.length],["⏳","Pending Requests",pending],["₹","Order Value",money(total)]]:[["🌾","Available Crops",myCrops.filter(c=>c.available).length],["📦","My Orders",myOrders.length],["⏳","Pending Orders",pending],["₹","Order Value",money(total)]];
  stats.innerHTML=tiles.map(t=>`<article class="card stat"><div class="ico">${t[0]}</div><b>${esc(t[2])}</b><span>${esc(t[1])}</span></article>`).join("");
  const recent=$("recent"); if(recent) recent.innerHTML=makeTable(["Order","Crop","Quantity","Total","Status"],myOrders.slice(0,5).map(o=>`<tr><td>#${o.id}</td><td>${esc(o.cropName)}</td><td>${o.quantityKg} kg</td><td>${money(o.totalAmount)}</td><td><span class="badge ${esc(o.status)}">${esc(o.status)}</span></td></tr>`));
}
async function renderCrops() {
  const area=$("cropArea"); if(!area)return;
  try {
    if(role==="FARMER") myCrops=await api("/crops/my");
    else { const q=new URLSearchParams(); if($("search")?.value.trim())q.set("search",$("search").value.trim()); if($("qFilter")?.value)q.set("quality",$("qFilter").value); myCrops=await api(`/crops${q.size?`?${q}`:""}`); }
    if(role==="FARMER") {
      area.innerHTML=makeTable(["Crop","Quantity","Quality","Location","Price/kg","Availability","Actions"],myCrops.map(c=>`<tr><td>${esc(c.cropName)}</td><td>${c.quantityKg} kg</td><td>${esc(c.quality)}</td><td>${esc(c.location)}</td><td>${money(c.pricePerKg)}</td><td>${c.available?"Available":"Sold out"}</td><td><button class="btn btn-outline btn-sm" data-edit-crop="${c.id}">Edit</button> <button class="btn btn-red btn-sm" data-delete-crop="${c.id}">Delete</button></td></tr>`));
    } else {
      area.innerHTML=myCrops.length?`<div class="crop-cards">${myCrops.filter(c=>c.available).map(c=>`<article class="card crop-card"><div class="crop-emoji">🌾</div><h3>${esc(c.cropName)}</h3><p>Farmer: ${esc(c.farmerName)}</p><p>Location: ${esc(c.location)}</p><p>Quality: <b>${esc(c.quality)}</b></p><p>Available: ${esc(c.quantityKg)} kg</p><div class="price">${money(c.pricePerKg)} <small>/ kg</small></div><form data-order-form="${c.id}" class="order-form"><label>Order quantity (kg)</label><input name="quantityKg" type="number" min="0.01" max="${Number(c.quantityKg)}" step="0.01" required><button class="btn btn-green" type="submit">Place Order</button></form></article>`).join("")}</div>`:'<p class="empty">No available crops match your search.</p>';
    }
    renderOverview();
  } catch(e) { area.innerHTML=`<p class="empty">${esc(e.message)}</p>`; }
}
$("search")?.addEventListener("input",()=>renderCrops()); $("qFilter")?.addEventListener("change",()=>renderCrops());
$("cropForm")?.addEventListener("submit",async e=>{e.preventDefault();const data=Object.fromEntries(new FormData(e.currentTarget));const body={cropName:data.cropName,quantityKg:Number(data.quantityKg),quality:data.quality,location:data.location.trim(),pricePerKg:Number(data.pricePerKg)};try{await api(editCropId?`/crops/${editCropId}`:"/crops",{method:editCropId?"PUT":"POST",body:JSON.stringify(body)});e.currentTarget.reset();editCropId=null;$("cropFormTitle").textContent="Add a New Crop Listing";$("cropSubmit").textContent="+ List Crop";$("cancelEdit").hidden=true;notify("Crop listing saved.");await loadData();}catch(err){notify(err.message);}});
$("cancelEdit")?.addEventListener("click",()=>{editCropId=null;$("cropForm").reset();$("cropFormTitle").textContent="Add a New Crop Listing";$("cropSubmit").textContent="+ List Crop";$("cancelEdit").hidden=true;});
document.addEventListener("click",async e=>{const del=e.target.closest("[data-delete-crop]");const edit=e.target.closest("[data-edit-crop]");if(del&&role==="FARMER"){if(!confirm("Delete this crop listing?"))return;try{await api(`/crops/${del.dataset.deleteCrop}`,{method:"DELETE"});notify("Crop listing deleted.");await loadData();}catch(err){notify(err.message);}}if(edit&&role==="FARMER"){const c=myCrops.find(x=>String(x.id)===edit.dataset.editCrop);if(!c)return;editCropId=c.id;$("cropName").value=c.cropName;$("quantityKg").value=c.quantityKg;$("quality").value=c.quality;$("location").value=c.location;$("pricePerKg").value=c.pricePerKg;$("cropFormTitle").textContent="Edit Crop Listing";$("cropSubmit").textContent="Save Changes";$("cancelEdit").hidden=false;showSection("crops");window.scrollTo({top:0,behavior:"smooth"});}});
document.addEventListener("submit",async e=>{const form=e.target.closest("[data-order-form]");if(!form||role!=="BUYER")return;e.preventDefault();const quantityKg=Number(new FormData(form).get("quantityKg"));try{await api("/orders",{method:"POST",body:JSON.stringify({cropId:Number(form.dataset.orderForm),quantityKg})});notify("Order placed successfully.");await loadData();showSection("orders");}catch(err){notify(err.message);}});
async function renderOrders(){const area=$("orderArea");if(!area)return;try{myOrders=await api("/orders/my");area.innerHTML=makeTable(["Order","Crop","Quantity","Other party","Price/kg","Total","Status","Action"],myOrders.map(o=>{let actions="";if(role==="FARMER"&&o.status==="PENDING")actions=`<button class="btn btn-green btn-sm" data-order-action="ACCEPTED" data-order-id="${o.id}">Accept</button> <button class="btn btn-red btn-sm" data-order-action="REJECTED" data-order-id="${o.id}">Reject</button>`;if(role==="FARMER"&&o.status==="ACCEPTED")actions=`<button class="btn btn-outline btn-sm" data-order-action="DELIVERED" data-order-id="${o.id}">Mark Delivered</button>`;if(role==="BUYER"&&o.status==="PENDING")actions=`<button class="btn btn-red btn-sm" data-order-action="CANCELLED" data-order-id="${o.id}">Cancel</button>`;return `<tr><td>#${o.id}</td><td>${esc(o.cropName)}</td><td>${o.quantityKg} kg</td><td>${esc(role==="FARMER"?o.buyerName:o.farmerName)}</td><td>${money(o.pricePerKg)}</td><td>${money(o.totalAmount)}</td><td><span class="badge ${esc(o.status)}">${esc(o.status)}</span></td><td>${actions||"—"}</td></tr>`;}));}catch(e){area.innerHTML=`<p class="empty">${esc(e.message)}</p>`;}}
document.addEventListener("click",async e=>{const b=e.target.closest("[data-order-action]");if(!b)return;try{await api(`/orders/${b.dataset.orderId}/status`,{method:"PATCH",body:JSON.stringify({status:b.dataset.orderAction})});notify("Order status updated.");await loadData();}catch(err){notify(err.message);}});
async function loadProfile(){const form=$("contactForm");if(!form)return;try{const p=await api("/profiles/me");form.elements.email.value=p.email||"";form.elements.location.value=p.location||"";form.elements.address.value=p.address||"";$("contactDisplay").innerHTML=`<p><strong>Name:</strong> ${esc(p.fullName||user.fullName)}</p><p><strong>Mobile:</strong> ${esc(p.mobile||user.mobile)}</p><p><strong>Email:</strong> ${esc(p.email||"Not provided")}</p><p><strong>Location:</strong> ${esc(p.location||"Not provided")}</p><p><strong>Address:</strong> ${esc(p.address||"Not provided")}</p>`;}catch(e){notify(e.message);}}
$("contactForm")?.addEventListener("submit",async e=>{e.preventDefault();const data=Object.fromEntries(new FormData(e.currentTarget));try{await api("/profiles/me",{method:"PUT",body:JSON.stringify(data)});notify("Contact details saved.");await loadProfile();}catch(err){notify(err.message);}});
async function loadPredictionOptions(){const select=$("predCrop");if(!select)return;try{const names=await api("/predictions/crops");const list=Array.isArray(names)?names.map(x=>typeof x==="string"?x:(x.cropName||x.name)).filter(Boolean):cropOptions;setOptions(select,list);if(!select.value&&list.length)select.value=list[0];}catch{setOptions(select,cropOptions);}}
$("predictButton")?.addEventListener("click",async()=>{
  const area=$("predArea");
  const cropName=$("predCrop").value;
  const state=$("predState")?.value.trim()||"";
  if(!cropName){notify("Select a crop first.");return;}
  area.innerHTML='<p class="empty">Fetching live market rates & calculating estimate…</p>';
  try{
    const reqBody=state?{cropName,state}:{cropName};
    const r=await api("/predictions",{method:"POST",body:JSON.stringify(reqBody)});
    const live=r.liveData||{};
    const liveRecords=Array.isArray(live.records)?live.records:[];
    const liveBadge=live.available
      ?'<span class="badge ACCEPTED">LIVE MANDI DATA</span>'
      :'<span class="badge PENDING">HISTORICAL DATASET</span>';
    const liveTableHtml=liveRecords.length
      ?`<div class="card" style="margin-top:18px"><h2>Live Mandi Market Rates (${esc(r.cropName||cropName)})</h2><p class="note">${esc(live.statusMessage||"")}</p>${makeTable(["Market","District / State","Variety","Arrival Date","Min/kg","Modal/kg","Max/kg"],liveRecords.map(m=>`<tr><td>${esc(m.market)}</td><td>${esc([m.district,m.state].filter(Boolean).join(", ")||"—")}</td><td>${esc(m.variety)}</td><td>${esc(m.arrivalDate)}</td><td>${money(m.minPricePerKg)}</td><td><b>${money(m.modalPricePerKg)}</b></td><td>${money(m.maxPricePerKg)}</td></tr>`))}</div>`
      :`<div class="card" style="margin-top:18px"><h2>Live Mandi Feed Status</h2><p class="note">${esc(live.statusMessage||"Using historical dataset.")}</p></div>`;

    let farmerActionHtml="";
    if(role==="FARMER"){
      const matchingCrops=myCrops.filter(c=>c.cropName.toLowerCase()===(r.cropName||cropName).toLowerCase());
      const targetOptions=matchingCrops.length
        ?`<option value="NEW">+ Create New ${esc(r.cropName||cropName)} Listing</option>`+matchingCrops.map(c=>`<option value="${c.id}">Update Listing #${c.id} (${c.quantityKg} kg @ ${money(c.pricePerKg)}/kg)</option>`).join("")
        :`<option value="NEW">+ Create New ${esc(r.cropName||cropName)} Listing</option>`;
      farmerActionHtml=`
        <div class="card" style="margin-top:18px">
          <h2>Set Your Expected Price for ${esc(r.cropName||cropName)}</h2>
          <p>Compare the live & AI-predicted rate above, then enter your expected selling price.</p>
          <form id="predExpectedForm" class="form-grid">
            <div>
              <label for="predTargetCrop">Apply To</label>
              <select id="predTargetCrop" name="targetCrop">${targetOptions}</select>
            </div>
            <div>
              <label for="predExpectedPrice">Your Expected Price (₹/kg)</label>
              <input id="predExpectedPrice" name="expectedPrice" type="number" min="0.01" step="0.01" value="${Number(r.predictedPrice||0).toFixed(2)}" required>
            </div>
            <div id="predNewCropFields" class="full-field form-grid" style="margin-top:0">
              <div>
                <label for="predQuantityKg">Quantity (kg)</label>
                <input id="predQuantityKg" name="quantityKg" type="number" min="0.01" step="0.01" placeholder="e.g. 100">
              </div>
              <div>
                <label for="predQuality">Quality</label>
                <select id="predQuality" name="quality"><option value="A">A</option><option value="B">B</option><option value="C">C</option></select>
              </div>
              <div class="full-field">
                <label for="predLocation">Farm / Village Location</label>
                <input id="predLocation" name="location" maxlength="160" placeholder="Enter your village or city">
              </div>
            </div>
            <div class="form-actions full-field">
              <button class="btn btn-green" type="submit">Save Expected Price</button>
              <button class="btn btn-outline" type="button" id="usePredictedBtn">Use AI Predicted Price (${money(r.predictedPrice)})</button>
            </div>
          </form>
        </div>`;
    }

    area.innerHTML=`
      <div class="grid2 prediction-results">
        <div class="card">
          <h2>${esc(r.cropName||cropName)} Price Estimate ${liveBadge}</h2>
          <p class="note">${live.available?"Live Mandi Modal Average":"Last observed price"}</p>
          <div class="big">${money(r.liveModalPrice??r.currentPrice)}/kg</div>
          <p class="note">AI Estimated Next-Month Price</p>
          <div class="big">${money(r.predictedPrice)}/kg</div>
        </div>
        <div class="card">
          <h2>Prediction Information</h2>
          <p><strong>Method:</strong> ${esc(r.method||"Linear Regression")}</p>
          <p><strong>Data points:</strong> ${esc(r.dataPoints??"—")}</p>
          <p><strong>Last observed:</strong> ${esc(r.lastObservedOn||"—")}</p>
          <p><strong>Source:</strong> ${esc(r.source||"Historical crop-price dataset")}</p>
          <p class="note">This is an estimate, not a guaranteed selling price.</p>
        </div>
      </div>
      ${liveTableHtml}
      ${farmerActionHtml}`;

    if(role==="FARMER"){
      const targetSel=$("predTargetCrop");
      const newFields=$("predNewCropFields");
      const toggleNewFields=()=>{ if(newFields) newFields.hidden = targetSel.value !== "NEW"; };
      targetSel?.addEventListener("change",toggleNewFields);
      toggleNewFields();

      $("usePredictedBtn")?.addEventListener("click",()=>{
        const inp=$("predExpectedPrice");
        if(inp) inp.value=Number(r.predictedPrice||0).toFixed(2);
      });

      $("predExpectedForm")?.addEventListener("submit",async ev=>{
        ev.preventDefault();
        const fd=new FormData(ev.currentTarget);
        const expectedPrice=Number(fd.get("expectedPrice"));
        if(!expectedPrice||expectedPrice<=0){notify("Enter a valid expected price.");return;}
        const targetId=fd.get("targetCrop");
        try{
          if(targetId==="NEW"){
            const quantityKg=Number(fd.get("quantityKg"));
            const quality=fd.get("quality")||"A";
            const location=String(fd.get("location")||"").trim();
            if(!quantityKg||quantityKg<=0||!location){
              notify("Enter quantity and location to create a new listing.");
              return;
            }
            await api("/crops",{method:"POST",body:JSON.stringify({
              cropName:r.cropName||cropName,
              quantityKg,
              quality,
              location,
              pricePerKg:expectedPrice
            })});
            notify(`New ${r.cropName||cropName} listing created at ${money(expectedPrice)}/kg.`);
          }else{
            const existing=myCrops.find(c=>String(c.id)===String(targetId));
            if(!existing){notify("Selected crop listing not found.");return;}
            await api(`/crops/${existing.id}`,{method:"PUT",body:JSON.stringify({
              cropName:existing.cropName,
              quantityKg:Number(existing.quantityKg),
              quality:existing.quality,
              location:existing.location,
              pricePerKg:expectedPrice
            })});
            notify(`Updated ${existing.cropName} listing price to ${money(expectedPrice)}/kg.`);
          }
          await loadData();
        }catch(err){notify(err.message);}
      });
    }
  }catch(err){
    area.innerHTML=`<p class="empty">${esc(err.message)}. Ensure the Python AI service is running on port 8000.</p>`;
  }
});
(async()=>{if(!token||!user)return;try{await api("/auth/me");await loadData();await loadProfile();showSection("overview");}catch(e){notify("Your session may have expired. Please log in again.");localStorage.removeItem("farmconnectToken");localStorage.removeItem("farmconnectUser");setTimeout(()=>window.location.replace("index.html#login"),800);}})();
