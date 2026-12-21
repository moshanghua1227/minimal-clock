from playwright.sync_api import sync_playwright
from pathlib import Path
import os
ROOT = Path(__file__).resolve().parents[1]
with sync_playwright() as p:
 b=p.chromium.launch(executable_path=os.environ.get('CHROMIUM_PATH'),args=['--no-sandbox','--disable-gpu'])
 a=b.new_page();a.on('pageerror',lambda e: (_ for _ in ()).throw(AssertionError(e)));a.goto((ROOT / 'app/src/main/assets/index.html').resolve().as_uri())
 for w,h in [(1008,672),(672,1008),(840,560),(560,840),(360,740),(740,360)]:
  a.set_viewport_size(dict(width=w,height=h))
  a.wait_for_timeout(90)
  print(w,a.evaluate("""()=>[document.querySelectorAll('img').length,...['header','.line','.face','.rail','footer'].map(s=>{let r=document.querySelector(s).getBoundingClientRect();return [Math.round(r.top),Math.round(r.bottom)]})]"""))

 a.set_viewport_size(dict(width=1008,height=672))
 a.evaluate("""()=>{for(let i=0;i<100;i++){displayNumber(cards[0],pad(i));if(cards[0].textContent!==pad(i)||cards[0].getAnimations({subtree:true}).length)throw Error("display")};tick()}""")
 def click(s):a.click(s,timeout=1800)
 click('#settings');click('#h12');click('#close');click('text=专注');click('#edit');a.fill('#study','1');click('#apply');click('#play');a.wait_for_timeout(1100);click('#play');assert a.evaluate('state.t[1].used>=1000')
 click('#play');a.reload();assert a.evaluate('state.t[1].start>0');a.evaluate('state.t[1].start-=61000;tick()');assert a.evaluate('state.history[day(new Date())]===1 && state.t[1].rest')
 click('text=正计时');click('#play');click('#reset');click('text=倒计时');click('#play');a.evaluate('state.t[3].start-=601000;tick()');assert a.evaluate('state.t[3].done');click('text=统计');print(a.inner_text('#panel'))
