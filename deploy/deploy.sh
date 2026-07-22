#!/bin/bash
set -e

REGISTRY="crpi-vxvo64vbad23ro12.cn-hangzhou.personal.cr.aliyuncs.com"
NAMESPACE="tiaoopi"
DEPLOY_DIR="/home/admin/i-ai-code-helper/deploy"
SKIP_PULL=${1:-false}

echo "========================================="
echo "  i-ai-code-helper 一键部署"
echo "========================================="

#创建目录
mkdir -p "$DEPLOY_DIR"

cd "$DEPLOY_DIR"


if [ "$SKIP_PULL" != "skip" ]; then
    echo "[1/4] 登录阿里云容器镜像服务..."
    docker login --username=afei1759 crpi-vxvo64vbad23ro12.cn-hangzhou.personal.cr.aliyuncs.com

    echo "[2/4] 拉取最新镜像..."
    docker pull crpi-vxvo64vbad23ro12.cn-hangzhou.personal.cr.aliyuncs.com/tiaoopi/i-ai-code-helper:latest
    docker pull crpi-vxvo64vbad23ro12.cn-hangzhou.personal.cr.aliyuncs.com/tiaoopi/i-ai-code-helper-front:latest

else
    echo "[1/4] 跳过登录阿里云容器镜像服务"
    echo "[2/4] 跳过拉取镜像"
fi


echo "[3/4] 停止旧容器..."
docker compose down 2>/dev/null || true

echo "[4/4] 启动服务..."
docker compose up -d

echo ""
echo "========================================="
echo "  部署完成！"
echo "  访问地址: http://39.105.113.22:9001"
echo "========================================="