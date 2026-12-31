# EC2에서 실행: 새 이미지를 받아 컨테이너를 교체
# 표준 출력(echo)은 GitHub Actions에 공개되고, 오류 출력(>&2)은 AWS 콘솔에서만 볼 수 있음
# IMAGE, CONTAINER, PORT, SECRET_NAME, AWS_REGION 값은 deploy.sh가 앞에 붙여 줌
set -eu

if ! command -v docker >/dev/null; then
  echo "Docker가 설치되어 있지 않습니다. ec2-user-data.sh로 서버를 만들었는지 확인하세요."
  exit 1
fi

aws ecr get-login-password --region "$AWS_REGION" |
  docker login --username AWS --password-stdin "${IMAGE%%/*}" 2>/dev/null
docker pull --quiet "$IMAGE"

# Secrets Manager의 KEY=VALUE 목록을 컨테이너 환경 변수로 전달
env_file=$(mktemp)
trap 'rm -f "$env_file"' EXIT
if [ -n "$SECRET_NAME" ]; then
  aws secretsmanager get-secret-value --secret-id "$SECRET_NAME" --region "$AWS_REGION" \
    --query SecretString --output text | tr -d '\r' >"$env_file"
  if head -c 1 "$env_file" | grep -q '{'; then
    echo "시크릿 $SECRET_NAME 이 JSON 형식입니다. [일반 텍스트] 탭에 KEY=VALUE로 저장하세요."
    exit 1
  fi
fi

docker rm -f "$CONTAINER" >/dev/null 2>&1 || true
docker run -d --name "$CONTAINER" --restart unless-stopped \
  -p "$PORT:$PORT" --env-file "$env_file" "$IMAGE" >/dev/null

# 앱이 응답할 때까지 대기 (최대 2분). 응답이 없으면 앱 로그를 남기고 실패 처리
tries=0
until curl -s -o /dev/null "http://localhost:$PORT/"; do
  tries=$((tries + 1))
  if [ "$tries" -ge "${MAX_TRIES:-60}" ]; then
    echo "$CONTAINER 가 $PORT 포트에서 응답하지 않습니다. 앱 로그는 AWS 콘솔에서 확인하세요."
    docker logs --tail 50 "$CONTAINER" >&2
    exit 1
  fi
  sleep 2
done
echo "$CONTAINER 실행 중: $IMAGE"

# 디스크가 차지 않도록 쓰지 않는 이전 이미지 삭제
docker image prune -af >/dev/null
