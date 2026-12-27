-- ============================================================
-- 食材配送进销存系统 初始化数据
-- 依据：《食材配送进销存系统_开发设计文档.md》4.6 节
-- 执行顺序：ry_20261117.sql -> quartz.sql -> biz_schema.sql -> biz_init_data.sql
-- 说明：3 个业务 Quartz Job 在 B8 实装后启用(status=0)
-- ============================================================
SET NAMES utf8mb4;

-- ------------------------------------------------------------
-- 1、业务字典类型
-- ------------------------------------------------------------
INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, status, create_by, create_time, remark) VALUES
(101, '商品分类',     'biz_product_category', '0', 'admin', sysdate(), '蔬菜/肉禽/干货/调料'),
(102, '储存温层',     'biz_storage_temp',     '0', 'admin', sysdate(), '常温/冷藏/冷冻'),
(103, '客户等级',     'biz_customer_level',   '0', 'admin', sysdate(), 'A级/B级/C级'),
(104, '损耗原因',     'biz_loss_reason',      '0', 'admin', sysdate(), '到货损耗与库存报损原因'),
(105, '盘点原因',     'biz_check_reason',     '0', 'admin', sysdate(), '盘盈盘亏原因'),
(106, '收款方式',     'biz_pay_method',       '0', 'admin', sysdate(), '一期仅线下收款登记'),
(107, '质检结果',     'biz_quality_result',   '0', 'admin', sysdate(), '合格/不合格/让步接收/拒收'),
(108, '损耗承担方',   'biz_loss_bearer',      '0', 'admin', sysdate(), '采购成本/供应商');

-- ------------------------------------------------------------
-- 2、业务字典数据
-- ------------------------------------------------------------
INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, list_class, is_default, status, create_by, create_time, remark) VALUES
(1001, 1, '蔬菜', '蔬菜', 'biz_product_category', 'primary', 'Y', '0', 'admin', sysdate(), ''),
(1002, 2, '肉禽', '肉禽', 'biz_product_category', 'success', 'N', '0', 'admin', sysdate(), ''),
(1003, 3, '干货', '干货', 'biz_product_category', 'warning', 'N', '0', 'admin', sysdate(), ''),
(1004, 4, '调料', '调料', 'biz_product_category', 'info',    'N', '0', 'admin', sysdate(), ''),
(1011, 1, '常温', '常温', 'biz_storage_temp', 'primary', 'Y', '0', 'admin', sysdate(), ''),
(1012, 2, '冷藏', '冷藏', 'biz_storage_temp', 'info',    'N', '0', 'admin', sysdate(), ''),
(1013, 3, '冷冻', '冷冻', 'biz_storage_temp', 'warning', 'N', '0', 'admin', sysdate(), ''),
(1021, 1, 'A级', 'A', 'biz_customer_level', 'primary', 'Y', '0', 'admin', sysdate(), ''),
(1022, 2, 'B级', 'B', 'biz_customer_level', 'success', 'N', '0', 'admin', sysdate(), ''),
(1023, 3, 'C级', 'C', 'biz_customer_level', 'warning', 'N', '0', 'admin', sysdate(), ''),
(1031, 1, '腐烂变质', '腐烂变质', 'biz_loss_reason', '', 'N', '0', 'admin', sysdate(), ''),
(1032, 2, '运输挤压', '运输挤压', 'biz_loss_reason', '', 'N', '0', 'admin', sysdate(), ''),
(1033, 3, '称重损耗', '称重损耗', 'biz_loss_reason', '', 'N', '0', 'admin', sysdate(), ''),
(1034, 4, '过期报废', '过期报废', 'biz_loss_reason', '', 'N', '0', 'admin', sysdate(), ''),
(1041, 1, '自然损耗', '自然损耗', 'biz_check_reason', '', 'Y', '0', 'admin', sysdate(), ''),
(1042, 2, '录入错误', '录入错误', 'biz_check_reason', '', 'N', '0', 'admin', sysdate(), ''),
(1051, 1, '现金',   'CASH',     'biz_pay_method', '', 'Y', '0', 'admin', sysdate(), ''),
(1052, 2, '银行转账', 'TRANSFER', 'biz_pay_method', '', 'N', '0', 'admin', sysdate(), ''),
(1053, 3, '微信线下', 'WX_OFFLINE', 'biz_pay_method', '', 'N', '0', 'admin', sysdate(), ''),
(1061, 1, '合格',     'QUALIFIED',  'biz_quality_result', 'success', 'Y', '0', 'admin', sysdate(), ''),
(1062, 2, '不合格',   'UNQUALIFIED','biz_quality_result', 'danger',  'N', '0', 'admin', sysdate(), ''),
(1063, 3, '让步接收', 'CONCESSION', 'biz_quality_result', 'warning', 'N', '0', 'admin', sysdate(), '视同合格入库、不折价'),
(1064, 4, '拒收',     'REJECT',     'biz_quality_result', 'danger',  'N', '0', 'admin', sysdate(), ''),
(1071, 1, '采购成本', 'COST',     'biz_loss_bearer', '', 'Y', '0', 'admin', sysdate(), ''),
(1072, 2, '供应商承担', 'SUPPLIER', 'biz_loss_bearer', '', 'N', '0', 'admin', sysdate(), '');

