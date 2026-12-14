(function(){
  const key='asmj-shoppe-theme';
  let saved='winter';
  try{saved=localStorage.getItem(key)||'winter'}catch(e){}
  const reduced=window.matchMedia&&window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  function apply(theme){
    const winter=theme==='winter';
    document.body.classList.toggle('winter-theme',winter);
    document.querySelectorAll('[data-winter-toggle]').forEach(b=>{
      b.setAttribute('aria-pressed',String(winter));
      b.setAttribute('aria-label',winter?'Switch to original theme':'Switch to Winter Wonderland theme');
      const label=b.querySelector('[data-winter-label]'); if(label) label.textContent=winter?'Winter theme':'Original theme';
    });
    let layer=document.querySelector('.winter-snow');
    if(winter&&!reduced&&!layer){
      layer=document.createElement('div');layer.className='winter-snow';layer.setAttribute('aria-hidden','true');
      for(let i=0;i<42;i++){const f=document.createElement('i');f.className='winter-snowflake';
        f.style.setProperty('--x',(Math.random()*100)+'vw');f.style.setProperty('--s',(3+Math.random()*5)+'px');
        f.style.setProperty('--d',(8+Math.random()*13)+'s');f.style.setProperty('--delay',(-Math.random()*18)+'s');
        f.style.setProperty('--drift',(Math.random()*90-45)+'px');layer.appendChild(f);}
      document.body.appendChild(layer);
    }else if(!winter&&layer)layer.remove();
  }
  apply(saved);
  document.addEventListener('click',e=>{
    const b=e.target.closest('[data-winter-toggle]');if(!b)return;
    const next=document.body.classList.contains('winter-theme')?'original':'winter';
    try{localStorage.setItem(key,next)}catch(e){}
    apply(next);
  });
})();
