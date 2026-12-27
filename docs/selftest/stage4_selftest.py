# -*- coding: utf-8 -*-
"""阶段 4「库存与扫码盘点」自检：F-15~F-18 / D-02 / 冻结 / 幂等"""
import json, time, urllib.request, urllib.error, urllib.parse, subprocess, sys
BASE="http://localhost:8080"; PASS=[]; FAIL=[]
def call(m,p,b=None,t=None,token=None):
    if token: t=token
    h={"Content-Type":"application/json"}
    if t: h["Authorization"]=t
    d=json.dumps(b,ensure_ascii=False).encode() if b is not None else None
    try:
        with urllib.request.urlopen(urllib.request.Request(BASE+p,data=d,headers=h,method=m),timeout=20) as r: st,raw=r.status,r.read().decode()
    except urllib.error.HTTPError as e: st,raw=e.code,e.read().decode()
    except Exception as e: return 0,{"raw":str(e)}
    try: j=json.loads(raw)
    except Exception: j={"raw":raw}
    return st,j
def check(n,c,d=""):
    if c: PASS.append(n); print("PASS:",n,d)
    else: FAIL.append(n+" "+d); print("FAIL:",n,d)
def sql(q): return subprocess.run(["mysql","-u","root","-p123456","-D","ruoyi_fresh","-N","-B","-e",q],capture_output=True,text=True).stdout.strip()
def val(q): return sql(q) or None
def rn(p): return f"ST4-{p}-{time.time_ns()}"
def ok(st,j): return st==200 and j.get("code")==200

for _ in range(60):
    if call("GET","/api/pc/biz/health")[0]==200: break
    time.sleep(1)