-- ------------------------------------------------------------
-- 3、系统参数（对应 18 条规则默认值）
-- ------------------------------------------------------------
INSERT INTO sys_config (config_name, config_key, config_value, config_type, create_by, create_time, remark) VALUES
('小程序下单是否需审核', 'biz.order.needAudit',        'N',     'Y', 'admin', sysdate(), '规则12：默认无需审核'),
('账期到期提醒提前天数', 'biz.credit.remindDays',      '3',     'Y', 'admin', sysdate(), '规则14：到期前3天'),
('导出行数上限',         'biz.export.maxRows',         '50000', 'Y', 'admin', sysdate(), '单次导出上限'),
('预占超时释放小时数',   'biz.sort.lockTimeoutHours',  '24',    'Y', 'admin', sysdate(), '规则3：超时释放锁定');

-- ------------------------------------------------------------
-- 4、库区初始化
-- ------------------------------------------------------------
INSERT INTO biz_warehouse_area (id, code, name, type, status, create_by, create_time, remark) VALUES
(1, 'NORMAL', '常温区', '常温', '0', 'admin', sysdate(), '常温库区'),
(2, 'COLD',   '冷藏区', '冷藏', '0', 'admin', sysdate(), '冷藏库区'),
(3, 'FROZEN', '冷冻区', '冷冻', '0', 'admin', sysdate(), '冷冻库区');

-- ------------------------------------------------------------
-- 5、业务角色（管理员复用 sys_role.id=1 admin，客户为小程序认证体系）
-- ------------------------------------------------------------
INSERT INTO sys_role (role_id, role_name, role_key, role_sort, data_scope, menu_check_strictly, dept_check_strictly, status, del_flag, create_by, create_time, remark) VALUES
(100, '采购员',   'buyer',     10, '1', 1, 1, '0', '0', 'admin', sysdate(), '采购单、到货登记、供应商查看'),
(101, '分拣员',   'sorter',    11, '1', 1, 1, '0', '0', 'admin', sysdate(), '分拣任务、出库确认、扫码盘点'),
(102, '配送员',   'deliverer', 12, '1', 1, 1, '0', '0', 'admin', sysdate(), '配送任务、发货确认、配送备注'),
(103, '业务员',   'salesman',  13, '5', 1, 1, '0', '0', 'admin', sysdate(), '限本人客户；数据隔离由查询层强制 salesman_id'),
(104, '财务/老板', 'finance',   14, '1', 1, 1, '0', '0', 'admin', sysdate(), '报表、欠款台账、对账单、导出');

