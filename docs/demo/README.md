# 产品功能演示

| 文件 | 说明 |
|---|---|
| `产品功能演示.mp4` | 讲解视频，1600×900 / H.264 + AAC，时长 10:34，中文语音解说 + 逐帧字幕 |
| `产品功能演示.html` | 可交互浏览版（离线单文件），左右方向键或空格翻页，`?play=1` 自动轮播 |
| `产品功能演示讲解词.md` | 57 帧逐帧讲解词与功能要点，与视频画面一一对应 |
| `tools/` | 复现脚本：页面字段提取 → 帧数据 → 演示 HTML → 截图/TTS/合成 |

## 覆盖范围

按真实菜单顺序编排 57 帧：PC 管理后台 25 页（含登录、工作台待办与 23 个业务页面）、uni-app 小程序 15 页（客户端 8 页 + 员工端 7 页），另有 10 个章节页、5 张核心机制汇总卡、片头片尾。

- PC：基础资料与报价 5 页、采购到货入库 3 页、销售与配送 4 页、库存管理 5 页、报表财务 5 页、打印中心 1 页。
- 小程序：登录入口、客户绑定、商品下单、购物车、我的订单、订单详情、欠款与对账、对账单明细；员工登录、到货登记、分拣任务、配送与发货、配送备注、扫码盘点、个人中心。
- 横向能力：幂等与单号、库存唯一入口、权限与数据隔离、D-01~D-03 恒等式、Quartz 提醒、导出与打印、自检与交付。

## 复现方式（macOS）

```bash
cd <工程根>
python3 docs/demo/tools/extract_pages.py     # 扫描 .vue 提取真实列名/按钮 → /tmp/pages_meta.json
python3 docs/demo/tools/demo_data.py         # 生成 57 帧数据
python3 docs/demo/tools/gen_slides.py        # 生成演示 HTML 与讲解词
python3 docs/demo/tools/make_video.py        # Chrome 无头截图 + say 中文语音 + ffmpeg 合成
```

依赖：Google Chrome（无头截图）、macOS `say -v Ting-Ting` 中文语音、`afconvert`、ffmpeg（可用 `pip install imageio-ffmpeg` 获取二进制）。每帧显示时长 = 该帧语音时长 + 0.55 秒静音，保证音画同步。
