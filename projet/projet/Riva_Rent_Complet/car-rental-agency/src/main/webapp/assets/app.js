document.addEventListener('DOMContentLoaded',()=>{
  document.querySelectorAll('.js-print').forEach(b=>b.addEventListener('click',()=>window.print()));
  document.querySelectorAll('canvas[data-chart]').forEach(canvas=>{
    if(typeof Chart!=='function'){canvas.parentElement.hidden=true;return;}
    const table=document.getElementById(canvas.dataset.source);
    if(!table)return;
    const rows=Array.from(table.querySelectorAll('tbody tr'));
    const labels=rows.map(r=>r.cells[0].textContent.trim());
    const values=rows.map(r=>Number(r.cells[1].textContent.trim()));
    if(!labels.length){canvas.parentElement.hidden=true;return;}
    const colors=['#087d6b','#51798b','#b9ded4','#f4bd66','#6477a0','#8ab4c2'];
    const pie=canvas.dataset.chart==='doughnut';
    new Chart(canvas,{type:canvas.dataset.chart,data:{labels,datasets:[{label:'Revenus HT (MAD)',data:values,backgroundColor:pie?colors:'#087d6b',borderRadius:pie?0:5,borderWidth:0}]},options:{responsive:true,maintainAspectRatio:false,plugins:{legend:{display:pie,position:'bottom'}},...(pie?{cutout:'64%'}:{scales:{y:{beginAtZero:true,grid:{color:'#e7edef'}},x:{grid:{display:false}}}})}});
  });
});
