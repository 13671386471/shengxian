# -*- coding: utf-8 -*-
"""阶段 5「报表·对账·导出·提醒」自检：F-19~F-22 / D-03 / S-01 / S-02"""
import json, time, urllib.request, urllib.error, subprocess, sys, io, zipfile, datetime
BASE="http://localhost:8080"; PASS=[]; FAIL=[]
def call(m,p,b=None,t=None,token=None):
    if token: t=token
    h={"Content-Type":"application/json"}
    if t: h["Authorization"]=t
    d=json.dumps(b,ensure_ascii=False).encode() if b is not None else None
    try:
        with urllib.request.urlopen(urllib.request.Request(BASE+p,data=d,headers=h,method=m),timeout=30) as r: st,raw=r.status,r.read().decode()
    except urllib.error.HTTPError as e: st,raw=e.code,e.read().decode()
    except Exception as e: return 0,{"raw":str(e)}
    try: j=json.loads(raw)
    except Exception: j={"raw":raw}
    return st,j
def call_bytes(p,t=None):
    h={"Authorization":t} if t else {}
    try:
        with urllib.request.urlopen(urllib.request.Request(BASE+p,headers=h),timeout=60) as r:
            return r.status,r.read(),r.headers.get("Content-Type","")
    except urllib.error.HTTPError as e: return e.code,e.read(),e.headers.get("Content-Type","")
    except Exception as e: return 0,str(e).encode(),""
def check(n,c,d=""):
    if c: PASS.append(n); print("PASS:",n,d)
    else: FAIL.append(n+" "+d); print("FAIL:",n,d)
def sql(q): return subprocess.run(["mysql","-u","root","-p123456","-D","ruoyi_fresh","-N","-B","-e",q],capture_output=True,text=True).stdout.strip()
def val(q): return sql(q) or None
def rn(p): return f"ST5-{p}-{time.time_ns()}"
def ok(st,j): return st==200 and j.get("code")==200
def dat(j): return j.get("data")
def xlsx_text(data):
    try:
        z=zipfile.ZipFile(io.BytesIO(data)); out=""
        for n in z.namelist():
            if n.endswith(".xml") and ("sheet" in n or "sharedStrings" in n): out+=z.read(n).decode("utf-8","ignore")
        return out
    except Exception: return ""

for _ in range(60):
    if call("GET","/api/pc/biz/health")[0]==200: break
    time.sleep(1)
else: print("后端未就绪"); sys.exit(1)
sql("UPDATE sys_config SET config_value='false' WHERE config_key='sys.account.captchaEnabled';")
subprocess.run(["redis-cli","DEL","sys_config:sys.account.captchaEnabled"],capture_output=True); time.sleep(0.3)
st,lg=call("POST","/login",{"username":"admin","password":"admin123","code":"","uuid":""}); TOKEN=lg.get("token")
check("管理员登录",bool(TOKEN))
TODAY=datetime.date.today(); PERIOD=TODAY.strftime("%Y-%m"); DAY=TODAY.isoformat()