-- ------------------------------------------------------------
-- 6、业务菜单与按钮权限（component 与 ruoyi-ui3/src/views/biz 一一对应）
-- ------------------------------------------------------------
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) VALUES
(2000, '食材配送', 0,    10, 'biz',        NULL, 1, 0, 'M', '0', '0', NULL, 'shopping',        'admin', sysdate(), '食材配送业务根菜单'),
(2010, '基础资料', 2000, 1,  'base',       NULL, 1, 0, 'M', '0', '0', NULL, 'document',        'admin', sysdate(), ''),
(2011, '供应商管理', 2010, 1, 'supplier',  'biz/base/supplier/index', 1, 0, 'C', '0', '0', 'biz:supplier:list',  'peoples', 'admin', sysdate(), ''),
(2012, '客户档案',   2010, 2, 'customer',  'biz/base/customer/index', 1, 0, 'C', '0', '0', 'biz:customer:list',  'user',    'admin', sysdate(), ''),
(2013, '商品档案',   2010, 3, 'product',   'biz/base/product/index',  1, 0, 'C', '0', '0', 'biz:product:list',   'shopping', 'admin', sysdate(), ''),
(2014, '报价方案',   2010, 4, 'pricePlan', 'biz/base/pricePlan/index',1, 0, 'C', '0', '0', 'biz:pricePlan:list', 'money',   'admin', sysdate(), ''),
(2015, '库区管理',   2010, 5, 'area',      'biz/base/area/index',     1, 0, 'C', '0', '0', 'biz:area:list',      'tree',    'admin', sysdate(), ''),
(2020, '采购管理', 2000, 2,  'purchase',   NULL, 1, 0, 'M', '0', '0', NULL, 'cart',            'admin', sysdate(), ''),
(2021, '采购单管理', 2020, 1, 'order',     'biz/purchase/order/index',   1, 0, 'C', '0', '0', 'biz:purchase:list',  'form',  'admin', sysdate(), ''),
(2022, '到货登记',   2020, 2, 'arrival',   'biz/purchase/arrival/index', 1, 0, 'C', '0', '0', 'biz:arrival:list',   'edit',  'admin', sysdate(), ''),
(2023, '入库单详情', 2020, 3, 'stockIn',   'biz/purchase/stockIn/index', 1, 0, 'C', '0', '0', 'biz:stockIn:list',   'list',  'admin', sysdate(), ''),
(2030, '销售与配送', 2000, 3, 'sales',     NULL, 1, 0, 'M', '0', '0', NULL, 'logistics',       'admin', sysdate(), ''),
(2031, '销售订单',   2030, 1, 'order',     'biz/sales/order/index',    1, 0, 'C', '0', '0', 'biz:sales:order:list',   'form',      'admin', sysdate(), ''),
(2032, '分拣任务',   2030, 2, 'sortTask',  'biz/sales/sortTask/index', 1, 0, 'C', '0', '0', 'biz:sort:list',          'tree-table','admin', sysdate(), ''),
(2033, '发货出库',   2030, 3, 'stockOut',  'biz/sales/stockOut/index', 1, 0, 'C', '0', '0', 'biz:stockOut:list',      'upload',    'admin', sysdate(), ''),
(2034, '收款登记',   2030, 4, 'payment',   'biz/sales/payment/index',  1, 0, 'C', '0', '0', 'biz:payment:list',       'money',     'admin', sysdate(), ''),
(2040, '库存管理', 2000, 4,  'stock',      NULL, 1, 0, 'M', '0', '0', NULL, 'inventory',       'admin', sysdate(), ''),
(2041, '实时库存',   2040, 1, 'inventory', 'biz/stock/inventory/index', 1, 0, 'C', '0', '0', 'biz:inventory:list', 'dashboard', 'admin', sysdate(), ''),
(2042, '库存流水',   2040, 2, 'flow',      'biz/stock/flow/index',      1, 0, 'C', '0', '0', 'biz:flow:list',      'time',      'admin', sysdate(), ''),
(2043, '报损单',     2040, 3, 'stockLoss', 'biz/stock/stockLoss/index', 1, 0, 'C', '0', '0', 'biz:loss:list',      'delete',    'admin', sysdate(), ''),
(2044, '内部调拨',   2040, 4, 'transfer',  'biz/stock/transfer/index',  1, 0, 'C', '0', '0', 'biz:transfer:list',  'swap',      'admin', sysdate(), ''),
(2045, '盘点单',     2040, 5, 'stockCheck','biz/stock/stockCheck/index',1, 0, 'C', '0', '0', 'biz:check:list',     'clipboard', 'admin', sysdate(), ''),
(2050, '报表财务', 2000, 5,  'report',     NULL, 1, 0, 'M', '0', '0', NULL, 'chart',           'admin', sysdate(), ''),
(2051, '采购汇总',   2050, 1, 'purchaseSum','biz/report/purchaseSum/index', 1, 0, 'C', '0', '0', 'biz:report:purchase', 'chart',  'admin', sysdate(), ''),
(2052, '销售汇总',   2050, 2, 'salesSum',  'biz/report/salesSum/index',      1, 0, 'C', '0', '0', 'biz:report:sales',    'chart',  'admin', sysdate(), ''),
(2053, '损耗汇总',   2050, 3, 'lossSum',   'biz/report/lossSum/index',       1, 0, 'C', '0', '0', 'biz:report:loss',     'chart',  'admin', sysdate(), ''),
(2054, '客户欠款台账', 2050, 4, 'debt',    'biz/report/debt/index',          1, 0, 'C', '0', '0', 'biz:report:debt',     'money',  'admin', sysdate(), ''),
(2055, '对账单',     2050, 5, 'statement', 'biz/report/statement/index',     1, 0, 'C', '0', '0', 'biz:statement:list',  'bill',   'admin', sysdate(), ''),
(2060, '单据打印', 2000, 6,  'print',      NULL, 1, 0, 'M', '0', '0', NULL, 'printer',         'admin', sysdate(), ''),
(2061, '打印中心',   2060, 1, 'index',     'biz/print/index/index', 1, 0, 'C', '0', '0', 'biz:print:view', 'printer', 'admin', sysdate(), '');

