#!/usr/bin/env bash
# GitHub Actions에서 실행: 배포할 EC2를 찾아 run-container.sh를 SSM으로 보내고 결과를 확인
set -euo pipefail
cd "$(dirname "$0")"

# 모든 팀이 같은 AWS 계정을 쓰므로, 이름이 정확히 일치하는 서버가 1대일 때만 배포
instance_id=$(aws ec2 describe-instances \
  --filters "Name=tag:Name,Values=$SERVER_NAME" "Name=instance-state-name,Values=running" \
  --query "Reservations[].Instances[].InstanceId" --output text)
count=$(wc -w <<<"$instance_id")
if [[ $count -ne 1 ]]; then
  echo "::error::이름이 '$SERVER_NAME'인 실행 중인 EC2가 ${count}대입니다. 1대여야 합니다."
  exit 1
fi
echo "배포 대상: $SERVER_NAME ($instance_id)"

# 서버에서 쓸 값과 스크립트를 합쳐 명령으로 전송
script=$(
  echo '#!/bin/bash'
  for name in IMAGE CONTAINER PORT SECRET_NAME AWS_REGION; do
    printf '%s=%q\n' "$name" "${!name:-}"
  done
  cat run-container.sh
)
command_id=$(aws ssm send-command \
  --instance-ids "$instance_id" \
  --document-name AWS-RunShellScript \
  --parameters "$(jq -n --arg script "$script" '{commands: [$script]}')" \
  --query Command.CommandId --output text)

# 끝날 때까지 5초마다 확인 (최대 5분)
status=Pending
for _ in {1..60}; do
  sleep 5
  status=$(aws ssm get-command-invocation --command-id "$command_id" --instance-id "$instance_id" \
    --query Status --output text 2>/dev/null || echo Pending)
  [[ $status == Pending || $status == InProgress || $status == Delayed ]] || break
done

# 공개 저장소의 Actions 로그는 누구나 볼 수 있으므로 앱 로그가 담긴 오류 출력은 표시하지 않음
aws ssm get-command-invocation --command-id "$command_id" --instance-id "$instance_id" \
  --query StandardOutputContent --output text
if [[ $status != Success ]]; then
  echo "::error::배포 실패 (상태: $status)"
  echo "자세한 로그: AWS 콘솔 > Systems Manager > Run Command > 명령 기록 > $command_id"
  exit 1
fi
echo "배포 완료"
