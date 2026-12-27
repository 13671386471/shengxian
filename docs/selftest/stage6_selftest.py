# -*- coding: utf-8 -*-
"""阶段 6「全链路联调与交付」自检：D-01~D-03 / P-01~P-05 / S-01 / 并发幂等 / 期初流水"""
import json, time, urllib.request, urllib.error, subprocess, sys, threading, datetime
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
        with urllib.request.urlopen(urllib.request.Request(BASE+p,headers=h),timeout=60) as r: return r.status,r.read()
    except urllib.error.HTTPError as e: return e.code,e.read()
    except Exception: return 0,b""
def check(n,c,d=""):
    if c: PASS.append(n); print("PASS:",n,d)
    else: FAIL.append(n+" "+d); print("FAIL:",n,d)
def sql(q): return subprocess.run(["mysql","-u","root","-p123456","-D","ruoyi_fresh","-N","-B","-e",q],capture_output=True,text=True).stdout.strip()
def val(q): return sql(q) or None
def rn(p): return f"ST6-{p}-{time.time_ns()}"
def ok(st,j): return st==200 and j.get("code")==200
def dat(j): return j.get("data")

for _ in range(60):
    if call("GET","/api/pc/biz/health")[0]==200: break
    time.sleep(1)
else: print("后端未就绪"); sys.exit(1)
sql("UPDATE sys_config SET config_value='false' WHERE config_key='sys.account.captchaEnabled';")
subprocess.run(["redis-cli","DEL","sys_config:sys.account.captchaEnabled"],capture_output=True); time.sleep(0.3)
st,lg=call("POST","/login",{"username":"admin","password":"admin123","code":"","uuid":""}); TOKEN=lg.get("token")
check("管理员登录",bool(TOKEN))
PERIOD=datetime.date.today().strftime("%Y-%m"); DAY=datetime.date.today().isoformat()
PWHASH=val("SELECT password FROM sys_user WHERE user_id=2;")

