# -*- coding: utf-8 -*-
import json, os

F = json.load(open("/tmp/demo_frames/frames.json", encoding="utf-8"))
DATA = json.dumps(F, ensure_ascii=False)

MENU = [
    ("基础资料", ["供应商管理", "客户档案", "商品档案", "报价方案", "库区管理"]),
    ("采购管理", ["采购单管理", "到货登记", "入库单详情"]),
    ("销售与配送", ["销售订单", "分拣任务", "发货出库", "收款登记"]),
    ("库存管理", ["实时库存", "库存流水", "报损单", "内部调拨", "盘点单"]),
    ("报表财务", ["采购汇总", "销售汇总", "损耗汇总", "客户欠款台账", "对账单"]),
    ("单据打印", ["打印中心"]),
]

HTML = r'''<!DOCTYPE html>
<html lang="zh-CN"><head><meta charset="utf-8"><title>食材配送进销存系统 · 产品功能演示</title>
<style>
*{box-sizing:border-box}
html,body{margin:0;padding:0;width:1600px;height:900px;overflow:hidden}
body{font-family:"PingFang SC","Hiragino Sans GB","Microsoft YaHei",sans-serif;color:#22304a;background:#f3f6fa}
:root{--blue:#1668dc;--blue2:#0b4fae;--dark:#16233a;--side:#22324c;--line:#e4eaf2;--muted:#7a8aa5;--ok:#12a06a;--warn:#e08a12;--red:#d94b4b}
.app{width:1600px;height:900px;display:flex;flex-direction:column;background:#f3f6fa}
.top{height:56px;flex:none;background:#fff;border-bottom:1px solid var(--line);display:flex;align-items:center;padding:0 26px;gap:16px}
.logo{width:30px;height:30px;border-radius:8px;background:linear-gradient(135deg,#1668dc,#37c2a0);display:flex;align-items:center;justify-content:center;color:#fff;font-size:17px;font-weight:700}
.brand{font-size:17px;font-weight:700;letter-spacing:.5px}
.vr{width:1px;height:20px;background:var(--line)}
.chip{font-size:13px;color:var(--blue);background:#eaf2ff;border-radius:20px;padding:5px 13px;font-weight:600}
.top .r{margin-left:auto;display:flex;align-items:center;gap:14px;font-size:13px;color:var(--muted)}
.pg{font-size:14px;color:var(--dark);font-weight:600;font-variant-numeric:tabular-nums}
.pbar{width:170px;height:5px;background:#e8edf5;border-radius:5px;overflow:hidden}
.pbar i{display:block;height:100%;background:linear-gradient(90deg,#1668dc,#37c2a0)}
.main{flex:1;min-height:0;display:flex}
.sub{flex:none;height:126px;background:linear-gradient(100deg,#16233a,#213a5d);color:#fff;display:flex;align-items:center;padding:0 30px;gap:24px}
.sub .tag{flex:none;font-size:12px;letter-spacing:2px;color:#8fc0ff;border:1px solid #3e6396;border-radius:6px;padding:6px 10px;line-height:1.3}
.sub .txt{flex:1;min-width:0}
.sub .n{font-size:22px;line-height:1.45;font-weight:500;letter-spacing:.3px}
.sub .p{margin-top:8px;font-size:13px;color:#a9c3e6;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
.sub .num{flex:none;font-size:13px;color:#7fa6d8;text-align:right;line-height:1.8}
.sub .num b{font-size:26px;color:#fff;font-variant-numeric:tabular-nums}

/* ---------- PC ---------- */
.side{width:224px;flex:none;background:var(--side);color:#b9c7db;overflow:hidden;padding:10px 0}
.side .root{padding:9px 18px;font-size:13px;font-weight:700;color:#fff;border-bottom:1px solid #31435f;letter-spacing:1px}
.grp{padding:7px 18px 2px;font-size:10px;color:#6f88aa;letter-spacing:1px}
.it{padding:3px 18px 3px 26px;font-size:12px;line-height:15px;display:flex;align-items:center;gap:8px;border-left:3px solid transparent}
.it.on{background:#1668dc;color:#fff;border-left-color:#7cc4ff;font-weight:600}
.it .dot{width:5px;height:5px;border-radius:50%;background:#54708f}
.it.on .dot{background:#fff}
.wrap{flex:1;min-width:0;padding:18px 22px;overflow:hidden;display:flex;flex-direction:column;gap:12px}
.crumb{font-size:12px;color:var(--muted)}
.crumb b{color:var(--dark);font-weight:600}
.card{background:#fff;border:1px solid var(--line);border-radius:8px;padding:14px 16px;box-shadow:0 2px 8px rgba(24,45,80,.04)}
.card h3{margin:0 0 12px;font-size:15px;display:flex;align-items:center;gap:9px}
.card h3:before{content:"";width:4px;height:15px;background:var(--blue);border-radius:3px}
.forms{display:flex;flex-wrap:wrap;gap:9px 16px}
.fm{display:flex;align-items:center;gap:6px;font-size:12px;color:#5b6b85}
.fm span{color:#334561;font-weight:600}
.fm i{display:inline-block;min-width:110px;height:26px;line-height:26px;border:1px solid #dfe6f0;border-radius:5px;padding:0 9px;color:#8a99af;font-style:normal;background:#fbfcfe}
.btns{display:flex;flex-wrap:wrap;gap:8px;margin:12px 0}
.bt{font-size:12px;padding:6px 12px;border-radius:5px;border:1px solid #d7e3f5;color:#2b6acb;background:#f2f7ff;white-space:nowrap}
.bt.pri{background:var(--blue);color:#fff;border-color:var(--blue)}
.bt.gray{background:#f7f9fc;color:#5b6b85;border-color:#e3e9f2}
table{border-collapse:collapse;width:100%;table-layout:fixed;font-size:12px}
th,td{border:1px solid #e8edf4;padding:8px 7px;text-align:left;overflow:hidden;text-overflow:ellipsis;white-space:nowrap}
th{background:#f6f9fd;color:#405675;font-weight:600;font-size:12px}
tbody tr:nth-child(even){background:#fbfcfe}
td:first-child{color:#1668dc;font-weight:600}
.tag2{display:inline-block;padding:2px 8px;border-radius:11px;font-size:11px;background:#eaf2ff;color:#1668dc}
.tag2.g{background:#e6f7ef;color:#12a06a}.tag2.o{background:#fff3e2;color:#d4840d}.tag2.r{background:#fdeaea;color:#d94b4b}
.pager{display:flex;justify-content:flex-end;align-items:center;gap:6px;margin-top:10px;font-size:12px;color:var(--muted)}
.pager b{display:inline-block;width:24px;height:22px;line-height:22px;text-align:center;border:1px solid #e0e7f1;border-radius:4px;color:#5b6b85;font-weight:500}
.pager b.a{background:var(--blue);color:#fff;border-color:var(--blue)}
.rule{margin-top:14px;display:flex;gap:14px}.rule .b{flex:1;background:#f7faff;border:1px solid #e3ecfa;border-radius:7px;padding:11px 14px}.rule .b h5{margin:0 0 7px;font-size:12px;color:#1668dc}.rule .b li{font-size:12px;line-height:1.85;color:#4a5d78;list-style:none;padding-left:12px;position:relative}.rule .b li:before{content:"";position:absolute;left:0;top:9px;width:4px;height:4px;border-radius:50%;background:#37c2a0}.rule .b ul{margin:0;padding:0}
.note{margin-top:9px;font-size:12px;color:#527089;background:#f0f7ff;border-left:3px solid #69a7ef;padding:9px 12px;border-radius:0 5px 5px 0;line-height:1.5}
.src{font-size:11px;color:#94a3b8;margin-top:auto;text-align:right}

/* ---------- MINI ---------- */
.miniwrap{flex:1;display:flex;align-items:center;justify-content:center;gap:46px;padding:16px}
.phone{width:380px;height:690px;background:#f7f8fa;border:9px solid #1e2c42;border-radius:38px;box-shadow:0 18px 50px rgba(20,40,70,.22);overflow:hidden;display:flex;flex-direction:column;position:relative}
.status{height:26px;flex:none;background:#fff;display:flex;align-items:center;justify-content:space-between;padding:0 18px;font-size:10px;color:#333}
.nav{height:44px;flex:none;background:#fff;border-bottom:1px solid #eef0f4;display:flex;align-items:center;justify-content:center;font-size:15px;font-weight:600;position:relative}
.nav:after{content:"•••";position:absolute;right:14px;font-size:11px;color:#8b95a5;letter-spacing:1px}
.screen{flex:1;overflow:hidden;padding:12px;display:flex;flex-direction:column;gap:9px}
.mhero{background:linear-gradient(135deg,#1668dc,#2fa98c);border-radius:14px;padding:24px 18px;color:#fff}
.mhero .a{font-size:24px;font-weight:700}.mhero .b{font-size:12px;opacity:.9;margin-top:8px}
.mtitle{display:flex;justify-content:space-between;align-items:center;font-size:15px;font-weight:700;padding:2px 2px 4px}
.mtitle span{font-size:12px;color:#1668dc;font-weight:400}
.mbox{background:#fff;border-radius:10px;padding:11px 13px;font-size:13px;box-shadow:0 1px 3px rgba(20,40,70,.05)}
.mrow{display:flex;justify-content:space-between;align-items:center;gap:8px;font-size:13px}
.mrow .k{color:#334561}.mrow .v{color:#1668dc;font-size:12px}
.mfield{background:#fff;border-radius:9px;padding:9px 12px;display:flex;align-items:center;gap:10px;font-size:12px}
.mfield span{width:92px;color:#5b6b85;flex:none}.mfield i{font-style:normal;color:#a5b0c0}
.mbtn{background:#1668dc;color:#fff;border-radius:9px;padding:11px;text-align:center;font-size:14px;font-weight:600}
.mbtn.ghost{background:#fff;color:#1668dc;border:1px solid #bcd6f7}
.mnote{font-size:11px;color:#8a97a9;line-height:1.5;padding:2px 4px}
.mgroup{background:#fff;border-radius:10px;overflow:hidden}
.mgroup .h{padding:9px 13px;font-size:12px;color:#1668dc;background:#f3f8ff;font-weight:600}
.mgroup .b{padding:10px 13px;font-size:12px;color:#4a5a72}
.mstats{background:#fff;border-radius:10px;padding:13px;display:flex;justify-content:space-between;font-size:12px}
.mstats b{display:block;font-size:17px;color:#1668dc;margin-top:5px}
.mstats .r{color:#d94b4b}
.mbar{background:#fff;border-radius:10px;padding:11px 13px;display:flex;justify-content:space-between;align-items:center;font-size:13px}
.mbar b{color:#d94b4b;font-size:16px}
.tabbar{height:52px;flex:none;background:#fff;border-top:1px solid #eef0f4;display:flex}
.tabbar div{flex:1;text-align:center;font-size:11px;color:#9aa4b3;padding-top:7px}
.tabbar div.on{color:#07c160;font-weight:600}
.sideinfo{width:560px;display:flex;flex-direction:column;gap:14px}
.sideinfo h2{font-size:28px;margin:0;color:var(--dark)}
.sideinfo .lead{font-size:13px;color:var(--muted);letter-spacing:1px}
.pcard{background:#fff;border:1px solid var(--line);border-radius:10px;padding:18px 20px}
.pcard h4{margin:0 0 12px;font-size:15px;color:#1668dc}
.pcard ul{margin:0;padding-left:18px;font-size:14px;line-height:2.05;color:#3d4d66}
.fpath{font-size:12px;color:#8b99ad;background:#eef3fa;border-radius:6px;padding:9px 12px;word-break:break-all}

/* ---------- SECTION / COVER / SUMMARY ---------- */
.full{flex:1;background:radial-gradient(1200px 600px at 78% 20%,#1d4f95 0%,#122b50 55%,#0f203b 100%);color:#fff;padding:52px 66px;display:flex;flex-direction:column;justify-content:center;position:relative;overflow:hidden}
.full:after{content:"";position:absolute;right:-140px;top:-140px;width:520px;height:520px;border:1px solid rgba(255,255,255,.09);border-radius:50%}
.secnum{font-size:90px;font-weight:800;color:rgba(255,255,255,.13);line-height:1;letter-spacing:-4px}
.ftitle{font-size:46px;font-weight:700;margin:6px 0 14px;letter-spacing:2px}
.flead{font-size:16px;color:#b9d3f5;line-height:1.8;max-width:1180px}
.fpages{display:flex;flex-wrap:wrap;gap:10px;margin-top:28px;max-width:1200px}
.fpages span{font-size:14px;padding:9px 16px;border:1px solid rgba(150,195,255,.35);background:rgba(255,255,255,.07);border-radius:7px}
.fpoints{display:flex;gap:26px;margin-top:26px;font-size:13px;color:#9fc0ea;flex-wrap:wrap}
.fpoints i{font-style:normal;color:#7fd8b6;margin-right:6px}
.center{flex:1;background:radial-gradient(900px 560px at 50% 38%,#1d5299 0%,#122c53 60%,#0d1c34 100%);color:#fff;display:flex;flex-direction:column;align-items:center;justify-content:center;text-align:center;padding:40px}
.center .k{font-size:14px;letter-spacing:6px;color:#8fbcf5}
.center h1{font-size:62px;margin:22px 0 12px;letter-spacing:4px}
.center .s{font-size:20px;color:#bcd6f7}
.center .line{width:90px;height:3px;background:#37c2a0;margin:26px 0;border-radius:3px}
.center .d{font-size:15px;color:#a9c6ee;line-height:1.9;max-width:1050px}
.stats{display:flex;gap:18px;margin-top:38px}
.stats div{width:170px;padding:18px 10px;background:rgba(255,255,255,.07);border:1px solid rgba(160,205,255,.25);border-radius:12px}
.stats b{display:block;font-size:34px;color:#7fe0bd}
.stats span{font-size:13px;color:#b6cdeb}
.sum{flex:1;padding:34px 48px;display:flex;flex-direction:column;gap:22px;overflow:hidden}
.sum .h{font-size:30px;font-weight:700;color:var(--dark);display:flex;align-items:center;gap:14px}
.sum .h:before{content:"";width:7px;height:32px;background:linear-gradient(#1668dc,#37c2a0);border-radius:4px}
.sum .lead{font-size:14px;color:#6b7d96;margin-top:-12px}
.cards{display:grid;grid-template-columns:repeat(4,1fr);gap:16px;flex:1}
.cards .c{background:#fff;border:1px solid var(--line);border-radius:10px;padding:18px;box-shadow:0 3px 12px rgba(24,45,80,.05);display:flex;flex-direction:column}
.cards .c h4{margin:0 0 12px;font-size:16px;color:#1668dc;padding-bottom:10px;border-bottom:2px solid #eaf2ff}
.cards .c li{font-size:15px;line-height:2.3;color:#42546e;list-style:none;position:relative;padding-left:14px}
.cards .c li:before{content:"";position:absolute;left:0;top:12px;width:5px;height:5px;border-radius:50%;background:#37c2a0}
.cards .c ul{margin:0;padding:0}.cards .c .foot{margin-top:auto;padding-top:12px;font-size:11px;color:#9fb0c6;border-top:1px dashed #e4eaf2;letter-spacing:1px}
</style></head>
<body><div id="stage"></div>
<script>
const DATA = __DATA__;
const N = DATA.length;
const esc = s => String(s==null?'':s).replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;');
const MENU = __MENU__;
function topbar(f,i){return `<div class="top"><div class="logo">鲜</div><div class="brand">食材配送进销存系统</div><div class="vr"></div><div class="chip">${esc(f.chapter)}</div><div class="r"><span>产品功能演示 · 全功能与全页面</span><span class="pg">${String(i+1).padStart(2,'0')} / ${N}</span><div class="pbar"><i style="width:${Math.max(2,((i+1)/N*100)).toFixed(1)}%"></i></div></div></div>`}
function subbar(f,i){return `<div class="sub"><div class="tag">讲 解</div><div class="txt"><div class="n">${esc(f.narration)}</div><div class="p">${(f.points||[]).map(p=>'· '+esc(p)).join('　')}</div></div><div class="num"><b>${String(i+1).padStart(2,'0')}</b><br>${N} 帧</div></div>`}
function sidebar(active){let h=`<div class="side"><div class="root">食材配送业务</div>`;for(const [g,items] of MENU){h+=`<div class="grp">${g}</div>`;for(const it of items)h+=`<div class="it ${it===active?'on':''}"><i class="dot"></i>${it}</div>`}return h+'</div>'}
function table(cols,rows){if(!cols||!cols.length)return '';let h='<table><thead><tr>';for(const c of cols)h+=`<th>${esc(c)}</th>`;h+='</tr></thead><tbody>';for(const r of rows){h+='<tr>';for(let k=0;k<cols.length;k++){let v=esc(r[k]==null?'':r[k]);let cls='';if(/^(正常|已启用|已完成|已结清|已到齐|启用|合格|已提交|已结清)$/.test(v))cls='g';else if(/^(预警|部分收款|部分到货|待分拣|待审核|分拣中|进行中|待发货|配送中|未收款)$/.test(v))cls='o';h+=`<td>${cls?`<span class="tag2 ${cls==='g'?'g':'o'}">${v}</span>`:v}</td>`}h+='</tr>'}return h+'</tbody></table>'}
function pc(f){const cols=f.cols||[];const rows=(f.rows||[]).map(r=>{let a=r.slice();while(a.length<cols.length)a.push('');if(cols[cols.length-1]==='操作'&&!a[cols.length-1])a[cols.length-1]='详情 / 编辑';return a});let forms=(f.forms||[]).slice(0,6).map(x=>`<div class="fm"><span>${esc(x)}</span><i>请输入 / 请选择</i></div>`).join('');let btns=(f.btns||[]).slice(0,8).map((b,k)=>`<div class="bt ${k===0?'pri':(k>4?'gray':'')}">${esc(b)}</div>`).join('');
return `<div class="main">${sidebar(f.active)}<div class="wrap"><div class="crumb">首页 / 食材配送 / ${esc(f.chapter)} / <b>${esc(f.title)}</b></div>
<div class="card"><h3>查询条件</h3><div class="forms">${forms||'<div class="fm"><span>关键字</span><i>请输入</i></div>'}</div><div class="btns">${btns}<div class="bt pri">搜索</div><div class="bt gray">重置</div></div></div>
<div class="card" style="flex:1"><h3>${esc(f.title)}　<span style="font-size:12px;color:#8b99ad;font-weight:400">共 ${(f.rows||[]).length} 条演示数据</span></h3>${table(cols,rows)}<div class="pager">共 ${rows.length} 条 <b>‹</b><b class="a">1</b><b>2</b><b>›</b></div>${f.extra?`<div class="note">${esc(f.extra)}</div>`:''}<div class="rule"><div class="b"><h5>本页功能要点</h5><ul>${(f.points||[]).map(p=>`<li>${esc(p)}</li>`).join('')}</ul></div><div class="b"><h5>关联能力与口径</h5><ul><li>页面类型：PC 管理后台（RuoYi-Vue3 + Element Plus）</li><li>接口分组：/api/pc/**　权限：按钮级 v-hasPermi</li><li>章节：${esc(f.chapter)}　源文件见下方路径</li></ul></div></div></div><div class="src">页面源文件：${esc(f.src||'')}</div></div></div>`}
function block(b){const [t,a,c]=b;
 switch(t){case 'hero':return `<div class="mhero"><div class="a">${esc(a)}</div><div class="b">${esc(c)}</div></div>`;
 case 'title':return `<div class="mtitle">${esc(a)}<span>${esc(c)}</span></div>`;
 case 'search':return `<div class="mfield"><i style="width:auto">🔍</i><span style="width:auto;flex:1">${esc(a)}</span></div>`;
 case 'field':return `<div class="mfield"><span>${esc(a)}</span><i>${esc(c)}</i></div>`;
 case 'btn':return `<div class="mbtn ${/返回|切换|调起|检索|刷新/.test(a)?'ghost':''}">${esc(a)}</div>`;
 case 'note':return `<div class="mnote">${esc(a)}　${esc(c)}</div>`;
 case 'card':return `<div class="mbox"><div class="mrow"><span class="k">${esc(a)}</span><span class="v">${esc(c)}</span></div></div>`;
 case 'order':case 'row':return `<div class="mbox"><div class="mrow"><span class="k">${esc(a)}</span><span class="v">${esc(c)}</span></div></div>`;
 case 'kv':return `<div class="mstats"><div>${esc(a)}</div><div>${esc(c)}</div></div>`;
 case 'stats':return `<div class="mstats"><div>${esc(a)}<b>${/欠|应收|已收/.test(a)?'¥'+esc(c.split('¥').pop()||c):''}</b></div><div style="text-align:right">${esc(c)}</div></div>`;
 case 'group':return `<div class="mgroup"><div class="h">${esc(a)}</div><div class="b">${esc(c)}</div></div>`;
 case 'sum':return `<div class="mbar"><span>${esc(a)}</span><b>${esc(c)}</b></div>`;
 case 'bar':return `<div class="mbar"><span>${esc(a)}</span><b style="color:#1668dc;font-size:13px">${esc(c)}</b></div>`;
 case 'rows':return `<div class="mgroup"><div class="h">${esc(a)}</div><div class="b">${esc(c)}</div></div>`;
 default:return `<div class="mbox">${esc(a)} ${esc(c)}</div>`}}
function mini(f){const tabs=['下单','订单','对账','我的'];let tb=`<div class="tabbar">`+tabs.map(t=>`<div class="${t===f.tab?'on':''}">${t}</div>`).join('')+`</div>`;
return `<div class="main"><div class="miniwrap"><div class="phone"><div class="status"><span>9:41</span><span>●●●　▰</span></div><div class="nav">${esc(f.nav)}</div><div class="screen">${(f.blocks||[]).map(block).join('')}<div style="margin-top:auto"><div class="mnote">uni-app · Vue3 / Vite　|　${esc(f.tab||'客户/员工通道')}</div></div></div>${tb}</div>
<div class="sideinfo"><div class="lead">uni-app 小程序 · ${esc(f.chapter)}</div><h2>${esc(f.title)}</h2>
<div class="pcard"><h4>本页功能要点</h4><ul>${(f.points||[]).map(p=>`<li>${esc(p)}</li>`).join('')}</ul></div>
<div class="fpath">页面源文件：${esc(f.src||'')}</div></div></div></div>`}
function section(f){return `<div class="main"><div class="full"><div class="secnum">${esc(f.num)}</div><div class="ftitle">${esc(f.title)}</div><div class="flead">${esc(f.narration)}</div><div class="fpages">${(f.pages||[]).map(p=>`<span>${esc(p)}</span>`).join('')}</div><div class="fpoints">${(f.points||[]).map(p=>`<div><i>◆</i>${esc(p)}</div>`).join('')}</div></div></div>`}
function cover(f){return `<div class="main"><div class="center"><div class="k">PRODUCT DEMO · 全功能演示</div><h1>${esc(f.title)}</h1><div class="s">${esc(f.subtitle)}</div><div class="line"></div><div class="d">${esc(f.narration)}</div><div class="stats">${(f.stats||[]).map(([k,v])=>`<div><b>${esc(v)}</b><span>${esc(k)}</span></div>`).join('')}</div></div></div>`}
function summary(f){return `<div class="main"><div class="sum"><div class="h">${esc(f.title)}</div><div class="lead">${esc(f.chapter)}</div><div class="cards">${(f.cards||[]).map(([h,items])=>`<div class="c"><h4>${esc(h)}</h4><ul>${items.map(x=>`<li>${esc(x)}</li>`).join('')}</ul><div class="foot">${esc(f.chapter)} · 已实现</div></div>`).join('')}</div></div></div>`}
function render(i){const f=DATA[i];let body='';
 if(f.kind==='pc')body=pc(f);else if(f.kind==='mini')body=mini(f);else if(f.kind==='section')body=section(f);
 else if(f.kind==='summary')body=summary(f);else if(f.kind==='end')body=cover(f);else body=cover(f);
 document.getElementById('stage').innerHTML=`<div class="app">${topbar(f,i)}${body}${subbar(f,i)}</div>`}
const q=new URLSearchParams(location.search);let i=parseInt(q.get('i')||'0',10);if(isNaN(i)||i<0||i>=N)i=0;render(i);
if(q.get('play')==='1'){setInterval(()=>{i=(i+1)%N;render(i)},7000)}
document.addEventListener('keydown',e=>{if(e.key==='ArrowRight'||e.key===' '){i=Math.min(N-1,i+1);render(i)}if(e.key==='ArrowLeft'){i=Math.max(0,i-1);render(i)}});
</script></body></html>'''

