# -*- coding: utf-8 -*-
"""阶段 2「采购到货入库」接口自检：F-04~F-07 / D-01 / D-02 / 幂等 / 状态机 / 小程序接口"""
import json, time, urllib.request, urllib.error, urllib.parse, subprocess, sys

BASE = "http://localhost:8080"
PASS, FAIL = [], []
CREATED = {"purchases": [], "arrivals": [], "stockIns": [], "no": [], "logNo": []}

def call(method, path, body=None, token=None):
    url = BASE + path
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = token
    data = json.dumps(body, ensure_ascii=False).encode("utf-8") if body is not None else None
    req = urllib.request.Request(url, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req, timeout=15) as resp:
            status, raw = resp.status, resp.read().decode("utf-8")
    except urllib.error.HTTPError as e:
        status, raw = e.code, e.read().decode("utf-8")
    except Exception as e:
        return 0, {"raw": str(e)}
    try:
        j = json.loads(raw)
    except Exception:
        j = {"raw": raw}
    return status, j

def check(name, cond, detail=""):
    if cond:
        PASS.append(name); print("PASS:", name, detail)
    else:
        FAIL.append(name + " " + detail); print("FAIL:", name, detail)

def sql(q, quiet=True):
    r = subprocess.run(["mysql", "-u", "root", "-p123456", "-D", "ruoyi_fresh", "-N", "-B", "-e", q],
                       capture_output=True, text=True)
    return r.stdout.strip()

def rn(prefix):
    return f"ST2-{prefix}-{time.time_ns()}"

def ok(st, j):
    return st == 200 and j.get("code") == 200

def data(st, j):
    return j.get("data") if st == 200 else None

# ---- 等待后端 ----
for _ in range(40):
    st, _ = call("GET", "/api/pc/biz/health")
    if st == 200:
        break
    time.sleep(1)
else:
    print("后端未就绪"); sys.exit(1)

check("探针 PC /api/pc/biz/health", call("GET", "/api/pc/biz/health")[1].get("data", {}).get("status") == "SKELETON_READY")
check("探针 Mini customer 匿名 401", call("GET", "/api/mini/customer/health")[0] == 401)
check("探针 Mini staff 匿名 401", call("GET", "/api/mini/staff/health")[0] == 401)

sql("UPDATE sys_config SET config_value='false' WHERE config_key='sys.account.captchaEnabled';")
subprocess.run(["redis-cli", "DEL", "sys_config:sys.account.captchaEnabled"], capture_output=True)
time.sleep(0.3)
st, login = call("POST", "/login", {"username": "admin", "password": "admin123", "code": "", "uuid": ""})
TOKEN = login.get("token")
check("管理员登录", bool(TOKEN), str(login)[:120])
if not TOKEN:
    sql("UPDATE sys_config SET config_value='true' WHERE config_key='sys.account.captchaEnabled';")
    sys.exit(1)