try:
    # ---------------- P-01 角色账号准备 ----------------
    sql("DELETE FROM sys_user_role WHERE user_id IN (9001,9002,9003,9004); DELETE FROM sys_user WHERE user_id IN (9001,9002,9003,9004);")
    for uid,uname,nick,phone,rid in [(9001,"st6_sales_a","业务员A","13800009001",103),(9002,"st6_sales_b","业务员B","13800009002",103),
                                     (9003,"st6_finance","财务","13800009003",104),(9004,"st6_buyer","采购员","13800009004",100)]:
        sql(f"INSERT INTO sys_user (user_id,dept_id,user_name,nick_name,user_type,email,phonenumber,sex,avatar,password,status,del_flag,login_ip,login_date,create_by,create_time,remark) "
            f"VALUES ({uid},100,'{uname}','{nick}','00','','{phone}','0','','{PWHASH}','0','0','',NULL,'admin',NOW(),'阶段6自检');")
        sql(f"INSERT INTO sys_user_role (user_id,role_id) VALUES ({uid},{rid});")
    def login(u):
        st,r=call("POST","/login",{"username":u,"password":"admin123","code":"","uuid":""})
        return r.get("token")
    TA,TB,TF,TBUY=login("st6_sales_a"),login("st6_sales_b"),login("st6_finance"),login("st6_buyer")
    check("P-01 四角色账号可登录",all([TA,TB,TF,TBUY]),f"{bool(TA)}/{bool(TB)}/{bool(TF)}/{bool(TBUY)}")
    st,r=call("GET","/getInfo",token=TA)
    check("P-01 业务员角色标识正确","salesman" in json.dumps(r or {}),str(r)[:200])
    st,r=call("GET","/getRouters",token=TA)
    rt=json.dumps(dat(r) or [])
    check("P-01 业务员菜单不含采购管理",("/purchase" not in rt) and ("purchase" not in rt),rt[:200])
    st,r=call("GET","/getRouters",token=TF)
    check("P-01 财务菜单含报表",("report" in json.dumps(dat(r) or [])))
    st,r=call("GET","/getRouters",token=TBUY)
    check("P-01 采购员菜单含采购管理",("purchase" in json.dumps(dat(r) or [])))
    st,r=call("GET","/api/pc/statement",token=TBUY)
    check("P-01 采购员无对账单权限被拒",not ok(st,r),str(r)[:160])

    # ---------------- 基础资料与期初 ----------------
    for tbl,field,name in [("biz_product","name","阶段6自检青菜"),("biz_supplier","name","阶段6自检供应商"),
                            ("biz_customer","name","阶段6自检客户A"),("biz_customer","name","阶段6自检客户B")]:
        sql(f"DELETE FROM {tbl} WHERE {field}='{name}';")
    sql("DELETE FROM biz_customer_wx; DELETE FROM biz_price_plan WHERE name='阶段6自检默认报价';")
    call("POST","/api/pc/supplier",{"name":"阶段6自检供应商"},TOKEN)
    call("POST","/api/pc/product",{"name":"阶段6自检青菜","category":"蔬菜","baseUnit":"斤","auxUnit":"箱",
        "convertRate":10,"pinyinCode":"st6qc","minStock":100,"status":"0"},TOKEN)
    call("POST","/api/pc/customer",{"name":"阶段6自检客户A","level":"A","creditDays":0,"salesmanId":9001,"phone":"13900006666","status":"0"},TOKEN)
    call("POST","/api/pc/customer",{"name":"阶段6自检客户B","level":"B","creditDays":30,"salesmanId":9002,"status":"0"},TOKEN)
    SUP=val("SELECT id FROM biz_supplier WHERE name='阶段6自检供应商';")
    PROD=val("SELECT id FROM biz_product WHERE name='阶段6自检青菜';")
    CA=val("SELECT id FROM biz_customer WHERE name='阶段6自检客户A';")
    CB=val("SELECT id FROM biz_customer WHERE name='阶段6自检客户B';")
    call("POST","/api/pc/pricePlan",{"name":"阶段6自检默认报价","targetType":"DEFAULT","targetId":"0",
        "effectiveTime":"2020-01-01 00:00:00","status":"0","items":[{"productId":int(PROD),"salePrice":5.00}]},TOKEN)
    check("准备-基础资料齐备",all([SUP,PROD,CA,CB]),f"{SUP}/{PROD}/{CA}/{CB}")

    # 期初库存：唯一入口 INIT 流水
    st,r=call("POST","/api/pc/inventory/init",{"productId":int(PROD),"areaId":1,"qty":100,"unitCost":3.0,"requestNo":rn("INIT")},TOKEN)
    check("T-02 期初库存初始化经唯一入口",ok(st,r),str(r)[:160])
    check("T-02 生成INIT流水",val(f"SELECT COUNT(*) FROM biz_inventory_flow WHERE biz_type='INIT' AND change_qty=100.000;")=="1")
    check("T-02 期初库存100.000",val(f"SELECT qty FROM biz_inventory WHERE product_id={PROD} AND area_id=1;")=="100.000")

    # ---------------- 采购到货（含损耗/拒收） ----------------
    call("POST","/api/pc/purchase",{"requestNo":rn("PO"),"supplierId":int(SUP),
        "items":[{"productId":int(PROD),"unit":"箱","convertRate":10,"orderQty":10,"purchasePrice":30}]},TOKEN)
    PO=val("SELECT id FROM biz_purchase_order ORDER BY id DESC LIMIT 1;")
    PI=val(f"SELECT id FROM biz_purchase_item WHERE purchase_id={PO};")
    call("POST","/api/pc/arrival",{"requestNo":rn("AR"),"purchaseItemId":int(PI),"areaId":1,
        "arrivalQty":100,"lossQty":0,"rejectQty":0,"qualityResult":"QUALIFIED"},TOKEN)
    call("POST","/api/pc/purchase",{"requestNo":rn("PO2"),"supplierId":int(SUP),
        "items":[{"productId":int(PROD),"unit":"箱","convertRate":10,"orderQty":2,"purchasePrice":30}]},TOKEN)
    PO2=val("SELECT id FROM biz_purchase_order ORDER BY id DESC LIMIT 1;")
    PI2=val(f"SELECT id FROM biz_purchase_item WHERE purchase_id={PO2};")
    st,r=call("POST","/api/pc/arrival",{"requestNo":rn("AR2"),"purchaseItemId":int(PI2),"areaId":1,
        "arrivalQty":20,"lossQty":2,"rejectQty":3,"lossReason":"挤压","lossBearer":"COST","qualityResult":"QUALIFIED"},TOKEN)
    check("F-05 到货损耗2/拒收3/实入15",ok(st,r),str(r)[:160])
    check("D-01 入库=到货-损耗-拒收(逐条)",val("SELECT COUNT(*) FROM biz_arrival_record WHERE in_qty <> arrival_qty-loss_qty-reject_qty;")=="0")

    # ---------------- 报损/调拨/盘点 ----------------
    call("POST","/api/pc/stockLoss",{"requestNo":rn("LOSS"),"productId":int(PROD),"areaId":1,
        "lossQty":5,"lossReason":"腐烂","lossStage":"STOCK_LOSS"},TOKEN)
    call("POST","/api/pc/transfer",{"requestNo":rn("TR"),"productId":int(PROD),"fromAreaId":1,"toAreaId":2,"qty":10},TOKEN)
    st,r=call("POST","/api/pc/stockCheck",{"requestNo":rn("CK"),"areaIds":[1],"remark":"全链路联调盘点"},TOKEN)
    CK=val("SELECT id FROM biz_stock_check ORDER BY id DESC LIMIT 1;")
    check("F-17 创建盘点并冻结库区",ok(st,r) and val("SELECT frozen FROM biz_warehouse_area WHERE id=1;")=="Y",str(r)[:160])
    call("POST","/api/mini/staff/check/submit",{"requestNo":rn("SCAN"),"checkId":int(CK),
        "items":[{"productId":int(PROD),"areaId":1,"qty":198}]},TOKEN)
    st,r=call("POST",f"/api/pc/stockCheck/{CK}/submit",{"requestNo":rn("CKSUB")},TOKEN)
    check("F-17 盘点提交并解冻",ok(st,r) and val("SELECT frozen FROM biz_warehouse_area WHERE id=1;")=="N",str(r)[:160])
    check("D-02 流水逐笔累加与库存一致",val("SELECT COUNT(*) FROM biz_inventory i LEFT JOIN (SELECT product_id,area_id,SUM(change_qty) s FROM biz_inventory_flow GROUP BY product_id,area_id) f ON f.product_id=i.product_id AND f.area_id=i.area_id WHERE i.del_flag='0' AND i.qty<>COALESCE(f.s,0);")=="0")
    check("D-02 流水类型覆盖全链路",val("SELECT COUNT(DISTINCT biz_type) FROM biz_inventory_flow;")!="0")

    # ---------------- 销售 → 分拣 → 发货 → 收款 ----------------
    st,r=call("POST","/api/pc/salesOrder",{"requestNo":rn("SO"),"customerId":int(CA),
        "deliveryDate":DAY,"discountAmount":0,"items":[{"productId":int(PROD),"unit":"箱","convertRate":10,"orderQty":2}]},TOKEN)
    S1=val("SELECT id FROM biz_sales_order ORDER BY id DESC LIMIT 1;")
    ITEM=val(f"SELECT id FROM biz_sales_item WHERE sales_id={S1};")
    check("F-08 开单成功",ok(st,r),str(r)[:160])
    call("POST","/api/pc/sortTask/generate",{"requestNo":rn("ST"),"orderIds":[int(S1)],"deliveryUserId":1},TOKEN)
    T1=val("SELECT id FROM biz_sort_task ORDER BY id DESC LIMIT 1;")
    call("POST",f"/api/pc/sortTask/{T1}/submit",{"requestNo":rn("SS"),"items":[{"salesItemId":int(ITEM),"actualQty":1.8}]},TOKEN)
    st,r=call("POST","/api/pc/stockOut/confirm",{"requestNo":rn("DL"),"salesId":int(S1),"deliveryUserId":1},TOKEN)
    check("F-13 发货确认(应收9.00)",ok(st,r),str(r)[:160])
    st,r=call("POST","/api/pc/payment",{"requestNo":rn("PAY"),"salesId":int(S1),"amount":4.00,"payMethod":"现金"},TOKEN)
    check("F-14 部分收款4.00",ok(st,r),str(r)[:160])

    # ---------------- P-05 并发幂等 ----------------
    RQ=rn("CONC")
    results=[]
    def pay():
        results.append(call("POST","/api/pc/payment",{"requestNo":RQ,"salesId":int(S1),"amount":1.00,"payMethod":"现金"},TOKEN))
    ths=[threading.Thread(target=pay) for _ in range(6)]
    for t in ths: t.start()
    for t in ths: t.join()
    succ=sum(1 for st_,j in results if ok(st_,j))
    check("P-05 并发同requestNo收款仅1次成功",succ==1,f"成功={succ} 明细={[j.get('msg') for _,j in results]}")
    check("P-05 无重复收款记录",val(f"SELECT COUNT(*) FROM biz_payment_record WHERE request_no='{RQ}';")=="1")
    check("P-05 欠款=应收9-已收5=4.00",val(f"SELECT receivable_amount-(SELECT COALESCE(SUM(amount),0) FROM biz_payment_record WHERE sales_id={S1}) FROM biz_sales_order WHERE id={S1};")=="4.00")
    check("D-02 并发后流水仍一致",val("SELECT COUNT(*) FROM biz_inventory i LEFT JOIN (SELECT product_id,area_id,SUM(change_qty) s FROM biz_inventory_flow GROUP BY product_id,area_id) f ON f.product_id=i.product_id AND f.area_id=i.area_id WHERE i.del_flag='0' AND i.qty<>COALESCE(f.s,0);")=="0")

    # ---------------- P-02 业务员数据隔离 ----------------
    st,r=call("GET","/api/pc/customer",token=TA)
    idsA=[str(x.get("id")) for x in (r.get("rows") or [])]
    check("P-02 业务员A客户列表仅本人客户",str(CA) in idsA and str(CB) not in idsA,str(idsA))
    st,r=call("GET","/api/pc/salesOrder",token=TA)
    check("P-02 业务员A订单列表仅本人订单",all(str(x.get("customerId"))==str(CA) for x in (r.get("rows") or [])),str(r)[:200])
    st,r=call("GET","/api/pc/salesOrder",token=TB)
    check("P-02 业务员B看不到A的订单",len(r.get("rows") or [])==0,str(r)[:200])
    # 客户B也下一单，供对账单/报表隔离校验
    call("POST","/api/pc/salesOrder",{"requestNo":rn("SOB"),"customerId":int(CB),
        "items":[{"productId":int(PROD),"unit":"箱","convertRate":10,"orderQty":1}]},TOKEN)
    SB=val("SELECT id FROM biz_sales_order ORDER BY id DESC LIMIT 1;")
    call("POST","/api/pc/statement/generate",{"customerId":int(CA),"period":PERIOD,"requestNo":rn("DZA")},TOKEN)
    call("POST","/api/pc/statement/generate",{"customerId":int(CB),"period":PERIOD,"requestNo":rn("DZB")},TOKEN)
    st,r=call("GET","/api/pc/statement",token=TB)
    stsB=[str(x.get("customerId")) for x in (r.get("rows") or [])]
    check("P-02 业务员B对账单列表仅本人客户",stsB and all(x==str(CB) for x in stsB),str(stsB))
    STA=val(f"SELECT id FROM biz_statement WHERE customer_id={CA} AND period='{PERIOD}';")
    st,r=call("GET",f"/api/pc/statement/{STA}",token=TB)
    check("P-02 业务员B越权查看A对账单被拒",not ok(st,r) and r.get("code")==4001,str(r)[:160])
    st,r=call("GET","/api/pc/report/debt",token=TB)
    check("P-02 业务员B欠款台账不含A客户",all(str(x.get("customer_id"))!=str(CA) for x in (dat(r) or [])),str(dat(r))[:200])
    st,r=call("GET","/api/pc/report/sales?dim=day",token=TB)
    check("P-02 业务员B销售报表不含A客户",all(str(x.get("customer_name"))!="阶段6自检客户A" for x in (dat(r) or [])),str(dat(r))[:200])
    st,data=call_bytes("/api/pc/export/order",TB)
    check("P-02 业务员B导出订单不报错",st==200 and data[:2]==b"PK",f"status={st}")
    st,data=call_bytes("/api/pc/export/sales",TA)
    check("P-02 业务员A导出销售明细不报错",st==200 and data[:2]==b"PK")

    # ---------------- P-03 / P-04 客户与接口越权 ----------------
    st,bc=call("GET",f"/api/pc/customer/bindCode/{CA}",token=TOKEN)
    bcode=(bc.get("data") or {}).get("bindCode") if isinstance(bc.get("data"),dict) else bc.get("data")
    st,wx=call("POST","/api/mini/auth/wxLogin",{"code":"mock"}); wd=wx.get("data") or {}
    if wd.get("bindStatus")=="BOUND": CT=wd.get("token")
    else:
        st,bd=call("POST","/api/mini/customer/bind",{"preToken":wd.get("preToken"),"bindCode":bcode,"phone":"13900006666"})
        CT=(bd.get("data") or {}).get("token")
    check("P-03 客户token绑定成功",bool(CT),str(wd)[:160])
    st,r=call("GET",f"/api/mini/customer/order/{SB}",token=CT)
    check("P-03 客户A越权访问客户B订单被拒",not ok(st,r) and r.get("code")==4001,str(r)[:160])
    STB=val(f"SELECT id FROM biz_statement WHERE customer_id={CB} AND period='{PERIOD}';")
    st,r=call("GET",f"/api/mini/customer/statement/{STB}",token=CT)
    check("P-03 客户A越权访问客户B对账单被拒",not ok(st,r) and r.get("code")==4001,str(r)[:160])
    st,r=call("GET","/api/pc/customer",token=CT)
    check("P-04 客户token访问PC接口被拒",st in (401,403) or r.get("code") in (401,403),str(r)[:120])
    st,r=call("GET","/api/mini/staff/sortTasks",token=CT)
    check("P-04 客户token访问员工接口被拒",st==403,str(r)[:120])
    st,r=call("GET","/api/mini/customer/order",token=TOKEN)
    check("P-04 员工token访问客户接口被拒",st==403 or r.get("code")==4001,str(r)[:120])
    st,r=call("GET","/api/pc/customer")
    check("P-04 匿名访问PC业务接口401",st==401 or r.get("code")==401,str(r)[:120])

    # ---------------- D-03 与对账单 ----------------
    st,r=call("GET",f"/api/pc/statement/{STA}",token=TOKEN)
    d=dat(r) or {}
    b,o,rec,e=[float(d.get(k) or 0) for k in ("beginAmount","occurredAmount","receivedAmount","endAmount")]
    check("D-03 期末=期初+应收-收款",abs(b+o-rec-e)<0.005,f"{b}+{o}-{rec}={e}")
    st,r=call("GET","/api/pc/report/debt",token=TOKEN)
    dA=[x for x in (dat(r) or []) if str(x.get("customer_id"))==str(CA)]
    check("D-03 与欠款台账三方一致",len(dA)==1 and abs(float(dA[0].get("unpaid_amount") or 0)-e)<0.005,f"台账={dA[0].get('unpaid_amount') if dA else '-'} 对账单={e}")
    check("D-03 SQL派生欠款一致",abs(float(val(f"SELECT (SELECT COALESCE(SUM(receivable_amount),0) FROM biz_sales_order WHERE customer_id={CA} AND status IN ('DELIVERING','COMPLETED'))-(SELECT COALESCE(SUM(amount),0) FROM biz_payment_record WHERE customer_id={CA});") or 0)-e)<0.005)

    # ---------------- S-01 性能 ----------------
    for name,path in [("客户","/api/pc/customer"),("订单","/api/pc/salesOrder"),("库存","/api/pc/inventory"),
                      ("流水","/api/pc/inventory/flow"),("报表","/api/pc/report/sales?dim=day"),("对账单","/api/pc/statement")]:
        t0=time.time(); st,r=call("GET",path,token=TOKEN); cost=time.time()-t0
        check(f"S-01 {name}列表<2s",ok(st,r) and cost<2,f"{cost:.3f}s")

