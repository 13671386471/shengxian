# -*- coding: utf-8 -*-
import json, time, urllib.request, urllib.error, urllib.parse, sys, subprocess

BASE = "http://localhost:8080"
PASS, FAIL = [], []

def call(method, path, body=None, token=None, expect=None):
    url = BASE + path
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = token
    data = json.dumps(body, ensure_ascii=False).encode("utf-8") if body is not None else None
    req = urllib.request.Request(url, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req, timeout=10) as resp:
            status, raw = resp.status, resp.read().decode("utf-8")
    except urllib.error.HTTPError as e:
        status, raw = e.code, e.read().decode("utf-8")
    try:
        j = json.loads(raw)
    except Exception:
        j = {"raw": raw}
    if expect is not None and status != expect:
        FAIL.append(f"{method} {path} -> HTTP {status} (期望 {expect}) {raw[:300]}")
    return status, j

def check(name, cond, detail=""):
    if cond:
        PASS.append(name)
        print("PASS:", name, detail)
    else:
        FAIL.append(name + " " + detail)
        print("FAIL:", name, detail)

# 等待后端就绪
for _ in range(40):
    try:
        st, _ = call("GET", "/api/pc/biz/health")
        if st == 200:
            break
    except Exception:
        pass
    time.sleep(1)
else:
    print("后端未就绪"); sys.exit(1)

st, h = call("GET", "/api/pc/biz/health")
check("探针 PC /api/pc/biz/health", st == 200 and h.get("data", {}).get("status") == "SKELETON_READY", str(h.get("data")))
check("探针 Mini customer 匿名拦截", call("GET", "/api/mini/customer/health")[0] == 401)
check("探针 Mini staff 匿名拦截", call("GET", "/api/mini/staff/health")[0] == 401)

st, login = call("POST", "/login", {"username": "admin", "password": "admin123", "code": "", "uuid": ""})
token = login.get("token")
check("管理员登录", st == 200 and bool(token), "token=" + str(token)[:20] + "...")
if not token:
    print("登录失败，终止"); sys.exit(1)

# F-01 供应商 CRUD
st, r = call("POST", "/api/pc/supplier", {"name": "自检供应商A", "contact": "测试", "phone": "13800000001"}, token)
check("F-01 新增供应商", st == 200 and r.get("code") == 200, str(r))
st, lst = call("GET", "/api/pc/supplier?name=" + urllib.parse.quote("自检供应商A"), token=token)
sup = (lst.get("rows") or [{}])[0]
check("F-01 查询供应商", lst.get("total", 0) >= 1 and sup.get("name") == "自检供应商A")
sup_id = sup.get("id")
st, r = call("PUT", "/api/pc/supplier", {**sup, "status": "1"}, token)
check("F-01 停用供应商", st == 200 and r.get("code") == 200, str(r))

# F-01 客户 CRUD + 绑定码
st, r = call("POST", "/api/pc/customer", {"name": "自检客户A", "level": "A", "creditDays": 15, "phone": "13900000001", "salesmanId": 1}, token)
check("F-01 新增客户", st == 200 and r.get("code") == 200, str(r))
st, lst = call("GET", "/api/pc/customer?name=" + urllib.parse.quote("自检客户A"), token=token)
cust = (lst.get("rows") or [{}])[0]
cust_id = cust.get("id")
check("F-01 查询客户", bool(cust_id))
st, br = call("GET", f"/api/pc/customer/bindCode/{cust_id}", token=token)
bind_code = br.get("data", {}).get("bindCode")
check("F-01 生成绑定码", st == 200 and bool(bind_code), str(bind_code))

# F-01/F-02 商品 CRUD + 单位换算字段
st, r = call("POST", "/api/pc/product", {"name": "自检上海青", "category": "蔬菜", "spec": "500g/把", "baseUnit": "斤", "auxUnit": "筐", "convertRate": 20, "barcode": "TESTBARCODE001", "pinyinCode": "ZJSHQ", "storageTemp": "常温", "minStock": 5}, token)
check("F-01/F-02 新增商品(含换算率)", st == 200 and r.get("code") == 200, str(r))
st, dup = call("POST", "/api/pc/product", {"name": "自检重复条码", "category": "蔬菜", "baseUnit": "斤", "barcode": "TESTBARCODE001"}, token)
check("F-01 条码唯一校验", dup.get("code") != 200, str(dup))
st, lst = call("GET", "/api/pc/product?name=" + urllib.parse.quote("自检上海青"), token=token)
prod = (lst.get("rows") or [{}])[0]
prod_id = prod.get("id")
check("F-02 换算率留存", prod.get("convertRate") is not None and float(prod["convertRate"]) == 20.0, str(prod.get("convertRate")))

# F-03 报价三级匹配
plans = {}
for ttype, tid, price, label in [
    ("DEFAULT", "0", "3.00", "默认"),
    ("LEVEL", "A", "3.50", "等级"),
    ("CUSTOMER", str(cust_id), "4.00", "专属"),
]:
    st, r = call("POST", "/api/pc/pricePlan", {
        "name": "自检" + label + "方案", "targetType": ttype, "targetId": tid,
        "effectiveTime": "2020-01-01 00:00:00", "status": "0",
        "items": [{"productId": prod_id, "salePrice": float(price)}]
    }, token)
    check(f"F-03 新增{label}报价方案", st == 200 and r.get("code") == 200, str(r))
    st, pl = call("GET", "/api/pc/pricePlan?name=" + urllib.parse.quote("自检" + label + "方案"), token=token)
    plans[ttype] = (pl.get("rows") or [{}])[0].get("id")