else: print("后端未就绪"); sys.exit(1)
sql("UPDATE sys_config SET config_value='false' WHERE config_key='sys.account.captchaEnabled';")
subprocess.run(["redis-cli","DEL","sys_config:sys.account.captchaEnabled"],capture_output=True); time.sleep(0.3)
st,lg=call("POST","/login",{"username":"admin","password":"admin123","code":"","uuid":""}); TOKEN=lg.get("token")
check("管理员登录",bool(TOKEN))
try:
    # 准备
    for t,f,n in [("biz_product","name","阶段4自检萝卜"),("biz_supplier","name","阶段4自检供应商"),("biz_customer","name","阶段4自检客户")]: sql(f"DELETE FROM {t} WHERE {f}='{n}';")
    sql("DELETE FROM biz_price_plan WHERE name='阶段4默认报价';")
    call("POST","/api/pc/supplier",{"name":"阶段4自检供应商"},TOKEN)
    call("POST","/api/pc/product",{"name":"阶段4自检萝卜","category":"蔬菜","baseUnit":"斤","auxUnit":"袋","convertRate":5,"barcode":"ST4BARCODE","pinyinCode":"st4lb","minStock":5,"status":"0"},TOKEN)
    call("POST","/api/pc/customer",{"name":"阶段4自检客户","level":"A","status":"0"},TOKEN)
    SUP=val("SELECT id FROM biz_supplier WHERE name='阶段4自检供应商';")
    PROD=val("SELECT id FROM biz_product WHERE name='阶段4自检萝卜';")
    call("POST","/api/pc/pricePlan",{"name":"阶段4默认报价","targetType":"DEFAULT","targetId":"0","effectiveTime":"2020-01-01 00:00:00","status":"0","items":[{"productId":int(PROD),"salePrice":2.00}]},TOKEN)
    # 采购入库 100 斤
    st,r=call("POST","/api/pc/purchase",{"requestNo":rn("PO"),"supplierId":int(SUP),"items":[{"productId":int(PROD),"unit":"袋","convertRate":5,"orderQty":20,"purchasePrice":10}]},TOKEN)
    PO=val("SELECT id FROM biz_purchase_order ORDER BY id DESC LIMIT 1;")
    PI=val(f"SELECT id FROM biz_purchase_item WHERE purchase_id={PO};")
    st,r=call("POST","/api/pc/arrival",{"requestNo":rn("AR"),"purchaseItemId":int(PI),"areaId":1,"arrivalQty":100,"lossQty":0,"rejectQty":0,"qualityResult":"QUALIFIED"},TOKEN)
    check("准备-入库100斤(单位成本2.0000)",ok(st,r),str(r)[:160])
    check("准备-库存100.000",val(f"SELECT qty FROM biz_inventory WHERE product_id={PROD} AND area_id=1;")=="100.000")

    # ---------- F-15 实时库存与可用/在途 ----------
    st,r=call("GET","/api/pc/inventory?productId="+str(PROD),token=TOKEN)
    row=(r.get("rows") or [{}])[0]
    check("F-15 实时库存 qty/lock/available",ok(st,r) and float(row.get("qty") or 0)==100.0 and float(row.get("lockQty") or 0)==0.0 and float(row.get("availableQty") or 0)==100.0,str(row)[:220])
    check("F-15 在途量可计算",row.get("transitQty") is not None,str(row.get("transitQty")))
    check("F-15 库存预警阈值带出",float(row.get("minStock") or 0)==5.0,str(row.get("minStock")))
    st,r=call("GET","/api/pc/inventory/flow",token=TOKEN)
    check("F-15 库存流水可追溯",ok(st,r) and len(r.get("rows") or [])==1,str(r)[:160])

    # ---------- F-16 报损与调拨 ----------
    st,r=call("POST","/api/pc/stockLoss",{"requestNo":rn("LOSS"),"productId":int(PROD),"areaId":1,"lossQty":10,"lossReason":"腐烂","lossStage":"STOCK_LOSS"},TOKEN)
    check("F-16 报损10斤成功",ok(st,r),str(r)[:160])
    check("F-16 报损后库存90",val(f"SELECT qty FROM biz_inventory WHERE product_id={PROD} AND area_id=1;")=="90.000")
    check("F-16 生成LOSS流水",val("SELECT COUNT(*) FROM biz_inventory_flow WHERE biz_type='LOSS' AND change_qty=-10.000;")=="1")
    st,r=call("POST","/api/pc/stockLoss",{"requestNo":rn("LOSSBAD"),"productId":int(PROD),"areaId":1,"lossQty":999,"lossReason":"超量"},TOKEN)
    check("F-16 报损超可用量被拒 B2001",not ok(st,r) and r.get("code")==2001,str(r)[:160])
    st,r=call("POST","/api/pc/transfer",{"requestNo":rn("TR"),"productId":int(PROD),"fromAreaId":1,"toAreaId":2,"qty":20},TOKEN)
    check("F-16 调拨20斤 1->2",ok(st,r),str(r)[:160])
    check("F-16 调出区70 / 调入区20",val(f"SELECT GROUP_CONCAT(CONCAT(area_id,':',qty) ORDER BY area_id) FROM biz_inventory WHERE product_id={PROD};")=="1:70.000,2:20.000")
    check("F-16 双流水 TRANSFER_OUT/IN",val("SELECT COUNT(*) FROM biz_inventory_flow WHERE biz_type IN ('TRANSFER_OUT','TRANSFER_IN');")=="2")
    st,r=call("POST","/api/pc/transfer",{"requestNo":rn("TRBAD"),"productId":int(PROD),"fromAreaId":1,"toAreaId":1,"qty":1},TOKEN)
    check("F-16 同库区调拨被拒",not ok(st,r),str(r)[:160])
    check("D-02 恒等式(报损+调拨后)",val(f"SELECT COUNT(*) FROM biz_inventory i LEFT JOIN (SELECT product_id,area_id,SUM(change_qty) s FROM biz_inventory_flow GROUP BY product_id,area_id) f ON f.product_id=i.product_id AND f.area_id=i.area_id WHERE i.del_flag='0' AND i.qty<>COALESCE(f.s,0);")=="0")

    # ---------- F-17 盘点与冻结 ----------
    st,r=call("POST","/api/pc/stockCheck",{"requestNo":rn("CK"),"areaIds":[1],"remark":"自检盘点"},TOKEN)
    check("F-17 创建盘点任务",ok(st,r),str(r)[:160])
    CK=val("SELECT id FROM biz_stock_check ORDER BY id DESC LIMIT 1;")
    check("F-17 库区冻结 Y",val("SELECT frozen FROM biz_warehouse_area WHERE id=1;")=="Y")
    check("F-17 账面快照 book_qty=70",val(f"SELECT book_qty FROM biz_stock_check_item WHERE check_id={CK};")=="70.000")
    st,r=call("POST","/api/pc/stockLoss",{"requestNo":rn("FROZEN"),"productId":int(PROD),"areaId":1,"lossQty":1,"lossReason":"冻结期报损"},TOKEN)
    check("F-17 冻结期库存变动被拒 B2003",not ok(st,r) and r.get("code")==2003,str(r)[:160])
    st,r=call("POST","/api/pc/stockCheck",{"requestNo":rn("CKDUP"),"areaIds":[1]},TOKEN)
    check("F-17 冻结期重复创建盘点被拒",not ok(st,r) and r.get("code")==2003,str(r)[:160])
    st,r=call("GET","/api/mini/staff/check/product?keyword=ST4BARCODE",token=TOKEN)
    check("F-17 条码精确检索",ok(st,r) and len(r.get("data") or [])==1,str(r)[:160])
    st,r=call("GET","/api/mini/staff/check/product?keyword=st4",token=TOKEN)
    check("F-17 拼音码模糊检索",ok(st,r) and len(r.get("data") or [])>=1,str(r)[:160])
    st,r=call("GET",f"/api/mini/staff/check/{CK}/items",token=TOKEN)
    check("F-17 待盘明细含账面数",ok(st,r) and float((r.get("data") or [{}])[0].get("bookQty") or 0)==70.0,str(r)[:160])

    # ---------- F-18 扫码累加与弱网幂等 ----------
    RQ=rn("SCAN")
    st,r=call("POST","/api/mini/staff/check/submit",{"requestNo":RQ,"checkId":int(CK),
        "items":[{"productId":int(PROD),"areaId":1,"qty":30},{"productId":int(PROD),"areaId":1,"qty":35}]},TOKEN)
    check("F-18 多次扫码累加实盘数65",ok(st,r) and val(f"SELECT actual_qty FROM biz_stock_check_item WHERE check_id={CK};")=="65.000",str(r)[:160])
    st,r=call("POST","/api/mini/staff/check/submit",{"requestNo":RQ,"checkId":int(CK),
        "items":[{"productId":int(PROD),"areaId":1,"qty":30}]},TOKEN)
    check("F-18 同requestNo重复提交被拦(弱网不丢单/不重复)",not ok(st,r),str(r)[:160])
    check("F-18 实盘数未被重复累加",val(f"SELECT actual_qty FROM biz_stock_check_item WHERE check_id={CK};")=="65.000")

    st,r=call("POST",f"/api/pc/stockCheck/{CK}/submit",{"requestNo":rn("CKSUB")},TOKEN)
    check("F-17 提交盘点生成盈亏",ok(st,r),str(r)[:160])
    check("F-17 盘亏5斤(70->65)",val(f"SELECT loss_qty FROM biz_stock_check_item WHERE check_id={CK};")=="5.000")
    check("F-17 库存调整为65",val(f"SELECT qty FROM biz_inventory WHERE product_id={PROD} AND area_id=1;")=="65.000")
    check("F-17 盘点状态DONE且解冻",val(f"SELECT CONCAT(status,'|',(SELECT frozen FROM biz_warehouse_area WHERE id=1)) FROM biz_stock_check WHERE id={CK};")=="DONE|N")
    check("F-17 盘亏写CHECK_LOSS流水",val("SELECT COUNT(*) FROM biz_inventory_flow WHERE biz_type='CHECK_LOSS' AND change_qty=-5.000;")=="1")
    st,r=call("POST",f"/api/pc/stockCheck/{CK}/recheck",{"requestNo":rn("RE")},TOKEN)
    CK2=val("SELECT id FROM biz_stock_check ORDER BY id DESC LIMIT 1;")
    check("F-17 复盘另建单且原单不变",ok(st,r) and CK2!=CK and val(f"SELECT CONCAT(is_recheck,'|',parent_check_id) FROM biz_stock_check WHERE id={CK2};")==f"Y|{CK}",str(r)[:160])
    check("F-17 复盘单状态CHECKING",val(f"SELECT status FROM biz_stock_check WHERE id={CK2};")=="CHECKING")
    st,r=call("POST",f"/api/pc/stockCheck/{CK2}/cancel",{"requestNo":rn("CC")},TOKEN)
    check("F-17 取消盘点并解冻",ok(st,r) and val("SELECT frozen FROM biz_warehouse_area WHERE id=1;")=="N",str(r)[:160])
    check("D-02 恒等式(全链路)",val("SELECT COUNT(*) FROM biz_inventory i LEFT JOIN (SELECT product_id,area_id,SUM(change_qty) s FROM biz_inventory_flow GROUP BY product_id,area_id) f ON f.product_id=i.product_id AND f.area_id=i.area_id WHERE i.del_flag='0' AND i.qty<>COALESCE(f.s,0);")=="0")
    check("D-02 流水逐笔可累加",val(f"SELECT SUM(change_qty) FROM biz_inventory_flow WHERE product_id={PROD};")=="85.000")