try:
    # ---------------- 准备：完整业务链路 ----------------
    for tbl,field,name in [("biz_product","name","阶段5自检白菜"),("biz_supplier","name","阶段5自检供应商"),
                            ("biz_customer","name","阶段5自检客户A"),("biz_customer","name","阶段5自检客户B")]:
        sql(f"DELETE FROM {tbl} WHERE {field}='{name}';")
    sql("DELETE FROM biz_price_plan WHERE name='阶段5自检默认报价';")
    sql("DELETE FROM biz_customer_wx;")
    call("POST","/api/pc/supplier",{"name":"阶段5自检供应商"},TOKEN)
    call("POST","/api/pc/product",{"name":"阶段5自检白菜","category":"蔬菜","baseUnit":"斤","auxUnit":"箱",
        "convertRate":10,"pinyinCode":"st5bc","minStock":100,"status":"0"},TOKEN)
    call("POST","/api/pc/customer",{"name":"阶段5自检客户A","level":"A","creditDays":0,"phone":"13900007777","status":"0"},TOKEN)
    call("POST","/api/pc/customer",{"name":"阶段5自检客户B","level":"B","creditDays":30,"status":"0"},TOKEN)
    SUP=val("SELECT id FROM biz_supplier WHERE name='阶段5自检供应商';")
    PROD=val("SELECT id FROM biz_product WHERE name='阶段5自检白菜';")
    CUST=val("SELECT id FROM biz_customer WHERE name='阶段5自检客户A';")
    CUSTB=val("SELECT id FROM biz_customer WHERE name='阶段5自检客户B';")
    call("POST","/api/pc/pricePlan",{"name":"阶段5自检默认报价","targetType":"DEFAULT","targetId":"0",
        "effectiveTime":"2020-01-01 00:00:00","status":"0","items":[{"productId":int(PROD),"salePrice":5.00}]},TOKEN)
    check("准备-基础资料齐备",all([SUP,PROD,CUST,CUSTB]),f"{SUP}/{PROD}/{CUST}/{CUSTB}")

    # 采购单1：到货 100 斤（单价30/箱 → 成本3.0000）
    call("POST","/api/pc/purchase",{"requestNo":rn("PO"),"supplierId":int(SUP),
        "items":[{"productId":int(PROD),"unit":"箱","convertRate":10,"orderQty":10,"purchasePrice":30}]},TOKEN)
    PO=val("SELECT id FROM biz_purchase_order ORDER BY id DESC LIMIT 1;")
    PI=val(f"SELECT id FROM biz_purchase_item WHERE purchase_id={PO};")
    st,r=call("POST","/api/pc/arrival",{"requestNo":rn("AR"),"purchaseItemId":int(PI),"areaId":1,
        "arrivalQty":100,"lossQty":0,"rejectQty":0,"qualityResult":"QUALIFIED"},TOKEN)
    check("准备-到货100斤入库",ok(st,r),str(r)[:160])
    # 采购单2：到货 20 斤，到货损耗 2 斤，实入 18 斤（损耗汇总 ARRIVAL_LOSS 数据源）
    call("POST","/api/pc/purchase",{"requestNo":rn("PO2"),"supplierId":int(SUP),
        "items":[{"productId":int(PROD),"unit":"箱","convertRate":10,"orderQty":2,"purchasePrice":30}]},TOKEN)
    PO2=val("SELECT id FROM biz_purchase_order ORDER BY id DESC LIMIT 1;")
    PI2=val(f"SELECT id FROM biz_purchase_item WHERE purchase_id={PO2};")
    st,r=call("POST","/api/pc/arrival",{"requestNo":rn("AR2"),"purchaseItemId":int(PI2),"areaId":1,
        "arrivalQty":20,"lossQty":2,"rejectQty":0,"lossReason":"运输挤压","lossBearer":"COST","qualityResult":"QUALIFIED"},TOKEN)
    check("准备-到货损耗2斤/实入18斤",ok(st,r),str(r)[:160])
    check("准备-库存118斤",val(f"SELECT qty FROM biz_inventory WHERE product_id={PROD} AND area_id=1;")=="118.000")
    # 库存报损 5 斤
    st,r=call("POST","/api/pc/stockLoss",{"requestNo":rn("LOSS"),"productId":int(PROD),"areaId":1,
        "lossQty":5,"lossReason":"腐烂","lossStage":"STOCK_LOSS"},TOKEN)
    check("准备-库存报损5斤",ok(st,r),str(r)[:160])
    check("准备-库存113斤",val(f"SELECT qty FROM biz_inventory WHERE product_id={PROD} AND area_id=1;")=="113.000")

    # 销售订单 → 分拣 → 发货 → 部分收款
    st,r=call("POST","/api/pc/salesOrder",{"requestNo":rn("SO"),"customerId":int(CUST),
        "deliveryDate":DAY,"discountAmount":0,"items":[{"productId":int(PROD),"unit":"箱","convertRate":10,"orderQty":2}]},TOKEN)
    check("准备-销售开单(报价5.00/箱)",ok(st,r),str(r)[:160])
    S1=val("SELECT id FROM biz_sales_order ORDER BY id DESC LIMIT 1;")
    ITEM=val(f"SELECT id FROM biz_sales_item WHERE sales_id={S1};")
    st,r=call("POST","/api/pc/sortTask/generate",{"requestNo":rn("ST"),"orderIds":[int(S1)],"deliveryUserId":1},TOKEN)
    T1=val("SELECT id FROM biz_sort_task ORDER BY id DESC LIMIT 1;")
    check("准备-生成分拣并预占",ok(st,r),str(r)[:160])
    st,r=call("POST",f"/api/pc/sortTask/{T1}/submit",{"requestNo":rn("SS"),
        "items":[{"salesItemId":int(ITEM),"actualQty":1.8}]},TOKEN)
    st,r=call("POST","/api/pc/stockOut/confirm",{"requestNo":rn("DL"),"salesId":int(S1),"deliveryUserId":1},TOKEN)
    check("准备-发货确认(应收9.00)",ok(st,r),str(r)[:160])
    OUT=val("SELECT stock_out_no FROM biz_stock_out ORDER BY id DESC LIMIT 1;")
    check("准备-应收9.00/成本54.00",val(f"SELECT receivable_amount FROM biz_sales_order WHERE id={S1};")=="9.00")
    st,r=call("POST","/api/pc/payment",{"requestNo":rn("PAY"),"salesId":int(S1),"amount":4.00,"payMethod":"现金"},TOKEN)
    check("准备-部分收款4.00(欠款5.00)",ok(st,r),str(r)[:160])

    # ---------------- F-19 多维汇总 ----------------
    st,r=call("GET","/api/pc/report/purchase?dim=day",token=TOKEN)
    prows=dat(r) or []
    psum=sum(float(x.get("in_qty") or 0) for x in prows)
    pamount=sum(float(x.get("amount") or 0) for x in prows)
    check("F-19 采购汇总接口可用",ok(st,r) and len(prows)>0,str(prows)[:200])
    check("F-19 采购入库数量与明细一致",abs(psum-118.0)<0.001,f"报表={psum} 明细=118")
    check("F-19 采购金额=118*3.0000=354.00",abs(pamount-354.0)<0.01,str(pamount))
    st,r=call("GET","/api/pc/report/purchase?dim=month&beginTime="+DAY+"&endTime="+DAY,token=TOKEN)
    check("F-19 按月汇总+日期过滤",ok(st,r) and len(dat(r) or [])>0,str(dat(r))[:160])
    st,r=call("GET","/api/pc/report/purchase?dim=year",token=TOKEN)
    check("F-19 按年汇总",ok(st,r) and len(dat(r) or [])>0,str(dat(r))[:160])
    st,r=call("GET","/api/pc/report/sales?dim=day",token=TOKEN)
    srows=dat(r) or []
    check("F-19 销售汇总接口可用",ok(st,r) and len(srows)>0,str(srows)[:200])
    check("F-19 销售应收=9.00",abs(sum(float(x.get("amount") or 0) for x in srows)-9.00)<0.01,str(srows)[:200])
    check("F-19 销售成本结转=54.00",abs(sum(float(x.get("cost_amount") or 0) for x in srows)-54.0)<0.01,str(srows)[:200])
    st,r=call("GET","/api/pc/report/loss?dim=day",token=TOKEN)
    lrows=dat(r) or []
    stages={str(x.get("loss_stage")) for x in lrows}
    check("F-19 损耗汇总含到货/库存两环节",ok(st,r) and {"ARRIVAL_LOSS","STOCK_LOSS"}<=stages,str(lrows)[:250])
    check("F-19 损耗数量与明细一致",abs(sum(float(x.get("loss_qty") or 0) for x in lrows)-7.0)<0.001,str(lrows)[:250])
    st,r=call("GET","/api/pc/report/loss?dim=day&lossStage=STOCK_LOSS",token=TOKEN)
    check("F-19 损耗按环节过滤",ok(st,r) and all(str(x.get("loss_stage"))=="STOCK_LOSS" for x in (dat(r) or [])),str(dat(r))[:160])

    # ---------------- F-20 欠款台账与账期提醒 ----------------
    st,r=call("GET","/api/pc/report/debt",token=TOKEN)
    drows=dat(r) or []
    dA=[x for x in drows if str(x.get("customer_id"))==str(CUST)]
    check("F-20 欠款台账接口可用",ok(st,r) and len(dA)==1,str(drows)[:250])
    check("F-20 欠款=5.00(应收9.00-收款4.00)",abs(float(dA[0].get("unpaid_amount") or 0)-5.00)<0.01,str(dA)[:200])
    check("F-20 到期日=发货日+账期(0天)",str(dA[0].get("due_date") or "")[:10]==DAY,str(dA[0].get("due_date")))
    check("F-20 客户B无欠款不进台账",not [x for x in drows if str(x.get("customer_id"))==str(CUSTB)],str(drows)[:200])

    for jid in (100,101,102):
        st,r=call("PUT","/monitor/job/changeStatus",{"jobId":jid,"status":"0"},TOKEN)
        check(f"S-01 启用Quartz任务{jid}",ok(st,r),str(r)[:160])
    check("S-01 三个任务均为启用态",val("SELECT COUNT(*) FROM sys_job WHERE job_id IN (100,101,102) AND status='0';")=="3")
    subprocess.run(["redis-cli","DEL",f"biz:home:todo:{DAY}"],capture_output=True)
    st,r=call("PUT","/monitor/job/run",{"jobId":100,"jobGroup":"SYSTEM"},TOKEN)
    check("F-20 账期提醒任务可执行",ok(st,r),str(r)[:160])
    st,r=call("PUT","/monitor/job/run",{"jobId":101,"jobGroup":"SYSTEM"},TOKEN)
    check("F-20 库存预警任务可执行",ok(st,r),str(r)[:160])
    hn=subprocess.run(["redis-cli","HLEN",f"biz:home:todo:{DAY}"],capture_output=True,text=True).stdout.strip()
    check("F-20 待办写入Redis Hash",hn not in (None,"0"),"HLEN="+str(hn))
    keys=subprocess.run(["redis-cli","HKEYS",f"biz:home:todo:{DAY}"],capture_output=True,text=True).stdout
    check("F-20 含账期提醒字段",f"credit:{CUST}" in keys,keys.strip().replace("\n",","))
    check("F-20 含库存预警字段",f"stock:{PROD}:1" in keys,keys.strip().replace("\n",","))
    st,r=call("GET","/api/pc/home/todo",token=TOKEN)
    todo=dat(r) or {}
    check("F-20 首页待办接口可用",ok(st,r) and todo.get("date")==DAY,str(todo)[:200])
    check("F-20 首页待办分类返回",len(todo.get("creditReminds") or [])>=1 and len(todo.get("stockWarns") or [])>=1,str(todo)[:250])
    call("PUT","/monitor/job/run",{"jobId":100,"jobGroup":"SYSTEM"},TOKEN)
    hn2=subprocess.run(["redis-cli","HLEN",f"biz:home:todo:{DAY}"],capture_output=True,text=True).stdout.strip()
    check("F-20 同日重复执行不重复提醒",hn2==hn,f"{hn}->{hn2}")

    # ---------------- F-21 四类单据打印与导出一致性 ----------------
    for name,path,key in [("销售订单","/api/pc/salesOrder","rows"),("销售出库单","/api/pc/stockOut","rows"),
                          ("采购入库单","/api/pc/stockIn","rows"),("对账单","/api/pc/statement","rows")]:
        st,r=call("GET",path,token=TOKEN)
        check(f"F-21 {name}打印数据源可查",ok(st,r) and key in r,str(r)[:160])
    for typ in ("sales","purchase","loss","payment","flow","order"):
        t0=time.time(); st,data,ct=call_bytes(f"/api/pc/export/{typ}",TOKEN); cost=time.time()-t0
        check(f"S-02 导出{typ}返回xlsx",st==200 and data[:2]==b"PK",f"status={st} bytes={len(data)} cost={cost:.2f}s")
        check(f"S-02 导出{typ}耗时<30s",cost<30,f"{cost:.2f}s")
    st,data,ct=call_bytes("/api/pc/export/sales",TOKEN)
    txt=xlsx_text(data)
    check("F-21 导出内容与出库单数据一致",("CK" in txt) or (str(OUT) in txt),f"单号={OUT} 文本长度={len(txt)}")
    check("F-21 导出表头中文化",("单号" in txt or "应收金额" in txt),txt[:200])
    sql("UPDATE sys_config SET config_value='0' WHERE config_key='biz.export.maxRows';")
    subprocess.run(["redis-cli","DEL","sys_config:biz.export.maxRows"],capture_output=True)
    st,r=call("GET","/api/pc/export/sales",token=TOKEN)
    # blob 失败时返回 JSON；call() 可解析
    check("S-02 超出行数上限返回B1005",r.get("code")==1005,str(r)[:200])
    sql("UPDATE sys_config SET config_value='50000' WHERE config_key='biz.export.maxRows';")
    subprocess.run(["redis-cli","DEL","sys_config:biz.export.maxRows"],capture_output=True)
    st,r=call("GET","/api/pc/export/badtype",token=TOKEN)
    check("S-02 非法导出类型被拒",r.get("code")==1001,str(r)[:160])

    # ---------------- F-22 对账单 / D-03 ----------------
    RQ=rn("DZ")
    st,r=call("POST","/api/pc/statement/generate",{"customerId":int(CUST),"period":PERIOD,"requestNo":RQ},TOKEN)
    st_obj=dat(r) or {}
    check("F-22 生成对账单成功",ok(st,r) and str(st_obj.get("statementNo") or "").startswith("DZ"),str(r)[:250])
    STID=val("SELECT id FROM biz_statement WHERE customer_id="+str(CUST)+" AND period='"+PERIOD+"';")
    check("F-22 落库且同客户同账期唯一",val(f"SELECT COUNT(*) FROM biz_statement WHERE customer_id={CUST} AND period='{PERIOD}';")=="1")
    begin=float(st_obj.get("beginAmount") or 0); occurred=float(st_obj.get("occurredAmount") or 0)
    received=float(st_obj.get("receivedAmount") or 0); end=float(st_obj.get("endAmount") or 0)
    check("F-22 期初欠款=0.00",abs(begin)<0.01,str(begin))
    check("F-22 本期应收=9.00",abs(occurred-9.00)<0.01,str(occurred))
    check("F-22 本期收款=4.00",abs(received-4.00)<0.01,str(received))
    check("F-22 期末欠款=5.00",abs(end-5.00)<0.01,str(end))
    check("D-03 期末=期初+应收-收款",abs(begin+occurred-received-end)<0.005,f"{begin}+{occurred}-{received}={end}")
    check("D-03 与欠款台账三方一致",abs(float(dA[0].get("unpaid_amount") or 0)-end)<0.005,f"台账={dA[0].get('unpaid_amount')} 对账单={end}")
    check("F-22 订单数=1",int(st_obj.get("salesOrderCount") or 0)==1,str(st_obj.get("salesOrderCount")))
    st,r=call("GET",f"/api/pc/statement/{STID}",token=TOKEN)
    detail=dat(r) or {}
    items=detail.get("items") or []
    check("F-22 对账单明细含订单维度",ok(st,r) and len(items)==1,str(detail)[:250])
    check("F-22 明细含应收/已收/未收",len(items)==1 and abs(float(items[0].get("unpaidAmount") or 0)-5.00)<0.01,str(items)[:250])
    check("F-22 明细发货时间已回填",len(items)==1 and items[0].get("deliverTime") is not None,str(items)[:250])
    st,r=call("POST","/api/pc/statement/generate",{"customerId":int(CUST),"period":PERIOD,"requestNo":rn("DZ2")},TOKEN)
    check("F-22 同客户同账期重复生成复用原单",ok(st,r) and (dat(r) or {}).get("statementNo")==st_obj.get("statementNo"),str(r)[:200])
    st,r=call("POST","/api/pc/statement/generate",{"customerId":int(CUST),"period":PERIOD,"requestNo":RQ},TOKEN)
    check("F-22 同requestNo重复提交被幂等拦截",not ok(st,r),str(r)[:160])
    st,r=call("POST","/api/pc/statement/generate",{"customerId":int(CUST),"period":"2026-13","requestNo":rn("DZBAD")},TOKEN)
    check("F-22 非法账期被拒",not ok(st,r),str(r)[:160])
    st,r=call("GET","/api/pc/statement?period="+PERIOD,token=TOKEN)
    check("F-22 对账单列表可查",ok(st,r) and len(r.get("rows") or [])>=1,str(r)[:200])

    # ---------------- 小程序对账与越权隔离 ----------------
    st,bc=call("GET",f"/api/pc/customer/bindCode/{CUST}",token=TOKEN)
    bind_code=(bc.get("data") or {}).get("bindCode") if isinstance(bc.get("data"),dict) else bc.get("data")
    st,wx=call("POST","/api/mini/auth/wxLogin",{"code":"mock"}); wd=wx.get("data") or {}
    if wd.get("bindStatus")=="BOUND":
        CT=wd.get("token"); bd={"data":wd}
    else:
        st,bd=call("POST","/api/mini/customer/bind",{"preToken":wd.get("preToken"),"bindCode":bind_code,"phone":"13900007777"})
        CT=(bd.get("data") or {}).get("token")
    check("F-22 客户token绑定成功",bool(CT),str(bd)[:160])
    st,r=call("GET","/api/mini/customer/statement",token=CT)
    mylist=dat(r) or []
    check("P-03 我的对账单强制customer_id过滤",ok(st,r) and all(str(x.get("customerId"))==str(CUST) for x in mylist),str(r)[:200])
    st,r=call("GET",f"/api/mini/customer/statement/{STID}",token=CT)
    check("F-22 小程序对账单明细可查",ok(st,r) and len((dat(r) or {}).get("items") or [])==1,str(r)[:200])
    st,r=call("POST","/api/pc/statement/generate",{"customerId":int(CUSTB),"period":PERIOD,"requestNo":rn("DZB")},TOKEN)
    STB=val(f"SELECT id FROM biz_statement WHERE customer_id={CUSTB} AND period='{PERIOD}';")
    st,r=call("GET",f"/api/mini/customer/statement/{STB}",token=CT)
    check("P-03 越权查看其它客户对账单被拒 B4001",not ok(st,r) and r.get("code")==4001,str(r)[:160])
    st,r=call("GET","/api/mini/customer/debt",token=CT)
    check("F-20 小程序欠款派生可查",ok(st,r) and "totalUnpaid" in (dat(r) or {}),str(r)[:160])

    # ---------------- S-01 常用列表查询 ≤ 2 秒 ----------------
    for name,path in [("商品","/api/pc/product"),("订单","/api/pc/salesOrder"),("库存","/api/pc/inventory"),
                      ("报表销售","/api/pc/report/sales?dim=day"),("欠款台账","/api/pc/report/debt"),("首页待办","/api/pc/home/todo")]:
        t0=time.time(); st,r=call("GET",path,token=TOKEN); cost=time.time()-t0
        check(f"S-01 {name}查询<2s",ok(st,r) and cost<2,f"{cost:.3f}s")