HTML = HTML.replace("__DATA__", DATA).replace("__MENU__", json.dumps(MENU, ensure_ascii=False))
out_dir = "/Users/liqiankun/WorkBuddy/2026-12-27-02-26-40/shengxian/docs/demo"
os.makedirs(out_dir, exist_ok=True)
open(out_dir + "/产品功能演示.html", "w", encoding="utf-8").write(HTML)
open("/tmp/demo_frames/slide.html", "w", encoding="utf-8").write(HTML)

# 讲解词稿
lines = ["# 食材配送进销存系统 · 产品功能演示讲解词", "",
         "> 本稿与 `产品功能演示.mp4` 逐帧对应，共 %d 帧；画面按真实菜单与页面顺序编排。" % len(F), "",
         "| 帧 | 章节 | 画面 | 讲解词 |", "| --- | --- | --- | --- |"]
for i, f in enumerate(F, 1):
    lines.append("| %02d | %s | %s | %s |" % (i, f["chapter"], f["title"], f["narration"].replace("|", "/")))
lines += ["", "## 逐帧功能要点", ""]
for i, f in enumerate(F, 1):
    lines.append("**%02d · %s**（%s，源文件 `%s`）" % (i, f["title"], f["chapter"], f.get("src", "—")))
    lines.append("")
    for p in f.get("points", []):
        lines.append("- " + p)
    lines.append("")
open("/Users/liqiankun/WorkBuddy/2026-12-27-02-26-40/shengxian/docs/demo/产品功能演示讲解词.md", "w", encoding="utf-8").write("\n".join(lines))
print("HTML bytes", len(HTML), "frames", len(F))