st, m = call("GET", f"/api/pc/price/match?customerId={cust_id}&productId={prod_id}", token=token)
check("F-03 命中客户专属报价(4.00)", st == 200 and m.get("data", {}).get("sale_price") is not None and float(m["data"]["sale_price"]) == 4.0, str(m.get("data")))

# 停用专属方案 -> 应命中等级方案 3.50
call("PUT", "/api/pc/pricePlan", {"id": plans["CUSTOMER"], "name": "自检专属方案", "targetType": "CUSTOMER",
     "targetId": str(cust_id), "effectiveTime": "2020-01-01 00:00:00", "status": "1",
     "items": [{"productId": prod_id, "salePrice": 4.00}]}, token)
st, m = call("GET", f"/api/pc/price/match?customerId={cust_id}&productId={prod_id}", token=token)
check("F-03 专属停用后命中等级报价(3.50)", st == 200 and m.get("data", {}).get("sale_price") is not None and float(m["data"]["sale_price"]) == 3.5, str(m.get("data")))

# 小程序绑定与客户报价隔离 P-03
st, wx = call("POST", "/api/mini/auth/wxLogin", {"code": "mock"})
pre_token = wx.get("data", {}).get("preToken")
check("P-03 wxLogin 返回未绑定+preToken", st == 200 and wx.get("data", {}).get("bindStatus") == "UNBOUND" and bool(pre_token), str(wx.get("data")))
st, bind = call("POST", "/api/mini/customer/bind", {"preToken": pre_token, "bindCode": bind_code, "phone": "13900000001"})
c_token = bind.get("data", {}).get("token")
check("P-03 绑定码+手机号校验通过", st == 200 and bool(c_token), str(bind.get("data")))
st, goods = call("GET", "/api/mini/customer/goods", token=c_token)
print("DEBUG goods:", st, str(goods)[:500], "custId=", cust_id, "prodId=", prod_id)
mine = [g for g in (goods.get("data") or []) if g.get("id") == prod_id]
check("P-03 登录后商品返回专属报价(4.00/3.50)", st == 200 and bool(mine) and mine[0].get("salePrice") is not None and float(mine[0]["salePrice"]) in (4.0, 3.5), str(mine))
st, forbid = call("GET", "/api/mini/staff/sortTasks", token=c_token, expect=403)
check("P-04 客户token访问员工接口被拒(403)", st == 403, str(forbid))
st, ban = call("POST", "/api/mini/customer/bind", {"preToken": pre_token, "bindCode": bind_code, "phone": "13900000001"})
check("P-03 同一preToken不可重复绑定", ban.get("code") != 200, str(ban))

# P-02 业务员数据隔离
subprocess.run(["mysql", "-u", "root", "-p123456", "ruoyi_fresh", "-e",
    "DELETE FROM sys_user WHERE user_name='test_salesman'; "
    "INSERT INTO sys_user(user_name, nick_name, password, status, del_flag, create_by, create_time) "
    "SELECT 'test_salesman', '自检业务员', password, '0', '0', 'admin', NOW() FROM sys_user WHERE user_id=1; "
    "INSERT INTO sys_user_role(user_id, role_id) VALUES (LAST_INSERT_ID(), 103); "
    "UPDATE biz_customer SET salesman_id = (SELECT user_id FROM sys_user WHERE user_name='test_salesman') "
    "WHERE id = " + str(cust_id) + ";"], capture_output=True)
st, sl = call("POST", "/login", {"username": "test_salesman", "password": "admin123", "code": "", "uuid": ""})
s_token = sl.get("token")
check("P-02 业务员登录", st == 200 and bool(s_token), str(sl)[:120])
if s_token:
    st, sc = call("GET", "/api/pc/customer", token=s_token)
    rows = sc.get("rows") or []
    check("P-02 业务员仅见本人客户", st == 200 and len(rows) == 1 and rows[0].get("id") == cust_id,
          f"返回客户ID {[r.get('id') for r in rows]}，期望仅 [{cust_id}]")
    st, override = call("GET", "/api/pc/customer?salesmanId=1", token=s_token)
    orows = override.get("rows") or []
    check("P-02 强制覆盖传入salesmanId防越权", st == 200 and len(orows) == 1 and orows[0].get("id") == cust_id,
          f"返回 {[r.get('id') for r in orows]}")

# 清理自检数据
for ttype, pid in plans.items():
    if pid: call("DELETE", f"/api/pc/pricePlan/{pid}", token=token)
if prod_id: call("DELETE", f"/api/pc/product/{prod_id}", token=token)
if cust_id: call("DELETE", f"/api/pc/customer/{cust_id}", token=token)
if sup_id: call("DELETE", f"/api/pc/supplier/{sup_id}", token=token)
subprocess.run(["redis-cli", "DEL", "biz:mini:bind:" + str(bind_code), "biz:mini:token:" + str(c_token),
                "biz:mini:pre:" + str(pre_token)], capture_output=True)
subprocess.run(["mysql", "-u", "root", "-p123456", "ruoyi_fresh", "-e",
                "DELETE FROM biz_customer_wx WHERE openid='mock_openid_dev'; "
                "DELETE FROM sys_user_role WHERE user_id IN (SELECT user_id FROM sys_user WHERE user_name='test_salesman'); "
                "DELETE FROM sys_user WHERE user_name='test_salesman';"], capture_output=True)

print("\n=== 自检汇总 ===")
print("PASS:", len(PASS), "FAIL:", len(FAIL))
for f in FAIL:
    print(" - FAIL:", f)
sys.exit(1 if FAIL else 0)