-- 按钮级权限标识（与《开发设计文档》第7章接口清单一致）
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) VALUES
(2101, '采购单关闭',   2021, 1, '', 1, 0, 'F', '1', '0', 'biz:purchase:close',        '#', 'admin', sysdate(), ''),
(2102, '到货登记新增', 2022, 1, '', 1, 0, 'F', '1', '0', 'biz:arrival:add',           '#', 'admin', sysdate(), ''),
(2103, '销售开单',     2031, 1, '', 1, 0, 'F', '1', '0', 'biz:sales:order:add',       '#', 'admin', sysdate(), ''),
(2104, '销售订单取消', 2031, 2, '', 1, 0, 'F', '1', '0', 'biz:sales:order:cancel',    '#', 'admin', sysdate(), ''),
(2105, '生成分拣任务', 2032, 1, '', 1, 0, 'F', '1', '0', 'biz:sort:add',              '#', 'admin', sysdate(), ''),
(2106, '分拣实出提交', 2032, 2, '', 1, 0, 'F', '1', '0', 'biz:sort:submit',           '#', 'admin', sysdate(), ''),
(2107, '发货确认',     2033, 1, '', 1, 0, 'F', '1', '0', 'biz:stockOut:confirm',      '#', 'admin', sysdate(), ''),
(2108, '收款登记',     2034, 1, '', 1, 0, 'F', '1', '0', 'biz:payment:add',           '#', 'admin', sysdate(), ''),
(2109, '报损新增',     2043, 1, '', 1, 0, 'F', '1', '0', 'biz:loss:add',              '#', 'admin', sysdate(), ''),
(2110, '调拨新增',     2044, 1, '', 1, 0, 'F', '1', '0', 'biz:transfer:add',          '#', 'admin', sysdate(), ''),
(2111, '创建盘点',     2045, 1, '', 1, 0, 'F', '1', '0', 'biz:check:add',             '#', 'admin', sysdate(), ''),
(2112, '生成对账单',   2055, 1, '', 1, 0, 'F', '1', '0', 'biz:statement:add',         '#', 'admin', sysdate(), ''),
(2113, '客户绑定码',   2012, 1, '', 1, 0, 'F', '1', '0', 'biz:customer:bind',         '#', 'admin', sysdate(), ''),
(2114, '批量生成条码', 2013, 1, '', 1, 0, 'F', '1', '0', 'biz:product:barcode',       '#', 'admin', sysdate(), ''),
(2115, '报表导出',     2050, 1, '', 1, 0, 'F', '1', '0', 'biz:report:export',         '#', 'admin', sysdate(), ''),
(2116, '期初库存初始化', 2041, 1, '', 1, 0, 'F', '1', '0', 'biz:inventory:init',       '#', 'admin', sysdate(), '');

