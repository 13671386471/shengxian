#!/bin/zsh
# 食材配送进销存系统 本地开发一键脚本
# 用法：source dev-env.sh        -> 仅设置 JAVA_HOME / 路径
#       dev-env.sh deps         -> 安装前端与小程序依赖
#       dev-env.sh build        -> 编译后端 + 构建 PC 前端
#       dev-env.sh backend      -> 启动后端（8080）
#       dev-env.sh ui           -> 启动 PC 前端（Vite）
#       dev-env.sh mini         -> 构建小程序（dist/dev/mp-weixin）
#       dev-env.sh check        -> 检查三端探针与数据库/Redis

export JAVA_HOME="$HOME/opt/jdk-17/Contents/Home"
export PATH="$JAVA_HOME/bin:$PATH"
export MYSQL_HOME="$HOME/opt/mysql-8.0.28"
export REDIS_HOME="$HOME/opt/redis-7.4.7"

ROOT="$(cd "$(dirname "$0")" && pwd)"

case "${1:-env}" in
  env)
    echo "JAVA_HOME=$JAVA_HOME"
    java -version 2>&1 | head -1
    ;;
  deps)
    (cd "$ROOT/ruoyi-ui3" && npm install --no-audit --no-fund) || exit 1
    (cd "$ROOT/ruoyi-mini" && npm install --no-audit --no-fund) || exit 1
    echo "DEPS_OK"
    ;;
  build)
    (cd "$ROOT/ruoyi-fresh" && mvn clean package -DskipTests) || exit 1
    (cd "$ROOT/ruoyi-ui3" && npm run build:prod) || exit 1
    echo "BUILD_OK"
    ;;
  backend)
    mkdir -p "$HOME/opt/ruoyi/logs"
    exec java -DLOG_PATH="$HOME/opt/ruoyi/logs" -jar "$ROOT/ruoyi-fresh/ruoyi-admin/target/ruoyi-admin.jar"
    ;;
  ui)
    (cd "$ROOT/ruoyi-ui3" && exec npm run dev)
    ;;
  mini)
    (cd "$ROOT/ruoyi-mini" && exec npm run dev:mp-weixin)
    ;;
  check)
    echo "=== Java ==="; java -version 2>&1 | head -1
    echo "=== Node ==="; node -v
    echo "=== MySQL ==="; mysql -u root -p123456 -N -e "SELECT VERSION(), COUNT(*) FROM information_schema.tables WHERE table_schema='ruoyi_fresh'"
    echo "=== Redis ==="; redis-cli ping
    echo "=== 后端探针 ==="
    curl -s -o /dev/null -w "PC   /api/pc/biz/health        -> %{http_code}\n" http://localhost:8080/api/pc/biz/health
    curl -s -o /dev/null -w "Mini /api/mini/customer/health -> %{http_code}\n" http://localhost:8080/api/mini/customer/health
    curl -s -o /dev/null -w "Mini /api/mini/staff/health    -> %{http_code}\n" http://localhost:8080/api/mini/staff/health
    ;;
  *)
    echo "未知参数: $1"
    exit 1
    ;;
esac