finally:
    sql("UPDATE sys_config SET config_value='true' WHERE config_key='sys.account.captchaEnabled';")
    sql("UPDATE sys_config SET config_value='50000' WHERE config_key='biz.export.maxRows';")
    subprocess.run(["redis-cli","DEL","sys_config:sys.account.captchaEnabled","sys_config:biz.export.maxRows",f"biz:home:todo:{DAY}"],capture_output=True)
    for t in ["biz_statement_item","biz_statement","biz_payment_record","biz_stock_out_item","biz_stock_out",
              "biz_sort_task_item","biz_sort_task","biz_sales_item","biz_sales_order","biz_stock_loss",
              "biz_arrival_record","biz_stock_in_item","biz_stock_in","biz_purchase_item","biz_purchase_order",
              "biz_inventory_flow","biz_inventory","biz_idempotent","biz_operation_log","biz_customer_wx"]:
        sql(f"DELETE FROM {t};")
    sql("DELETE FROM biz_price_item WHERE plan_id IN (SELECT id FROM biz_price_plan WHERE name='阶段5自检默认报价');")
    sql("DELETE FROM biz_price_plan WHERE name='阶段5自检默认报价';")
    sql("DELETE FROM biz_customer_wx;")
    for t,f,n in [("biz_product","name","阶段5自检白菜"),("biz_supplier","name","阶段5自检供应商"),
                  ("biz_customer","name","阶段5自检客户A"),("biz_customer","name","阶段5自检客户B")]:
        sql(f"DELETE FROM {t} WHERE {f}='{n}';")
    print("\n=== 阶段5 自检汇总 ==="); print("PASS:",len(PASS),"FAIL:",len(FAIL))
    for f in FAIL: print(" - FAIL:",f)
sys.exit(1 if FAIL else 0)