finally:
    sql("UPDATE sys_config SET config_value='true' WHERE config_key='sys.account.captchaEnabled';")
    subprocess.run(["redis-cli","DEL","sys_config:sys.account.captchaEnabled"],capture_output=True)
    sql("UPDATE biz_warehouse_area SET frozen='N';")
    for t in ["biz_stock_check_item","biz_stock_check","biz_stock_loss","biz_transfer","biz_arrival_record","biz_stock_in_item","biz_stock_in","biz_purchase_item","biz_purchase_order","biz_inventory_flow","biz_inventory","biz_idempotent","biz_operation_log","biz_sales_item","biz_sales_order"]:
        sql(f"DELETE FROM {t};")
    sql("DELETE FROM biz_price_item WHERE plan_id IN (SELECT id FROM biz_price_plan WHERE name='阶段4默认报价');")
    sql("DELETE FROM biz_price_plan WHERE name='阶段4默认报价';")
    for t,f,n in [("biz_product","name","阶段4自检萝卜"),("biz_supplier","name","阶段4自检供应商"),("biz_customer","name","阶段4自检客户")]:
        sql(f"DELETE FROM {t} WHERE {f}='{n}';")
    print("\n=== 阶段4 自检汇总 ==="); print("PASS:",len(PASS),"FAIL:",len(FAIL))
    for f in FAIL: print(" - FAIL:",f)
sys.exit(1 if FAIL else 0)
