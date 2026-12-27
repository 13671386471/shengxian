-- ============================================================
-- 食材配送进销存系统 业务表 DDL（30 张表）
-- 依据：《食材配送进销存系统_开发设计文档.md》第4章
-- MySQL 8.0 / InnoDB / utf8mb4_general_ci
-- 执行顺序：ry_20261117.sql -> quartz.sql -> biz_schema.sql -> biz_init_data.sql
-- ============================================================
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 供应商
CREATE TABLE biz_supplier (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  name VARCHAR(100) NOT NULL COMMENT '供应商名称',
  contact VARCHAR(50) COMMENT '联系人',
  phone VARCHAR(30) COMMENT '联系电话',
  address VARCHAR(200) COMMENT '地址',
  status CHAR(1) NOT NULL DEFAULT '0' COMMENT '状态：0正常 1停用',
  create_by VARCHAR(64) DEFAULT '', create_time DATETIME, update_by VARCHAR(64) DEFAULT '', update_time DATETIME,
  remark VARCHAR(500) COMMENT '备注', del_flag CHAR(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (id), KEY idx_name (name)
) COMMENT='供应商';

-- 客户
CREATE TABLE biz_customer (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  name VARCHAR(100) NOT NULL COMMENT '客户名称',
  level VARCHAR(30) COMMENT '客户等级（字典 biz_customer_level）',
  credit_days INT NOT NULL DEFAULT 0 COMMENT '约定账期天数',
  credit_start_basis VARCHAR(20) NOT NULL DEFAULT 'DELIVER' COMMENT '账期起算基准：DELIVER发货确认日',
  price_plan_id BIGINT COMMENT '指定报价方案ID（优先级最高）',
  salesman_id BIGINT COMMENT '业务员sys_user.id（数据隔离依据）',
  route_id BIGINT COMMENT '配送路线ID（预留）',
  phone VARCHAR(30) COMMENT '联系电话',
  address VARCHAR(200) COMMENT '地址',
  status CHAR(1) NOT NULL DEFAULT '0' COMMENT '状态：0正常 1停用',
  create_by VARCHAR(64) DEFAULT '', create_time DATETIME, update_by VARCHAR(64) DEFAULT '', update_time DATETIME,
  remark VARCHAR(500), del_flag CHAR(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (id), KEY idx_salesman (salesman_id), KEY idx_level (level), KEY idx_name (name)
) COMMENT='客户档案';

-- 客户微信绑定（一个 openid 仅绑定一个客户）
CREATE TABLE biz_customer_wx (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  openid VARCHAR(64) NOT NULL COMMENT '微信openid',
  unionid VARCHAR(64) COMMENT '微信unionid',
  customer_id BIGINT NOT NULL COMMENT '绑定客户ID',
  phone VARCHAR(30) COMMENT '绑定校验手机号',
  bind_code VARCHAR(32) COMMENT '绑定码',
  bind_status CHAR(1) NOT NULL DEFAULT '1' COMMENT '绑定状态：1已绑定 0已解绑',
  bind_time DATETIME COMMENT '绑定时间',
  create_by VARCHAR(64) DEFAULT '', create_time DATETIME, update_by VARCHAR(64) DEFAULT '', update_time DATETIME,
  remark VARCHAR(500), del_flag CHAR(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (id), UNIQUE KEY uk_openid (openid), KEY idx_customer (customer_id), KEY idx_bind_code (bind_code)
) COMMENT='客户微信绑定关系';

-- 商品档案
CREATE TABLE biz_product (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  name VARCHAR(100) NOT NULL COMMENT '商品名称',
  category VARCHAR(30) NOT NULL COMMENT '分类：蔬菜/肉禽/干货/调料',
  spec VARCHAR(80) COMMENT '规格',
  base_unit VARCHAR(20) NOT NULL COMMENT '基本单位（库存单位，如斤/kg）',
  aux_unit VARCHAR(20) COMMENT '辅助单位（如筐/件）',
  convert_rate DECIMAL(12,3) NOT NULL DEFAULT 1.000 COMMENT '1辅助单位=多少基本单位（固定）',
  barcode VARCHAR(64) COMMENT '条码/二维码',
  pinyin_code VARCHAR(100) COMMENT '拼音码/助记码（扫码兜底检索）',
  default_supplier_id BIGINT COMMENT '默认供应商ID',
  storage_temp VARCHAR(20) COMMENT '储存温层：常温/冷藏/冷冻',
  is_weigh CHAR(1) NOT NULL DEFAULT '1' COMMENT '是否称重商品：Y是 N否',
  min_stock DECIMAL(12,3) NOT NULL DEFAULT 0.000 COMMENT '最低库存阈值（基本单位）',
  image_url VARCHAR(300) COMMENT '商品图片',
  status CHAR(1) NOT NULL DEFAULT '0' COMMENT '状态：0正常 1停用',
  create_by VARCHAR(64) DEFAULT '', create_time DATETIME, update_by VARCHAR(64) DEFAULT '', update_time DATETIME,
  remark VARCHAR(500), del_flag CHAR(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (id), UNIQUE KEY uk_barcode (barcode), KEY idx_category (category), KEY idx_name (name), KEY idx_pinyin (pinyin_code)
) COMMENT='商品档案';

-- 报价方案头
CREATE TABLE biz_price_plan (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  name VARCHAR(100) NOT NULL COMMENT '方案名称',
  target_type VARCHAR(20) NOT NULL COMMENT '适用类型：CUSTOMER指定客户 / LEVEL客户等级 / DEFAULT默认',
  target_id VARCHAR(64) DEFAULT '0' COMMENT '客户ID或等级字典值（DEFAULT时为0）',
  effective_time DATETIME NOT NULL COMMENT '生效时间',
  expire_time DATETIME COMMENT '失效时间（空表示长期）',
  status CHAR(1) NOT NULL DEFAULT '0' COMMENT '状态：0启用 1停用',
  create_by VARCHAR(64) DEFAULT '', create_time DATETIME, update_by VARCHAR(64) DEFAULT '', update_time DATETIME,
  remark VARCHAR(500), del_flag CHAR(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (id), KEY idx_target (target_type, target_id), KEY idx_time (effective_time, expire_time)
) COMMENT='报价方案';

-- 报价方案明细
CREATE TABLE biz_price_item (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  plan_id BIGINT NOT NULL COMMENT '报价方案ID',
  product_id BIGINT NOT NULL COMMENT '商品ID',
  sale_price DECIMAL(12,2) NOT NULL COMMENT '销售单价',
  create_by VARCHAR(64) DEFAULT '', create_time DATETIME, update_by VARCHAR(64) DEFAULT '', update_time DATETIME,
  remark VARCHAR(500), del_flag CHAR(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (id), UNIQUE KEY uk_plan_product (plan_id, product_id), KEY idx_product (product_id)
) COMMENT='报价方案明细';

-- 库区
CREATE TABLE biz_warehouse_area (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  code VARCHAR(30) NOT NULL COMMENT '库区编码',
  name VARCHAR(100) NOT NULL COMMENT '库区名称（常温/冷藏/冷冻）',
  type VARCHAR(20) COMMENT '温层类型',
  status CHAR(1) NOT NULL DEFAULT '0',
  frozen CHAR(1) NOT NULL DEFAULT 'N' COMMENT '盘点冻结 Y/N',
  create_by VARCHAR(64) DEFAULT '', create_time DATETIME, update_by VARCHAR(64) DEFAULT '', update_time DATETIME,
  remark VARCHAR(500), del_flag CHAR(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (id), UNIQUE KEY uk_code (code)
) COMMENT='库区';

-- 配送路线（预留，一期不启用）
CREATE TABLE biz_delivery_route (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  name VARCHAR(100) NOT NULL COMMENT '路线名称',
  sort_no INT DEFAULT 0,
  create_by VARCHAR(64) DEFAULT '', create_time DATETIME, update_by VARCHAR(64) DEFAULT '', update_time DATETIME,
  remark VARCHAR(500), del_flag CHAR(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (id)
) COMMENT='配送路线（预留）';

-- 采购单
CREATE TABLE biz_purchase_order (
  id BIGINT NOT NULL AUTO_INCREMENT,
  order_no VARCHAR(32) NOT NULL COMMENT '采购单号 CGyyyyMMddxxxxxx',
  supplier_id BIGINT NOT NULL COMMENT '供应商ID',
  purchaser_id BIGINT COMMENT '采购人sys_user.id',
  order_time DATETIME NOT NULL COMMENT '下单时间',
  status VARCHAR(20) NOT NULL DEFAULT 'WAIT_ARRIVAL' COMMENT '状态枚举见5.1',
  close_reason VARCHAR(200) COMMENT '人工关闭原因',
  total_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '采购总金额（快照汇总）',
  create_by VARCHAR(64) DEFAULT '', create_time DATETIME, update_by VARCHAR(64) DEFAULT '', update_time DATETIME,
  remark VARCHAR(500), del_flag CHAR(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (id), UNIQUE KEY uk_order_no (order_no), KEY idx_supplier (supplier_id), KEY idx_order_time (order_time), KEY idx_status (status)
) COMMENT='采购单';

-- 采购明细（单价与单位快照，arrived_qty 为累计到货的基本单位数量）
CREATE TABLE biz_purchase_item (
  id BIGINT NOT NULL AUTO_INCREMENT,
  purchase_id BIGINT NOT NULL COMMENT '采购单ID',
  product_id BIGINT NOT NULL COMMENT '商品ID',
  spec VARCHAR(80) COMMENT '规格快照',
  unit VARCHAR(20) NOT NULL COMMENT '采购录入单位快照',
  convert_rate DECIMAL(12,3) NOT NULL DEFAULT 1.000 COMMENT '换算率快照',
  order_qty DECIMAL(12,3) NOT NULL COMMENT '采购数量（录入单位）',
  order_base_qty DECIMAL(12,3) NOT NULL COMMENT '采购数量（基本单位）=order_qty*convert_rate',
  arrived_base_qty DECIMAL(12,3) NOT NULL DEFAULT 0.000 COMMENT '累计到货数量（基本单位，含损耗与拒收）',
  in_base_qty DECIMAL(12,3) NOT NULL DEFAULT 0.000 COMMENT '累计实际入库数量（基本单位）',
  purchase_price DECIMAL(12,2) NOT NULL COMMENT '采购单价快照（按录入单位）',
  amount DECIMAL(12,2) NOT NULL COMMENT '金额=order_qty*purchase_price',
  create_by VARCHAR(64) DEFAULT '', create_time DATETIME, update_by VARCHAR(64) DEFAULT '', update_time DATETIME,
  remark VARCHAR(500), del_flag CHAR(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (id), KEY idx_purchase (purchase_id), KEY idx_product (product_id)
) COMMENT='采购明细';

-- 到货登记（提交后不可改删）
CREATE TABLE biz_arrival_record (
  id BIGINT NOT NULL AUTO_INCREMENT,
  arrival_no VARCHAR(32) NOT NULL COMMENT '到货单号 DH',
  purchase_id BIGINT NOT NULL COMMENT '采购单ID',
  purchase_item_id BIGINT NOT NULL COMMENT '采购明细ID',
  product_id BIGINT NOT NULL COMMENT '商品ID',
  area_id BIGINT NOT NULL COMMENT '入库库区ID',
  arrival_qty DECIMAL(12,3) NOT NULL COMMENT '到货数量（基本单位）',
  loss_qty DECIMAL(12,3) NOT NULL DEFAULT 0.000 COMMENT '损耗数量（基本单位）',
  loss_reason VARCHAR(100) COMMENT '损耗原因',
  loss_bearer VARCHAR(20) COMMENT '损耗承担方：COST采购成本 / SUPPLIER供应商',
  quality_result VARCHAR(20) NOT NULL COMMENT '合格/不合格/让步接收/拒收',
  reject_qty DECIMAL(12,3) NOT NULL DEFAULT 0.000 COMMENT '拒收数量（基本单位）',
  reject_reason VARCHAR(200) COMMENT '拒收原因',
  in_qty DECIMAL(12,3) NOT NULL COMMENT '实际入库=到货-损耗-拒收',
  settle_qty DECIMAL(12,3) NOT NULL COMMENT '可结算数量=实际入库',
  unit_cost DECIMAL(12,4) NOT NULL COMMENT '入库单位成本（按录入单位单价/换算率）',
  arrival_time DATETIME NOT NULL COMMENT '到货时间',
  arrived_by BIGINT COMMENT '到货人',
  stock_in_id BIGINT COMMENT '生成的入库单ID',
  create_by VARCHAR(64) DEFAULT '', create_time DATETIME, update_by VARCHAR(64) DEFAULT '', update_time DATETIME,
  remark VARCHAR(500), del_flag CHAR(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (id), UNIQUE KEY uk_arrival_no (arrival_no), KEY idx_purchase_item (purchase_item_id),
  KEY idx_arrival_time (arrival_time), KEY idx_product (product_id)
) COMMENT='到货登记（不可改删）';

-- 入库单头
CREATE TABLE biz_stock_in (
  id BIGINT NOT NULL AUTO_INCREMENT,
  stock_in_no VARCHAR(32) NOT NULL COMMENT '入库单号 RK',
  arrival_id BIGINT NOT NULL COMMENT '关联到货登记ID',
  purchase_id BIGINT NOT NULL COMMENT '采购单ID',
  supplier_id BIGINT NOT NULL COMMENT '供应商ID',
  in_time DATETIME NOT NULL COMMENT '入库时间',
  operator_id BIGINT COMMENT '操作人',
  create_by VARCHAR(64) DEFAULT '', create_time DATETIME, update_by VARCHAR(64) DEFAULT '', update_time DATETIME,
  remark VARCHAR(500), del_flag CHAR(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (id), UNIQUE KEY uk_stock_in_no (stock_in_no), KEY idx_arrival (arrival_id), KEY idx_in_time (in_time)
) COMMENT='入库单';

-- 入库单明细
CREATE TABLE biz_stock_in_item (
  id BIGINT NOT NULL AUTO_INCREMENT,
  stock_in_id BIGINT NOT NULL,
  arrival_record_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  area_id BIGINT NOT NULL,
  in_qty DECIMAL(12,3) NOT NULL COMMENT '入库数量（基本单位）',
  unit_cost DECIMAL(12,4) NOT NULL COMMENT '单位成本（基本单位）',
  amount DECIMAL(12,2) NOT NULL COMMENT '入库金额',
  create_by VARCHAR(64) DEFAULT '', create_time DATETIME, update_by VARCHAR(64) DEFAULT '', update_time DATETIME,
  remark VARCHAR(500), del_flag CHAR(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (id), KEY idx_stock_in (stock_in_id), KEY idx_product (product_id)
) COMMENT='入库单明细';

-- 销售订单（仅存应收，实收/欠款派生）
CREATE TABLE biz_sales_order (
  id BIGINT NOT NULL AUTO_INCREMENT,
  order_no VARCHAR(32) NOT NULL COMMENT '销售订单号 XS',
  customer_id BIGINT NOT NULL COMMENT '客户ID',
  salesman_id BIGINT COMMENT '开单业务员（冗余便于统计与隔离）',
  source VARCHAR(20) NOT NULL COMMENT 'MINI小程序 / PC后台',
  order_date DATE NOT NULL COMMENT '下单日期',
  delivery_date DATE COMMENT '约定配送日期（分拣汇总用）',
  status VARCHAR(20) NOT NULL DEFAULT 'WAIT_SORT' COMMENT '状态枚举见5.2',
  discount_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '优惠金额',
  receivable_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '应收金额（发货确认时按实出重算）',
  settlement_status VARCHAR(20) NOT NULL DEFAULT 'UNPAID' COMMENT 'UNPAID/PARTIAL/PAID，由收款派生',
  delivery_user_id BIGINT COMMENT '配送员',
  deliver_time DATETIME COMMENT '发货确认/出库时间（账期起算依据）',
  delivery_remark VARCHAR(300) COMMENT '配送备注',
  cancel_reason VARCHAR(200) COMMENT '取消原因',
  create_by VARCHAR(64) DEFAULT '', create_time DATETIME, update_by VARCHAR(64) DEFAULT '', update_time DATETIME,
  remark VARCHAR(500), del_flag CHAR(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (id), UNIQUE KEY uk_order_no (order_no), KEY idx_customer (customer_id),
  KEY idx_salesman (salesman_id), KEY idx_order_date (order_date), KEY idx_deliver_time (deliver_time), KEY idx_status (status)
) COMMENT='销售订单';

-- 销售订单明细
CREATE TABLE biz_sales_item (
  id BIGINT NOT NULL AUTO_INCREMENT,
  sales_id BIGINT NOT NULL COMMENT '销售订单ID',
  product_id BIGINT NOT NULL COMMENT '商品ID',
  spec VARCHAR(80) COMMENT '规格快照',
  unit VARCHAR(20) NOT NULL COMMENT '下单单位快照',
  convert_rate DECIMAL(12,3) NOT NULL DEFAULT 1.000 COMMENT '换算率快照',
  order_qty DECIMAL(12,3) NOT NULL COMMENT '下单数量（录入单位）',
  order_base_qty DECIMAL(12,3) NOT NULL COMMENT '下单数量（基本单位）',
  actual_qty DECIMAL(12,3) DEFAULT NULL COMMENT '实出数量（录入单位，分拣时录入）',
  actual_base_qty DECIMAL(12,3) DEFAULT NULL COMMENT '实出数量（基本单位，发货扣库存依据）',
  sale_price DECIMAL(12,2) NOT NULL COMMENT '销售单价快照（录入单位，可人工改）',
  line_amount DECIMAL(12,2) NOT NULL COMMENT '行应收=实出数量*单价（发货时重算）',
  locked_qty DECIMAL(12,3) NOT NULL DEFAULT 0.000 COMMENT '当前锁定基本单位数量',
  lock_area_id BIGINT COMMENT '预占库区ID',
  create_by VARCHAR(64) DEFAULT '', create_time DATETIME, update_by VARCHAR(64) DEFAULT '', update_time DATETIME,
  remark VARCHAR(500), del_flag CHAR(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (id), KEY idx_sales (sales_id), KEY idx_product (product_id)
) COMMENT='销售订单明细';

-- 分拣任务头（按 订单+配送日期+配送员 汇总）
CREATE TABLE biz_sort_task (
  id BIGINT NOT NULL AUTO_INCREMENT,
  task_no VARCHAR(32) NOT NULL COMMENT '分拣单号 FJ',
  sort_date DATE NOT NULL COMMENT '配送日期',
  sort_user_id BIGINT COMMENT '分拣员',
  delivery_user_id BIGINT COMMENT '配送员',
  status VARCHAR(20) NOT NULL DEFAULT 'CREATED' COMMENT 'CREATED/SORTING/DONE/CANCELLED',
  sort_time DATETIME COMMENT '分拣完成时间',
  create_by VARCHAR(64) DEFAULT '', create_time DATETIME, update_by VARCHAR(64) DEFAULT '', update_time DATETIME,
  remark VARCHAR(500), del_flag CHAR(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (id), UNIQUE KEY uk_task_no (task_no), KEY idx_sort_date (sort_date), KEY idx_user (sort_user_id)
) COMMENT='分拣任务';

-- 分拣任务明细（含称重差异留痕）
CREATE TABLE biz_sort_task_item (
  id BIGINT NOT NULL AUTO_INCREMENT,
  task_id BIGINT NOT NULL,
  sales_id BIGINT NOT NULL COMMENT '销售订单ID',
  sales_item_id BIGINT NOT NULL COMMENT '订单明细ID',
  area_id BIGINT NOT NULL COMMENT '出库/预占库区ID',
  order_base_qty DECIMAL(12,3) NOT NULL COMMENT '理论数量（基本单位）',
  actual_base_qty DECIMAL(12,3) NOT NULL COMMENT '实出数量（基本单位）',
  diff_base_qty DECIMAL(12,3) NOT NULL COMMENT '称重差异=实出-理论',
  create_by VARCHAR(64) DEFAULT '', create_time DATETIME, update_by VARCHAR(64) DEFAULT '', update_time DATETIME,
  remark VARCHAR(500), del_flag CHAR(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (id), KEY idx_task (task_id), KEY idx_sales_item (sales_item_id)
) COMMENT='分拣任务明细';

-- 销售出库单头
CREATE TABLE biz_stock_out (
  id BIGINT NOT NULL AUTO_INCREMENT,
  stock_out_no VARCHAR(32) NOT NULL COMMENT '出库单号 CK',
  sales_id BIGINT NOT NULL COMMENT '销售订单ID',
  customer_id BIGINT NOT NULL,
  out_time DATETIME NOT NULL COMMENT '发货出库确认时间',
  operator_id BIGINT COMMENT '操作人',
  total_amount DECIMAL(12,2) NOT NULL COMMENT '本次出库应收金额',
  create_by VARCHAR(64) DEFAULT '', create_time DATETIME, update_by VARCHAR(64) DEFAULT '', update_time DATETIME,
  remark VARCHAR(500), del_flag CHAR(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (id), UNIQUE KEY uk_out_no (stock_out_no), KEY idx_sales (sales_id), KEY idx_out_time (out_time)
) COMMENT='销售出库单';

-- 销售出库单明细（含成本结转）
CREATE TABLE biz_stock_out_item (
  id BIGINT NOT NULL AUTO_INCREMENT,
  stock_out_id BIGINT NOT NULL,
  sales_item_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  area_id BIGINT NOT NULL,
  out_qty DECIMAL(12,3) NOT NULL COMMENT '出库数量（基本单位）',
  unit_cost DECIMAL(12,4) NOT NULL COMMENT '移动加权平均成本（出库时点）',
  cost_amount DECIMAL(12,2) NOT NULL COMMENT '结转成本金额',
  sale_price DECIMAL(12,2) NOT NULL COMMENT '销售单价快照（录入单位）',
  line_amount DECIMAL(12,2) NOT NULL COMMENT '行应收金额',
  create_by VARCHAR(64) DEFAULT '', create_time DATETIME, update_by VARCHAR(64) DEFAULT '', update_time DATETIME,
  remark VARCHAR(500), del_flag CHAR(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (id), KEY idx_stock_out (stock_out_id), KEY idx_product (product_id)
) COMMENT='销售出库单明细';

-- 收款记录（欠款唯一来源，不可删改）
CREATE TABLE biz_payment_record (
  id BIGINT NOT NULL AUTO_INCREMENT,
  payment_no VARCHAR(32) NOT NULL COMMENT '收款单号 SK',
  request_no VARCHAR(64) NOT NULL COMMENT '幂等请求号',
  customer_id BIGINT NOT NULL,
  sales_id BIGINT NOT NULL COMMENT '核销订单ID',
  amount DECIMAL(12,2) NOT NULL COMMENT '收款金额',
  pay_method VARCHAR(20) COMMENT '现金/转账/微信线下',
  pay_time DATETIME NOT NULL COMMENT '收款时间',
  operator_id BIGINT COMMENT '登记人',
  create_by VARCHAR(64) DEFAULT '', create_time DATETIME, update_by VARCHAR(64) DEFAULT '', update_time DATETIME,
  remark VARCHAR(500), del_flag CHAR(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (id), UNIQUE KEY uk_payment_no (payment_no), UNIQUE KEY uk_request_no (request_no),
  KEY idx_customer (customer_id), KEY idx_sales (sales_id), KEY idx_pay_time (pay_time)
) COMMENT='收款记录（不可删改）';

-- 实时库存（只落 qty / lock_qty / avg_cost；可用量、在途量查询时计算）
CREATE TABLE biz_inventory (
  id BIGINT NOT NULL AUTO_INCREMENT,
  product_id BIGINT NOT NULL,
  area_id BIGINT NOT NULL,
  batch_no VARCHAR(32) NOT NULL DEFAULT 'DEFAULT' COMMENT '批次预留',
  qty DECIMAL(12,3) NOT NULL DEFAULT 0.000 COMMENT '实物库存（基本单位）',
  lock_qty DECIMAL(12,3) NOT NULL DEFAULT 0.000 COMMENT '锁定/预占量（基本单位）',
  avg_cost DECIMAL(12,4) NOT NULL DEFAULT 0.0000 COMMENT '移动加权平均成本（基本单位）',
  version INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本',
  create_by VARCHAR(64) DEFAULT '', create_time DATETIME, update_by VARCHAR(64) DEFAULT '', update_time DATETIME,
  remark VARCHAR(500), del_flag CHAR(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (id), UNIQUE KEY uk_product_area_batch (product_id, area_id, batch_no), KEY idx_area (area_id)
) COMMENT='实时库存';

-- 库存流水（append-only）
CREATE TABLE biz_inventory_flow (
  id BIGINT NOT NULL AUTO_INCREMENT,
  biz_type VARCHAR(30) NOT NULL COMMENT 'STOCK_IN/STOCK_OUT/LOSS/TRANSFER_OUT/TRANSFER_IN/CHECK_GAIN/CHECK_LOSS/LOCK/UNLOCK',
  biz_no VARCHAR(32) NOT NULL COMMENT '关联单号',
  product_id BIGINT NOT NULL,
  area_id BIGINT NOT NULL,
  batch_no VARCHAR(32) NOT NULL DEFAULT 'DEFAULT',
  before_qty DECIMAL(12,3) NOT NULL COMMENT '变动前实物库存',
  change_qty DECIMAL(12,3) NOT NULL COMMENT '变动量（可正可负）',
  after_qty DECIMAL(12,3) NOT NULL COMMENT '变动后实物库存',
  lock_change DECIMAL(12,3) NOT NULL DEFAULT 0.000 COMMENT '锁定量变动（可正可负）',
  unit_cost DECIMAL(12,4) COMMENT '本次成本单价',
  amount DECIMAL(12,2) COMMENT '本次金额',
  operator_id BIGINT,
  create_time DATETIME NOT NULL,
  PRIMARY KEY (id), KEY idx_time (create_time), KEY idx_product_area_time (product_id, area_id, create_time), KEY idx_biz_no (biz_no)
) COMMENT='库存流水（只增不改）';

-- 报损单
CREATE TABLE biz_stock_loss (
  id BIGINT NOT NULL AUTO_INCREMENT,
  loss_no VARCHAR(32) NOT NULL COMMENT '报损单号 BS',
  product_id BIGINT NOT NULL,
  area_id BIGINT NOT NULL,
  loss_qty DECIMAL(12,3) NOT NULL COMMENT '报损数量（基本单位）',
  loss_reason VARCHAR(100) NOT NULL COMMENT '报损原因',
  loss_stage VARCHAR(20) NOT NULL DEFAULT 'STOCK_LOSS' COMMENT 'ARRIVAL_LOSS到货损耗 / STOCK_LOSS库存报损',
  operator_id BIGINT,
  create_by VARCHAR(64) DEFAULT '', create_time DATETIME, update_by VARCHAR(64) DEFAULT '', update_time DATETIME,
  remark VARCHAR(500), del_flag CHAR(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (id), UNIQUE KEY uk_loss_no (loss_no), KEY idx_create_time (create_time), KEY idx_product (product_id)
) COMMENT='报损单';

-- 内部调拨单
CREATE TABLE biz_transfer (
  id BIGINT NOT NULL AUTO_INCREMENT,
  transfer_no VARCHAR(32) NOT NULL COMMENT '调拨单号 DB',
  product_id BIGINT NOT NULL,
  from_area_id BIGINT NOT NULL COMMENT '调出库区',
  to_area_id BIGINT NOT NULL COMMENT '调入库区',
  qty DECIMAL(12,3) NOT NULL COMMENT '调拨数量（基本单位）',
  status VARCHAR(20) NOT NULL DEFAULT 'DONE' COMMENT 'DONE/CANCELLED',
  operator_id BIGINT,
  create_by VARCHAR(64) DEFAULT '', create_time DATETIME, update_by VARCHAR(64) DEFAULT '', update_time DATETIME,
  remark VARCHAR(500), del_flag CHAR(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (id), UNIQUE KEY uk_transfer_no (transfer_no), KEY idx_product (product_id)
) COMMENT='内部调拨单';

-- 盘点单（复盘另建单，parent_check_id 指向原单）
CREATE TABLE biz_stock_check (
  id BIGINT NOT NULL AUTO_INCREMENT,
  check_no VARCHAR(32) NOT NULL COMMENT '盘点单号 PD',
  parent_check_id BIGINT COMMENT '复盘指向原盘点单ID',
  is_recheck CHAR(1) NOT NULL DEFAULT 'N' COMMENT '是否复盘：Y/N',
  status VARCHAR(20) NOT NULL DEFAULT 'CHECKING' COMMENT 'CHECKING/DONE/CANCELLED',
  check_user_id BIGINT COMMENT '盘点人',
  submit_time DATETIME COMMENT '提交时间',
  create_by VARCHAR(64) DEFAULT '', create_time DATETIME, update_by VARCHAR(64) DEFAULT '', update_time DATETIME,
  remark VARCHAR(500), del_flag CHAR(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (id), UNIQUE KEY uk_check_no (check_no), KEY idx_status (status), KEY idx_parent (parent_check_id)
) COMMENT='盘点单';

-- 盘点明细
CREATE TABLE biz_stock_check_item (
  id BIGINT NOT NULL AUTO_INCREMENT,
  check_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  area_id BIGINT NOT NULL,
  book_qty DECIMAL(12,3) NOT NULL COMMENT '账面数量（创建时快照）',
  actual_qty DECIMAL(12,3) NOT NULL DEFAULT 0.000 COMMENT '实盘数量',
  gain_qty DECIMAL(12,3) NOT NULL DEFAULT 0.000 COMMENT '盘盈=max(实盘-账面,0)',
  loss_qty DECIMAL(12,3) NOT NULL DEFAULT 0.000 COMMENT '盘亏=max(账面-实盘,0)',
  create_by VARCHAR(64) DEFAULT '', create_time DATETIME, update_by VARCHAR(64) DEFAULT '', update_time DATETIME,
  remark VARCHAR(500), del_flag CHAR(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (id), KEY idx_check (check_id), KEY idx_product_area (product_id, area_id)
) COMMENT='盘点明细';

-- 对账单（按客户+自然月生成）
CREATE TABLE biz_statement (
  id BIGINT NOT NULL AUTO_INCREMENT,
  statement_no VARCHAR(32) NOT NULL COMMENT '对账单号 DZ',
  customer_id BIGINT NOT NULL,
  period VARCHAR(7) NOT NULL COMMENT '账期 yyyy-MM',
  begin_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '期初欠款',
  occurred_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '本期发生（应收）',
  received_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '本期收款',
  end_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '期末欠款=期初+发生-收款',
  sales_order_count INT NOT NULL DEFAULT 0 COMMENT '本期订单数',
  create_by VARCHAR(64) DEFAULT '', create_time DATETIME, update_by VARCHAR(64) DEFAULT '', update_time DATETIME,
  remark VARCHAR(500), del_flag CHAR(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (id), UNIQUE KEY uk_customer_period (customer_id, period), UNIQUE KEY uk_statement_no (statement_no)
) COMMENT='对账单';

-- 对账单明细关联（订单维度）
CREATE TABLE biz_statement_item (
  id BIGINT NOT NULL AUTO_INCREMENT,
  statement_id BIGINT NOT NULL,
  sales_id BIGINT NOT NULL COMMENT '销售订单ID',
  order_no VARCHAR(32) NOT NULL,
  deliver_time DATETIME,
  receivable_amount DECIMAL(12,2) NOT NULL,
  received_amount DECIMAL(12,2) NOT NULL,
  unpaid_amount DECIMAL(12,2) NOT NULL,
  create_time DATETIME,
  PRIMARY KEY (id), KEY idx_statement (statement_id), KEY idx_sales (sales_id)
) COMMENT='对账单明细';

-- 幂等请求记录
CREATE TABLE biz_idempotent (
  id BIGINT NOT NULL AUTO_INCREMENT,
  request_no VARCHAR(64) NOT NULL COMMENT '前端生成的幂等请求号',
  biz_type VARCHAR(30) NOT NULL COMMENT 'DELIVER/PAYMENT/ARRIVAL/CHECK/SCAN_CHECK',
  biz_no VARCHAR(32) COMMENT '生成的业务单号',
  create_time DATETIME NOT NULL,
  PRIMARY KEY (id), UNIQUE KEY uk_request_no (request_no), KEY idx_create_time (create_time)
) COMMENT='幂等请求记录（只增不改，异常时删除）';

-- 业务操作日志（可选，补充 RuoYi 操作日志）
CREATE TABLE biz_operation_log (
  id BIGINT NOT NULL AUTO_INCREMENT,
  operator_id BIGINT,
  biz_type VARCHAR(30) NOT NULL,
  biz_no VARCHAR(32) NOT NULL,
  action VARCHAR(50) NOT NULL COMMENT '动作：CREATE/SUBMIT/CONFIRM/CANCEL/RECHECK',
  detail VARCHAR(1000),
  create_time DATETIME NOT NULL,
  PRIMARY KEY (id), KEY idx_biz_no (biz_no), KEY idx_create_time (create_time)
) COMMENT='业务操作日志';

SET FOREIGN_KEY_CHECKS = 1;
