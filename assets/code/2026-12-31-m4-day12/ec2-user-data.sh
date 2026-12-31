#!/bin/bash
# EC2를 만들 때 [고급 세부 정보 > 사용자 데이터]에 붙여넣기 (Amazon Linux 2023용)
dnf install -y docker
systemctl enable --now docker
