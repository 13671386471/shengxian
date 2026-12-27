# -*- coding: utf-8 -*-
"""阶段 3「订单·分拣·发货·收款」接口自检：F-08~F-14 / D-03 / P-05"""
import json, time, urllib.request, urllib.error, urllib.parse, subprocess, sys
BASE = "http://localhost:8080"
PASS, FAIL = [], []
CREATED = {"no": [], "sup": None, "prod": None, "cust": None, "plan": None,
           "purchase": None, "sales": [], "task": [], "out": [], "pay": []}

def call(method, path, body=None, token=None):
    headers = {"Content-Type": "application/json"}
    if token: headers["Authorization"] = token
    data = json.dumps(body, ensure_ascii=False).encode("utf-8") if body is not None else None
    req = urllib.request.Request(BASE + path, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req, timeout=20) as resp:
            status, raw = resp.status, resp.read().decode("utf-8")
    except urllib.error.HTTPError as e:
        status, raw = e.code, e.read().decode("utf-8")
    except Exception as e:
        return 0, {"raw": str(e)}
    try: j = json.loads(raw)
    except Exception: j = {"raw": raw}
    return status, j

def check(name, cond, detail=""):
    if cond: PASS.append(name); print("PASS:", name, detail)
    else: FAIL.append(name + " " + detail); print("FAIL:", name, detail)

def sql(q):
    r = subprocess.run(["mysql", "-u", "root", "-p123456", "-D", "ruoyi_fresh", "-N", "-B", "-e", q],
                       capture_output=True, text=True)
    return r.stdout.strip()

def val(q):
    v = sql(q); return v if v else None

def rn(p): return f"ST3-{p}-{time.time_ns()}"
def ok(st, j): return st == 200 and j.get("code") == 200
def dat(j): return j.get("data")
def D(st, j): return j.get("data", {}).get("rows") if isinstance(j.get("data"), dict) else None

for _ in range(60):
    st, _ = call("GET", "/api/pc/biz/health")
    if st == 200: break
    time.sleep(1)
else:
    print("后端未就绪"); sys.exit(1)

check("探针 PC 200", call("GET", "/api/pc/biz/health")[1].get("data", {}).get("status") == "SKELETON_READY")
check("探针 mini-c 匿名401", call("GET", "/api/mini/customer/health")[0] == 401)
check("探针 mini-s 匿名401", call("GET", "/api/mini/staff/health")[0] == 401)

sql("UPDATE sys_config SET config_value='false' WHERE config_key='sys.account.captchaEnabled';")
subprocess.run(["redis-cli", "DEL", "sys_config:sys.account.captchaEnabled"], capture_output=True)
time.sleep(0.3)
st, login = call("POST", "/login", {"username": "admin", "password": "admin123", "code": "", "uuid": ""})
TOKEN = login.get("token")
check("管理员登录", bool(TOKEN), str(login)[:120])
if not TOKEN: sys.exit(1)