try:
    # ---- 基础数据（先清理同名残留，保证可重复运行）----
    st, old = call("GET", "/api/pc/product?name=" + urllib.parse.quote("阶段2自检白菜"), token=TOKEN)
    for row in (old.get("rows") or []):
        call("DELETE", f"/api/pc/product/{row['id']}", token=TOKEN)
    st, old = call("GET", "/api/pc/supplier?name=" + urllib.parse.quote("阶段2自检供应商"), token=TOKEN)
    for row in (old.get("rows") or []):
        call("DELETE", f"/api/pc/supplier/{row['id']}", token=TOKEN)
    st, r = call("POST", "/api/pc/supplier", {"name": "阶段2自检供应商", "contact": "自检", "phone": "13800009999"}, TOKEN)
    check("准备-新增供应商", ok(st, r), str(r))
    st, rs = call("GET", "/api/pc/supplier?name=" + urllib.parse.quote("阶段2自检供应商"), token=TOKEN)
    SUP = (rs.get("rows") or [{}])[0].get("id")
    st, r = call("POST", "/api/pc/product", {"name": "阶段2自检白菜", "category": "蔬菜", "spec": "10斤/箱",
        "baseUnit": "斤", "auxUnit": "箱", "convertRate": 10, "pinyinCode": "zjbc", "status": "0"}, TOKEN)
    check("准备-新增商品(辅助单位换算率10)", ok(st, r), str(r))
    st, rp = call("GET", "/api/pc/product?name=" + urllib.parse.quote("阶段2自检白菜"), token=TOKEN)
    PROD = (rp.get("rows") or [{}])[0].get("id")
    check("准备-供应商/商品ID", bool(SUP and PROD), f"sup={SUP}, prod={PROD}")
    if not (SUP and PROD):
        raise RuntimeError("基础数据准备失败")

    def new_order(qty, unit, price):
        st, r = call("POST", "/api/pc/purchase", {"supplierId": SUP, "requestNo": rn("CG"),
            "items": [{"productId": PROD, "unit": unit, "orderQty": qty, "purchasePrice": price}]}, TOKEN)
        pid = data(st, r)
        if pid: CREATED["purchases"].append(pid)
        return st, r, pid

    def arrival(item_id, qty, loss=0, reject=0, quality="QUALIFIED", area=1, req=None,
                bearer=None, reason=None, token=TOKEN, path="/api/pc/arrival"):
        body = {"requestNo": req or rn("ARRIVAL"), "purchaseItemId": item_id, "areaId": area,
                "arrivalQty": qty, "lossQty": loss, "rejectQty": reject, "qualityResult": quality}
        if loss > 0:
            body["lossBearer"] = bearer or "COST"
            body["lossReason"] = reason or "运输挤压"
        if reject > 0:
            body["rejectReason"] = "自检拒收"
        st, r = call("POST", path, body, token)
        d = data(st, r)
        if isinstance(d, dict) and d.get("id"):
            CREATED["arrivals"].append(d["id"])
            CREATED["no"].append(d.get("arrivalNo"))
            if d.get("stockInId"): CREATED["stockIns"].append(d["stockInId"])
        return st, r, d

    def items_of(pid):
        st, r = call("GET", f"/api/pc/purchase/{pid}/items", token=TOKEN)
        return (r.get("data") or []) if st == 200 else []

    def order_status(pid):
        st, r = call("GET", f"/api/pc/purchase/{pid}", token=TOKEN)
        return ((r.get("data") or {}).get("order") or {}).get("status")

    # ---- 采购单明细快照 ----
    st, r, P1 = new_order(10, "箱", 30.00)
    check("采购单-新增(辅助单位箱,10箱×30元)", ok(st, r) and bool(P1), str(r)[:160])
    it1 = items_of(P1)[0] if P1 else {}
    check("采购单-换算率快照与基本单位数量", it1.get("convertRate") is not None
          and abs(float(it1["convertRate"]) - 10) < 1e-6 and abs(float(it1.get("orderBaseQty") or 0) - 100) < 1e-6,
          f"rate={it1.get('convertRate')} baseQty={it1.get('orderBaseQty')} unit={it1.get('unit')}")
    st, r = call("GET", f"/api/pc/purchase/{P1}", token=TOKEN)
    check("采购单-总金额快照(300.00)", abs(float(((r.get("data") or {}).get("order") or {}).get("totalAmount") or 0) - 300) < 1e-6,
          str(((r.get("data") or {}).get("order") or {}).get("totalAmount")))

    # ---- F-04 分批到货 ----
    st, r, A1 = arrival(it1["id"], 30, loss=2)
    check("F-04 第1批到货(30,损耗2)", ok(st, r) and abs(float(A1["inQty"]) - 28) < 1e-6,
          f"inQty={A1.get('inQty')} settleQty={A1.get('settleQty')} no={A1.get('arrivalNo')}")
    check("F-04 第1批后状态=部分到货", order_status(P1) == "PARTIAL_ARRIVAL", str(order_status(P1)))
    it1b = items_of(P1)[0]
    check("F-04 累计到货/入库回写", abs(float(it1b["arrivedBaseQty"]) - 30) < 1e-6
          and abs(float(it1b["inBaseQty"]) - 28) < 1e-6,
          f"arrived={it1b.get('arrivedBaseQty')} in={it1b.get('inBaseQty')} remain={it1b.get('remainBaseQty')}")

    st, r, A2 = arrival(it1["id"], 70)
    check("F-04 第2批到货(70)", ok(st, r) and abs(float(A2["inQty"]) - 70) < 1e-6, str(r)[:160])
    check("F-04 全部到齐后状态=已完成", order_status(P1) == "COMPLETED", str(order_status(P1)))
    st, ar = call("GET", f"/api/pc/purchase/{P1}/arrivals", token=TOKEN)
    check("F-04 分批到货记录可查询(2条)", len(ar.get("data") or []) == 2, str(len(ar.get("data") or [])))

    # ---- D-01 恒等式 ----
    bad = sql("SELECT COUNT(*) FROM biz_arrival_record WHERE del_flag='0' AND (arrival_qty - loss_qty - reject_qty) <> in_qty;")
    check("D-01 入库数量=到货-损耗-拒收", bad in ("0", ""), "异常行数=" + str(bad))
    # ---- D-02 库存与流水一致 ----
    bad2 = sql("SELECT COUNT(*) FROM biz_inventory i LEFT JOIN (SELECT product_id,area_id,SUM(change_qty) s FROM biz_inventory_flow GROUP BY product_id,area_id) f ON f.product_id=i.product_id AND f.area_id=i.area_id WHERE i.del_flag='0' AND i.qty <> COALESCE(f.s,0);")
    check("D-02 期末库存=流水逐笔累加", bad2 in ("0", ""), "异常行数=" + str(bad2))
    stock = sql(f"SELECT qty, avg_cost FROM biz_inventory WHERE product_id={PROD} AND area_id=1;")
    check("D-02 库存实物=98且移动加权成本=3.0000", "98.000" in stock and "3.0000" in stock, stock)
    st, si = call("GET", f"/api/pc/stockIn/{A2['stockInId']}", token=TOKEN)
    check("入库单详情含明细与打印数据", ok(st, si) and len((si.get("data") or {}).get("items") or []) == 1, str(si)[:200])
    st, ad = call("GET", f"/api/pc/arrival/{A1['id']}", token=TOKEN)
    check("到货单详情含商品/库区/供应商", ok(st, ad) and bool((ad.get("data") or {}).get("productName")), str(ad)[:180])

    # ---- F-05 质检与拒收 ----
    st, r, P2 = new_order(20, "斤", 3.00)
    it2 = items_of(P2)[0]
    st, r, A3 = arrival(it2["id"], 10, quality="CONCESSION")
    check("F-05 让步接收视同合格入库(10)", ok(st, r) and abs(float(A3["inQty"]) - 10) < 1e-6, str(r)[:160])
    st, r, A4 = arrival(it2["id"], 10, reject=10, quality="REJECT")
    check("F-05 拒收入库=0且不可结算", ok(st, r) and abs(float(A4["inQty"])) < 1e-6
          and abs(float(A4["settleQty"])) < 1e-6, f"in={A4.get('inQty')} settle={A4.get('settleQty')}")
    st, r, P_LOSS = new_order(6, "斤", 3.00)
    it_loss = items_of(P_LOSS)[0]
    st, r = call("POST", "/api/pc/arrival", {"requestNo": rn("BAD"), "purchaseItemId": it_loss["id"], "areaId": 1,
        "arrivalQty": 2, "lossQty": 1, "qualityResult": "QUALIFIED"}, TOKEN)
    check("损耗>0缺承担方被拒", not ok(st, r) and r.get("code") == 1001, str(r)[:160])
    st, r, A_LOSS = arrival(it_loss["id"], 2, loss=1, bearer="SUPPLIER", reason="运输挤压")
    check("损耗承担方=供应商时合法", ok(st, r) and r.get("code") == 200, str(r)[:160])

    # 全拒收关闭状态
    st, r, P3 = new_order(5, "斤", 3.00)
    it3 = items_of(P3)[0]
    st, r, A5 = arrival(it3["id"], 5, reject=5, quality="REJECT")
    check("F-05 全部拒收→REJECT_CLOSED", ok(st, r) and order_status(P3) == "REJECT_CLOSED", str(order_status(P3)))

    # ---- F-06 到货登记防改 ----
    st, r = call("PUT", f"/api/pc/arrival/{A1['id']}", {"inQty": 999}, TOKEN)
    check("F-06 到货单无修改接口(PUT)", not ok(st, r), f"HTTP {st} {str(r)[:100]}")
    st, r = call("DELETE", f"/api/pc/arrival/{A1['id']}", None, TOKEN)
    check("F-06 到货单无删除接口(DELETE)", not ok(st, r), f"HTTP {st} {str(r)[:100]}")
    cnt = sql(f"SELECT COUNT(*) FROM biz_arrival_record WHERE id={A1['id']} AND in_qty=28;")
    check("F-06 到货记录未被篡改", cnt == "1", "count=" + str(cnt))

    # ---- F-07 超收与人工关闭 ----
    st, r, P4 = new_order(10, "斤", 3.00)
    it4 = items_of(P4)[0]
    st, r = call("POST", "/api/pc/arrival", {"requestNo": rn("OVER"), "purchaseItemId": it4["id"], "areaId": 1,
        "arrivalQty": 11, "qualityResult": "QUALIFIED"}, TOKEN)
    check("F-07 超收拦截 B1004", not ok(st, r) and r.get("code") == 1004, str(r)[:160])
    st, r, A6 = arrival(it4["id"], 4)
    check("F-07 部分到货后状态=部分到货", ok(st, r) and order_status(P4) == "PARTIAL_ARRIVAL", str(order_status(P4)))
    st, r = call("POST", f"/api/pc/purchase/{P4}/close", {"requestNo": rn("CLOSE"), "closeReason": ""}, TOKEN)
    check("F-07 关闭缺原因被拒", not ok(st, r), str(r)[:120])
    st, r = call("POST", f"/api/pc/purchase/{P4}/close", {"requestNo": rn("CLOSE"), "closeReason": "供应商缺货，另行采购"}, TOKEN)
    check("F-07 人工关闭成功", ok(st, r) and order_status(P4) == "PARTIAL_CLOSED", str(order_status(P4)))
    st, r = call("POST", "/api/pc/arrival", {"requestNo": rn("AFTERCLOSE"), "purchaseItemId": it4["id"], "areaId": 1,
        "arrivalQty": 1, "qualityResult": "QUALIFIED"}, TOKEN)
    check("F-07 关闭后禁止继续到货(B1002)", not ok(st, r) and r.get("code") == 1002, str(r)[:160])

    # ---- 幂等 ----
    st, r, P5 = new_order(8, "斤", 3.00)
    it5 = items_of(P5)[0]
    same = rn("IDEM")
    st, r, A7 = arrival(it5["id"], 8, req=same)
    before = sql(f"SELECT COUNT(*) FROM biz_arrival_record WHERE purchase_id={P5};")
    st2, r2 = call("POST", "/api/pc/arrival", {"requestNo": same, "purchaseItemId": it5["id"], "areaId": 1,
        "arrivalQty": 8, "qualityResult": "QUALIFIED"}, TOKEN)
    after = sql(f"SELECT COUNT(*) FROM biz_arrival_record WHERE purchase_id={P5};")
    check("幂等-同一requestNo重复提交被拦截", ok(st, r) and not ok(st2, r2), str(r2)[:160])
    check("幂等-不产生重复到货单", before == "1" and after == "1", f"before={before} after={after}")
    idem = sql(f"SELECT biz_no FROM biz_idempotent WHERE request_no='{same}';")
    check("幂等-回填关联单号", bool(idem) and idem.startswith("DH"), "biz_no=" + str(idem))
    st, r = call("POST", f"/api/pc/purchase/{P5}/close", {"requestNo": rn("CLOSE2"), "closeReason": "x"}, TOKEN)
    check("幂等-已完成采购单不可关闭(B1002)", not ok(st, r) and r.get("code") == 1002, str(r)[:160])

    # ---- 小程序员工接口 ----
    st, tasks = call("GET", "/api/mini/staff/arrivalTasks", token=TOKEN)
    check("MI2 员工待到货任务接口", st == 200 and isinstance(tasks.get("data"), list), str(tasks)[:160])
    st, areas = call("GET", "/api/mini/staff/areas", token=TOKEN)
    check("MI2 员工库区选项(3个)", st == 200 and len(areas.get("data") or []) == 3, str(areas)[:160])
    st, r, P6 = new_order(6, "斤", 3.00)
    it6 = items_of(P6)[0]
    st, r = call("POST", "/api/mini/staff/arrival", {"requestNo": rn("MINI"), "purchaseItemId": it6["id"],
        "arrivalQty": 6, "lossQty": 0, "rejectQty": 0, "qualityResult": "QUALIFIED"}, TOKEN)
    d = data(st, r)
    if isinstance(d, dict) and d.get("id"):
        CREATED["arrivals"].append(d["id"]); CREATED["no"].append(d.get("arrivalNo"))
        if d.get("stockInId"): CREATED["stockIns"].append(d["stockInId"])
    check("MI2 小程序简化到货登记(默认库区)", ok(st, r) and abs(float(d.get("inQty") or 0) - 6) < 1e-6, str(r)[:180])
    check("MI2 小程序登记后采购单完成", order_status(P6) == "COMPLETED", str(order_status(P6)))
    check("MI2 默认库区取常温区(id最小)", d.get("areaId") == 1, "areaId=" + str(d.get("areaId")))
    check("MI2 客户形态token访问员工接口被拒", call("GET", "/api/mini/staff/arrivalTasks", token="mini:customer:fake")[0] in (401, 403))

    # ---- 状态机非法流转 ----
    bad3 = sql("SELECT COUNT(*) FROM biz_purchase_order WHERE status NOT IN ('WAIT_ARRIVAL','PARTIAL_ARRIVAL','COMPLETED','PARTIAL_CLOSED','REJECT_CLOSED','CANCELLED');")
    check("状态机-无非法状态", bad3 in ("0", ""), "异常行数=" + str(bad3))

    # ---- 三端探针复检 ----
    check("收尾-PC探针仍200", call("GET", "/api/pc/biz/health")[0] == 200)
    check("收尾-mini探针仍401", call("GET", "/api/mini/staff/health")[0] == 401)