-- 管理员拥有全部业务菜单
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, menu_id FROM sys_menu WHERE menu_id BETWEEN 2000 AND 2199;

-- 采购员：基础资料只读 + 采购管理 + 采购/损耗汇总 + 打印
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(100,2000),(100,2010),(100,2011),(100,2013),(100,2015),(100,2020),(100,2021),(100,2022),(100,2023),
(100,2050),(100,2051),(100,2053),(100,2060),(100,2061),(100,2101),(100,2102),(100,2115);

-- 分拣员：商品/库区只读 + 销售订单/分拣/发货 + 库存/盘点
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(101,2000),(101,2010),(101,2013),(101,2015),(101,2030),(101,2031),(101,2032),(101,2033),
(101,2040),(101,2041),(101,2042),(101,2045),(101,2105),(101,2106),(101,2107),(101,2111);

-- 配送员：销售订单/发货出库 + 实时库存
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(102,2000),(102,2030),(102,2031),(102,2033),(102,2040),(102,2041);

-- 业务员：客户/商品/报价 + 销售订单/收款 + 销售报表/欠款/对账 + 打印
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(103,2000),(103,2010),(103,2012),(103,2013),(103,2014),(103,2030),(103,2031),(103,2034),
(103,2050),(103,2052),(103,2054),(103,2055),(103,2060),(103,2061),
(103,2103),(103,2104),(103,2108),(103,2112),(103,2113),(103,2115);

-- 财务/老板：报表财务全量 + 收款 + 对账 + 打印 + 基础资料只读
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(104,2000),(104,2010),(104,2011),(104,2012),(104,2013),(104,2014),(104,2015),
(104,2030),(104,2031),(104,2034),(104,2040),(104,2041),(104,2042),
(104,2050),(104,2051),(104,2052),(104,2053),(104,2054),(104,2055),
(104,2060),(104,2061),(104,2108),(104,2112),(104,2115);

-- ------------------------------------------------------------
-- 7、Quartz 定时任务（阶段 5 / B8 实装后启用）
-- ------------------------------------------------------------
INSERT INTO sys_job (job_name, job_group, invoke_target, cron_expression, misfire_policy, concurrent, status, create_by, create_time, remark) VALUES
('账期到期提醒', 'SYSTEM', 'bizCreditRemindJob.execute()', '0 0 8 * * ?',   '3', '1', '0', 'admin', sysdate(), '扫描3天内到期未结清订单，写入首页待办'),
('库存预警扫描', 'SYSTEM', 'bizStockWarnJob.execute()',    '0 0 8 * * ?',   '3', '1', '0', 'admin', sysdate(), '扫描可用库存低于最低阈值商品'),
('预占超时释放', 'SYSTEM', 'bizLockTimeoutJob.execute()',  '0 */30 * * * ?','3', '1', '0', 'admin', sysdate(), '释放超过24小时的未确认预占');