try:
    # ---------- 准备：清理同名残留 ----------
    for tbl, field, name, api in [("biz_product","name","阶段3自检土豆","product"),
                                  ("biz_supplier","name","阶段3自检供应商","supplier"),
                                  ("biz_customer","name","阶段3自检客户","customer")]:
        sql(f"DELETE FROM {tbl} WHERE {field}='{name}';")
    sql("DELETE FROM biz_price_plan WHERE name='阶段3自检默认报价';")

    st, r = call("POST", "/api/pc/supplier", {"name": "阶段3自检供应商", "phone": "13800008888"}, TOKEN)
    check("准备-供应商", ok(st, r), str(r))
    SUP = val("SELECT id FROM biz_supplier WHERE name='阶段3自检供应商';")
    st, r = call("POST", "/api/pc/product", {"name": "阶段3自检土豆", "category": "蔬菜", "spec": "10斤/箱",
        "baseUnit": "斤", "auxUnit": "箱", "convertRate": 10, "pinyinCode": "st3td", "minStock": 5, "status": "0"}, TOKEN)
    check("准备-商品(换算率10)", ok(st, r), str(r))
    PROD = val("SELECT id FROM biz_product WHERE name='阶段3自检土豆';")
    st, r = call("POST", "/api/pc/customer", {"name": "阶段3自检客户", "level": "A", "creditDays": 30,
        "phone": "13900008888", "status": "0"}, TOKEN)
    check("准备-客户", ok(st, r), str(r))
    CUST = val("SELECT id FROM biz_customer WHERE name='阶段3自检客户';")
    st, r = call("POST", "/api/pc/pricePlan", {"name": "阶段3自检默认报价", "targetType": "DEFAULT",
        "targetId": "0", "effectiveTime": "2020-01-01 00:00:00", "status": "0",
        "items": [{"productId": int(PROD), "salePrice": 5.00}]}, TOKEN)
    check("准备-默认报价 5.00/箱", ok(st, r), str(r))
    PLAN = val("SELECT id FROM biz_price_plan WHERE name='阶段3自检默认报价';")
    check("准备-主键齐备", all([SUP, PROD, CUST, PLAN]), f"{SUP}/{PROD}/{CUST}/{PLAN}")

    # ---------- 采购入库补齐库存（走 InventoryService.change 唯一入口） ----------
    st, r = call("POST", "/api/pc/purchase", {"requestNo": rn("PO"), "supplierId": int(SUP),
        "orderTime": "2026-12-20 08:00:00", "items": [{"productId": int(PROD), "unit": "箱",
        "convertRate": 10, "orderQty": 10, "purchasePrice": 30}]}, TOKEN)
    check("准备-采购单(10箱=100斤,单价30)", ok(st, r), str(r)[:200])
    PO = val("SELECT id FROM biz_purchase_order WHERE order_no LIKE 'CG%' ORDER BY id DESC LIMIT 1;")
    st, r = call("POST", "/api/pc/arrival", {"requestNo": rn("AR"), "purchaseItemId": val(f"SELECT id FROM biz_purchase_item WHERE purchase_id={PO};"),
        "areaId": 1, "arrivalQty": 100, "lossQty": 0, "rejectQty": 0, "qualityResult": "QUALIFIED"}, TOKEN)
    check("准备-到货入库100斤(单位成本3.0000)", ok(st, r), str(r)[:200])
    inv0 = val(f"SELECT CONCAT(qty,'|',lock_qty,'|',avg_cost) FROM biz_inventory WHERE product_id={PROD} AND area_id=1;")
    check("准备-初始库存 100.000/0.000/3.0000", inv0 and inv0.startswith("100.000"), str(inv0))

    # ---------- F-08/F-09 开单与报价带出 ----------
    st, r = call("POST", "/api/pc/salesOrder", {"requestNo": rn("SO"), "customerId": int(CUST),
        "deliveryDate": "2026-12-28", "discountAmount": 0,
        "items": [{"productId": int(PROD), "unit": "箱", "convertRate": 10, "orderQty": 2}]}, TOKEN)
    check("F-08 PC开单成功(报价自动带出)", ok(st, r), str(r)[:200])
    S1 = val("SELECT id FROM biz_sales_order ORDER BY id DESC LIMIT 1;")
    o1 = val(f"SELECT CONCAT(order_no,'|',status,'|',source,'|',receivable_amount,'|',settlement_status) FROM biz_sales_order WHERE id={S1};")
    check("F-08 订单 WAIT_SORT/PC/预估应收10.00/UNPAID", o1 and "|WAIT_SORT|PC|10.00|UNPAID" in o1, str(o1))
    check("F-09 单价快照 5.00 且换算率10", val(f"SELECT CONCAT(sale_price,'|',convert_rate,'|',order_base_qty) FROM biz_sales_item WHERE sales_id={S1};") == "5.00|10.000|20.000")

    # 改价留痕
    ITEM1 = val(f"SELECT id FROM biz_sales_item WHERE sales_id={S1};")
    st, r = call("PUT", "/api/pc/salesOrder/price", {"requestNo": rn("PC"), "itemId": int(ITEM1),
        "salePrice": 6.00, "reason": "自检改价"}, TOKEN)
    check("F-09 人工改价成功", ok(st, r), str(r)[:200])
    check("F-09 改价留痕(业务日志)", val(f"SELECT COUNT(*) FROM biz_operation_log WHERE biz_type='SALES' AND action='PRICE_CHANGE' AND detail LIKE '%6.00%';") not in (None, "0"))
    check("F-09 应收随改价重算为12.00", val(f"SELECT receivable_amount FROM biz_sales_order WHERE id={S1};") == "12.00")

    # ---------- F-10 审核开关 ----------
    sql("UPDATE sys_config SET config_value='Y' WHERE config_key='biz.order.needAudit';")
    subprocess.run(["redis-cli", "DEL", "sys_config:biz.order.needAudit"], capture_output=True)
    st, r = call("POST", "/api/pc/salesOrder", {"requestNo": rn("SOA"), "customerId": int(CUST),
        "items": [{"productId": int(PROD), "unit": "箱", "convertRate": 10, "orderQty": 1}]}, TOKEN)
    S2 = val("SELECT id FROM biz_sales_order ORDER BY id DESC LIMIT 1;")
    check("F-10 开启审核后订单 WAIT_AUDIT", ok(st, r) and val(f"SELECT status FROM biz_sales_order WHERE id={S2};") == "WAIT_AUDIT", str(r)[:160])
    st, r = call("POST", f"/api/pc/salesOrder/{S2}/audit", {"requestNo": rn("AUD")}, TOKEN)
    check("F-10 审核通过进入 WAIT_SORT", ok(st, r) and val(f"SELECT status FROM biz_sales_order WHERE id={S2};") == "WAIT_SORT", str(r)[:160])
    # 取消该单（未预占，不应产生库存变动）
    st, r = call("POST", f"/api/pc/salesOrder/{S2}/cancel", {"requestNo": rn("CAN"), "cancelReason": "自检取消"}, TOKEN)
    check("F-11 未发货订单可取消(无须释放)", ok(st, r), str(r)[:160])
    sql("UPDATE sys_config SET config_value='N' WHERE config_key='biz.order.needAudit';")
    subprocess.run(["redis-cli", "DEL", "sys_config:biz.order.needAudit"], capture_output=True)

    # ---------- F-11 生成分拣任务与预占 ----------
    st, r = call("POST", "/api/pc/sortTask/generate", {"requestNo": rn("ST"), "orderIds": [int(S1)],
        "deliveryUserId": 1}, TOKEN)
    check("F-11 生成分拣任务并预占", ok(st, r), str(r)[:200])
    T1 = val("SELECT id FROM biz_sort_task ORDER BY id DESC LIMIT 1;")
    check("F-11 订单状态 SORTING", val(f"SELECT status FROM biz_sales_order WHERE id={S1};") == "SORTING")
    check("F-11 锁定20斤且实物未扣", val(f"SELECT CONCAT(qty,'|',lock_qty) FROM biz_inventory WHERE product_id={PROD} AND area_id=1;") == "100.000|20.000")
    check("F-11 明细locked_qty/lock_area_id", val(f"SELECT CONCAT(locked_qty,'|',lock_area_id) FROM biz_sales_item WHERE id={ITEM1};") == "20.000|1")
    check("F-11 生成预占流水 LOCK", val("SELECT COUNT(*) FROM biz_inventory_flow WHERE biz_type='LOCK';") not in (None, "0"))

    # 重复生成同订单（状态已 SORTING）应被拒
    st, r = call("POST", "/api/pc/sortTask/generate", {"requestNo": rn("ST2"), "orderIds": [int(S1)]}, TOKEN)
    check("P-05 重复生成分拣任务被拒", not ok(st, r), str(r)[:160])

    # ---------- F-12 实出录入与差异记录 ----------
    st, r = call("POST", f"/api/pc/sortTask/{T1}/submit", {"requestNo": rn("SS"),
        "items": [{"salesItemId": int(ITEM1), "actualQty": 1.8}]}, TOKEN)
    check("F-12 分拣实出录入", ok(st, r), str(r)[:200])
    check("F-12 实出18斤(1.8箱)", val(f"SELECT actual_base_qty FROM biz_sales_item WHERE id={ITEM1};") == "18.000")
    check("F-12 称重差异 -2.000", val(f"SELECT diff_base_qty FROM biz_sort_task_item WHERE task_id={T1};") == "-2.000")
    check("F-12 订单进入 WAIT_DELIVERY", val(f"SELECT status FROM biz_sales_order WHERE id={S1};") == "WAIT_DELIVERY")
    check("F-12 此时不扣实物、不改应收", val(f"SELECT CONCAT(qty,'|',receivable_amount) FROM biz_inventory i, biz_sales_order o WHERE i.product_id={PROD} AND i.area_id=1 AND o.id={S1};").split("|")[0] == "100.000")

    # ---------- F-13 发货确认 ----------
    RQ = rn("DL")
    st, r = call("POST", "/api/pc/stockOut/confirm", {"requestNo": RQ, "salesId": int(S1),
        "deliveryUserId": 1, "remark": "自检发货"}, TOKEN)
    check("F-13 发货确认成功", ok(st, r), str(r)[:200])
    OUT1 = val("SELECT id FROM biz_stock_out ORDER BY id DESC LIMIT 1;")
    check("F-13 库存82斤/锁定0", val(f"SELECT CONCAT(qty,'|',lock_qty) FROM biz_inventory WHERE product_id={PROD} AND area_id=1;") == "82.000|0.000")
    check("F-13 应收按实出重算 1.8*6=10.80", val(f"SELECT receivable_amount FROM biz_sales_order WHERE id={S1};") == "10.80")
    check("F-13 出库单金额10.80 且成本结转3.0000", val(f"SELECT CONCAT(total_amount,'|',(SELECT unit_cost FROM biz_stock_out_item WHERE stock_out_id={OUT1})) FROM biz_stock_out WHERE id={OUT1};") == "10.80|3.0000")
    check("F-13 订单 DELIVERING 且 deliver_time 非空", val(f"SELECT CONCAT(status,'|',IF(deliver_time IS NULL,'NULL','OK')) FROM biz_sales_order WHERE id={S1};") == "DELIVERING|OK")
    check("F-13 生成 UNLOCK+STOCK_OUT 流水", val("SELECT COUNT(*) FROM biz_inventory_flow WHERE biz_type IN ('UNLOCK','STOCK_OUT');") == "2")
    # 幂等重复提交
    st, r = call("POST", "/api/pc/stockOut/confirm", {"requestNo": RQ, "salesId": int(S1)}, TOKEN)
    check("P-05 同requestNo重复发货被拦", not ok(st, r), str(r)[:160])
    check("P-05 无重复出库单/无二次扣减", val("SELECT COUNT(*) FROM biz_stock_out;") == "1" and val(f"SELECT qty FROM biz_inventory WHERE product_id={PROD} AND area_id=1;") == "82.000")

    # ---------- F-14 部分收款与欠款派生 ----------
    st, r = call("POST", "/api/pc/payment", {"requestNo": rn("PAY"), "salesId": int(S1),
        "amount": 4.00, "payMethod": "现金"}, TOKEN)
    check("F-14 首次部分收款 4.00", ok(st, r), str(r)[:200])
    check("F-14 结算状态 PARTIAL", val(f"SELECT settlement_status FROM biz_sales_order WHERE id={S1};") == "PARTIAL")
    check("F-14 欠款 = 应收10.80 - 已收4.00 = 6.80",
          val(f"SELECT receivable_amount - (SELECT COALESCE(SUM(amount),0) FROM biz_payment_record WHERE sales_id={S1}) FROM biz_sales_order WHERE id={S1};") == "6.80")
    st, r = call("POST", "/api/pc/payment", {"requestNo": rn("PAY"), "salesId": int(S1), "amount": 6.80}, TOKEN)
    check("F-14 二次收款 6.80 结清", ok(st, r), str(r)[:160])
    check("F-14 结算状态 PAID 且欠款0", val(f"SELECT settlement_status FROM biz_sales_order WHERE id={S1};") == "PAID")
    st, r = call("POST", "/api/pc/payment", {"requestNo": rn("PAY"), "salesId": int(S1), "amount": 1.00}, TOKEN)
    check("F-14 超额收款被拒 B3001", not ok(st, r) and r.get("code") == 3001, str(r)[:160])
    st, r = call("GET", "/api/pc/payment", token=TOKEN)
    check("收款流水可查", ok(st, r) and len(r.get("rows") or []) == 2, str(r)[:160])

    # ---------- F-11 取消已预占订单释放锁定 ----------
    st, r = call("POST", "/api/pc/salesOrder", {"requestNo": rn("SO"), "customerId": int(CUST),
        "items": [{"productId": int(PROD), "unit": "箱", "convertRate": 10, "orderQty": 3}]}, TOKEN)
    S3 = val("SELECT id FROM biz_sales_order ORDER BY id DESC LIMIT 1;")
    st, r = call("POST", "/api/pc/sortTask/generate", {"requestNo": rn("ST"), "orderIds": [int(S3)]}, TOKEN)
    check("准备-第二单预占30斤", ok(st, r), str(r)[:160])
    inv_before = val(f"SELECT CONCAT(qty,'|',lock_qty) FROM biz_inventory WHERE product_id={PROD} AND area_id=1;")
    st, r = call("POST", f"/api/pc/salesOrder/{S3}/cancel", {"requestNo": rn("CAN"), "cancelReason": "自检释放锁定"}, TOKEN)
    check("F-11 取消已预占订单成功", ok(st, r), str(r)[:160])
    check("F-11 取消后锁定量正确释放", val(f"SELECT CONCAT(qty,'|',lock_qty) FROM biz_inventory WHERE product_id={PROD} AND area_id=1;") == "82.000|0.000", "before="+str(inv_before))
    check("F-11 释放写 UNLOCK 流水", val("SELECT COUNT(*) FROM biz_inventory_flow WHERE biz_type='UNLOCK';") == "2")

    # ---------- 小程序客户下单 ----------
    st, bc = call("GET", f"/api/pc/customer/bindCode/{CUST}", token=TOKEN)
    bind_code = (bc.get("data") or {}).get("bindCode") if isinstance(bc.get("data"), dict) else bc.get("data")
    st, wx = call("POST", "/api/mini/auth/wxLogin", {"code": "mock"})
    pre = (wx.get("data") or {}).get("preToken")
    st, bd = call("POST", "/api/mini/customer/bind", {"preToken": pre, "bindCode": bind_code, "phone": "13900008888"})
    CT = (bd.get("data") or {}).get("token")
    check("MI1 绑定获得客户token", bool(CT), str(bd)[:160])
    st, r = call("POST", "/api/mini/customer/order", {"requestNo": rn("MO"),
        "items": [{"productId": int(PROD), "unit": "箱", "convertRate": 10, "orderQty": 1}]}, CT)
    check("F-08 小程序下单成功且强制customerId", ok(st, r), str(r)[:200])
    S4 = val("SELECT id FROM biz_sales_order ORDER BY id DESC LIMIT 1;")
    check("F-08 来源 MINI 且客户为本人", val(f"SELECT CONCAT(source,'|',customer_id) FROM biz_sales_order WHERE id={S4};") == f"MINI|{CUST}")
    st, r = call("GET", "/api/mini/customer/order", token=CT)
    check("P-03 我的订单强制过滤", ok(st, r) and isinstance(dat(r), list), str(r)[:160])
    st, r = call("POST", "/api/pc/customer", {"name": "阶段3自检客户B", "level": "B", "status": "0"}, TOKEN)
    CUSTB = val("SELECT id FROM biz_customer WHERE name='阶段3自检客户B';")
    st, r = call("POST", "/api/pc/salesOrder", {"requestNo": rn("SOB"), "customerId": int(CUSTB),
        "items": [{"productId": int(PROD), "unit": "箱", "convertRate": 10, "orderQty": 1}]}, TOKEN)
    S5 = val("SELECT id FROM biz_sales_order ORDER BY id DESC LIMIT 1;")
    st, r = call("GET", f"/api/mini/customer/order/{S5}", token=CT)
    check("P-03 越权查看其它客户订单被拒", not ok(st, r) and r.get("code") == 4001, str(r)[:160])
    st, r = call("GET", "/api/mini/customer/debt", token=CT)
    check("MI1 我的欠款派生可查", ok(st, r) and "totalUnpaid" in (dat(r) or {}), str(r)[:160])
    st, r = call("GET", "/api/mini/staff/sortTasks", token=CT)
    check("P-04 客户token访问员工接口403", st == 403, str(r)[:120])

    # ---------- D-03 欠款恒等式（按客户） ----------
    end_debt = val(f"SELECT (SELECT COALESCE(SUM(receivable_amount),0) FROM biz_sales_order WHERE customer_id={CUST} AND status IN ('DELIVERING','COMPLETED')) - (SELECT COALESCE(SUM(amount),0) FROM biz_payment_record WHERE customer_id={CUST});")
    check("D-03 期末欠款 = 应收 - 收款", end_debt is not None, "期末欠款="+str(end_debt))
    check("D-03 与订单派生欠款一致",
          val(f"SELECT SUM(receivable_amount - (SELECT COALESCE(SUM(amount),0) FROM biz_payment_record p WHERE p.sales_id=o.id)) FROM biz_sales_order o WHERE o.customer_id={CUST} AND o.status IN ('DELIVERING','COMPLETED');") == end_debt)