finally:
    # ---- 清理自检数据，恢复到初始化状态 ----
    ids = CREATED["purchases"]
    if ids:
        idlist = ",".join(str(int(x)) for x in ids)
        sql(f"DELETE FROM biz_stock_in_item WHERE stock_in_id IN (SELECT id FROM biz_stock_in WHERE purchase_id IN ({idlist})); "
            f"DELETE FROM biz_stock_in WHERE purchase_id IN ({idlist}); "
            f"DELETE FROM biz_arrival_record WHERE purchase_id IN ({idlist}); "
            f"DELETE FROM biz_purchase_item WHERE purchase_id IN ({idlist}); "
            f"DELETE FROM biz_purchase_order WHERE id IN ({idlist});")
    if CREATED["stockIns"]:
        sids = ",".join(str(int(x)) for x in CREATED["stockIns"])
        sql(f"DELETE FROM biz_stock_in_item WHERE stock_in_id IN ({sids});")
    if CREATED["arrivals"]:
        aids = ",".join(str(int(x)) for x in CREATED["arrivals"])
        sql(f"DELETE FROM biz_arrival_record WHERE id IN ({aids});")
    if PROD:
        sql(f"DELETE FROM biz_inventory_flow WHERE product_id={PROD}; DELETE FROM biz_inventory WHERE product_id={PROD};")
    sql("DELETE FROM biz_idempotent WHERE request_no LIKE 'ST2-%';")
    nos = [x for x in CREATED["no"] if x]
    if nos:
        inlist = ",".join("'" + x + "'" for x in nos)
        sql(f"DELETE FROM biz_operation_log WHERE biz_no IN ({inlist});")
    # 清理已删除单据的孤儿操作日志（采购单/到货单）
    sql("DELETE FROM biz_operation_log WHERE (biz_type='PURCHASE' AND biz_no NOT IN (SELECT order_no FROM biz_purchase_order)) "
        "OR (biz_type='ARRIVAL' AND biz_no NOT IN (SELECT arrival_no FROM biz_arrival_record));")
    for path in (f"/api/pc/product/{PROD}" if PROD else None, f"/api/pc/supplier/{SUP}" if SUP else None):
        if path: call("DELETE", path, token=TOKEN)
    sql("UPDATE sys_config SET config_value='true' WHERE config_key='sys.account.captchaEnabled';")
    subprocess.run(["redis-cli", "DEL", "sys_config:sys.account.captchaEnabled"], capture_output=True)
    print("\n=== 自检汇总 ===")
    print("PASS:", len(PASS), "FAIL:", len(FAIL))
    for f in FAIL:
        print(" - FAIL:", f)

sys.exit(1 if FAIL else 0)