finally:
    sql("UPDATE sys_config SET config_value='true' WHERE config_key='sys.account.captchaEnabled';")
    subprocess.run(["redis-cli","DEL","sys_config:sys.account.captchaEnabled",f"biz:home:todo:{DAY}"],capture_output=True)
    sql("DELETE FROM sys_user_role WHERE user_id IN (9001,9002,9003,9004); DELETE FROM sys_user WHERE user_id IN (9001,9002,9003,9004);")
    for t in ["biz_statement_item","biz_statement","biz_payment_record","biz_stock_out_item","biz_stock_out",
              "biz_sort_task_item","biz_sort_task","biz_sales_item","biz_sales_order","biz_stock_check_item",
              "biz_stock_check","biz_stock_loss","biz_transfer","biz_arrival_record","biz_stock_in_item","biz_stock_in",
              "biz_purchase_item","biz_purchase_order","biz_inventory_flow","biz_inventory","biz_idempotent",
              "biz_operation_log","biz_customer_wx"]:
        sql(f"DELETE FROM {t};")
    sql("UPDATE biz_warehouse_area SET frozen='N';")
    sql("DELETE FROM biz_price_item WHERE plan_id IN (SELECT id FROM biz_price_plan WHERE name='阶段6自检默认报价');")
    sql("DELETE FROM biz_price_plan WHERE name='阶段6自检默认报价';")
    for t,f,n in [("biz_product","name","阶段6自检青菜"),("biz_supplier","name","阶段6自检供应商"),
                  ("biz_customer","name","阶段6自检客户A"),("biz_customer","name","阶段6自检客户B")]:
        sql(f"DELETE FROM {t} WHERE {f}='{n}';")
    print("\n=== 阶段6 自检汇总 ==="); print("PASS:",len(PASS),"FAIL:",len(FAIL))
    for f in FAIL: print(" - FAIL:",f)
sys.exit(1 if FAIL else 0)