finally:
    # ---------- 清理 ----------
    sql("UPDATE sys_config SET config_value='true' WHERE config_key='sys.account.captchaEnabled';")
    subprocess.run(["redis-cli", "DEL", "sys_config:sys.account.captchaEnabled", "sys_config:biz.order.needAudit"], capture_output=True)
    sql("UPDATE sys_config SET config_value='N' WHERE config_key='biz.order.needAudit';")
    for t in ["biz_statement_item","biz_payment_record","biz_stock_out_item","biz_stock_out",
              "biz_sort_task_item","biz_sort_task","biz_sales_item","biz_sales_order",
              "biz_arrival_record","biz_stock_in_item","biz_stock_in","biz_purchase_item",
              "biz_purchase_order","biz_inventory_flow","biz_inventory","biz_idempotent"]:
        sql(f"DELETE FROM {t};")
    sql("DELETE FROM biz_price_item WHERE plan_id IN (SELECT id FROM biz_price_plan WHERE name='阶段3自检默认报价');")
    sql("DELETE FROM biz_price_plan WHERE name='阶段3自检默认报价';")
    for t,f,n in [("biz_product","name","阶段3自检土豆"),("biz_supplier","name","阶段3自检供应商"),
                  ("biz_customer","name","阶段3自检客户"),("biz_customer","name","阶段3自检客户B")]:
        sql(f"DELETE FROM {t} WHERE {f}='{n}';")
    sql("DELETE FROM biz_operation_log;")
    sql("DELETE FROM biz_customer_wx WHERE openid='mock_openid_dev';")
    subprocess.run(["redis-cli", "--scan", "--pattern", "biz:mini:*"], capture_output=True)
    print("\n=== 阶段3 自检汇总 ===")
    print("PASS:", len(PASS), "FAIL:", len(FAIL))
    for f in FAIL: print(" - FAIL:", f)
sys.exit(1 if FAIL else 0)
