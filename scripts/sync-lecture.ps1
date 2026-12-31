# C:\Lecture 의 수업 폴더에서 텍스트 파일만 골라 assets/code/lecture/ 로 복사한다.
# Cloud 모듈 패널의 "원본 코드" 팝업이 이 폴더를 읽는다 (_data/lecture_sources.yml 참고).
#
# 사용법 (저장소 루트에서):
#   powershell -NoProfile -ExecutionPolicy Bypass -File scripts/sync-lecture.ps1
#
# - 복사하는 것: 아래 $ext 확장자의 파일과 $names 이름의 파일(Dockerfile). 이미지·jar·바이너리는 복사하지 않는다.
# - 건너뛰는 폴더: .git .idea .gradle .claude .github out build node_modules target .next (경로 어디에 있든)
#   (13_Next 의 document 폴더는 수업 그림·실행 결과를 담은 폴더라 복사하지 않는다. .env 는 확장자 목록에 없어 복사되지 않는다.)
# - .properties·.yaml·.yml 의 username/password/secret/token 줄은 값을 ******** 로 가려서 복사한다. 공개 저장소이므로.
#   (.java 안에 적힌 수업용 로컬 DB 계정은 가리지 않는다. 8일차 글에도 이미 공개된 값이다.)
# - 주석의 "계정 아이디 / 비밀번호" 표기도 ******** 로 가린다.
# - 블로그 메모: 주석 안에서 "블로그"를 언급한 메모(괄호, // 주석, <!-- --> 주석)만 지우고 나머지 필기는 남긴다. 지운 파일은 화면에 알린다.
# - 복사하지 않는 파일: $skipFiles 에 적은 파일(수업 파일 안에 "블로그에 넣지 않을 것"이라고 적힌 것).
# - 개인정보: 복사한 텍스트 파일 안의 본인 이메일은 예시 주소로 바꾸고, user.js 의 본인 이름도 예시 이름으로 바꾼다.
# - 안전장치: 원본 폴더가 하나도 없으면 아무것도 지우지 않고 멈춘다. 먼저 임시 폴더에 복사하고,
#   성공하면 assets/code/lecture/ 를 통째로 교체한다. 그래서 이 폴더 안에 손으로 넣은 파일은 사라진다.
param(
  [string]$Source = 'C:\Lecture',
  [string]$Dest = (Join-Path $PSScriptRoot '..\assets\code\lecture')
)
$ErrorActionPreference = 'Stop'

$courses  = '01_Git', '01_HTML', '02_CSS', '03_JAVA', '04_MySQL', '05_JDBC', '06_Servlet', '07_Spring-Core', '08_Spring-Web-MVC', '09_JPA', '10_Spring-Security', '11_JavaScript', '12_React', '13_Next', '14_RestAPI', '15_Spring-Asvnc-Event', '16_Observability', '17_Architecture', '18_Docker-AWS'
$ext      = '.java', '.html', '.css', '.sql', '.md', '.xml', '.gradle', '.jsp', '.js', '.txt', '.properties', '.yaml', '.yml', '.ts', '.tsx', '.http', '.mjs', '.conf', '.sh'
$names    = 'Dockerfile'   # 확장자 없는 파일은 이름으로 고른다
$skipDirs = '.git', '.idea', '.gradle', '.claude', '.github', 'out', 'build', 'node_modules', 'target', '.next'
$skipFiles = '12_React\data-fetch-app-skeleton\result.txt', '18_Docker-AWS\02_AWS\backend\bin\main\application.yaml'
$maxBytes = 300KB
$utf8 = New-Object System.Text.UTF8Encoding($false)
$accountPattern = '(계정[ \t]*:?[ \t]*)[A-Za-z0-9_]+[ \t]*/[ \t]*(?!\*)[^\s)]+'

# 1) 지울 위치가 저장소 안의 assets\code\lecture 가 맞는지 확인
$repoRoot = [System.IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
$Dest = [System.IO.Path]::GetFullPath($Dest).TrimEnd('\')
$expected = Join-Path $repoRoot 'assets\code\lecture'
if ($Dest -ne $expected) { throw "Dest must be $expected (got $Dest)" }

# 2) 원본이 하나라도 있어야 시작한다
$found = $courses | Where-Object { Test-Path (Join-Path $Source $_) }
if (-not $found) { throw "No course folder found under $Source. Nothing was changed." }

# 3) 임시 폴더에 복사
$tmp = Join-Path ([System.IO.Path]::GetTempPath()) ('lecture-sync-' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $tmp | Out-Null
$total = 0
try {
  $ranges = [ordered]@{}
  foreach ($c in $courses) {
    $src = Join-Path $Source $c
    if (-not (Test-Path $src)) { Write-Host "skip: $c (not found)"; continue }
    $srcFull = (Resolve-Path $src).Path
    $count = 0; $masked = 0; $first = $null; $last = $null
    Get-ChildItem -LiteralPath $srcFull -Recurse -File | ForEach-Object {
      $rel = $_.FullName.Substring($srcFull.Length + 1)
      $parts = $rel -split '\\'
      $dirs = if ($parts.Length -gt 1) { $parts[0..($parts.Length - 2)] } else { @() }
      if ($dirs | Where-Object { $skipDirs -contains $_ }) { return }
      if ($c -eq '13_Next' -and $dirs -contains 'document') { return }
      if (($ext -notcontains $_.Extension.ToLower()) -and ($names -notcontains $_.Name)) { return }
      if ($skipFiles -contains "$c\$rel") { Write-Host "  excluded: $c\$rel"; return }
      if ($_.Length -gt $maxBytes) { Write-Host "  too large, skipped: $c\$rel"; return }
      $to = Join-Path (Join-Path $tmp $c) $rel
      New-Item -ItemType Directory -Path (Split-Path $to) -Force | Out-Null
      if (@('.properties', '.yaml', '.yml') -contains $_.Extension.ToLower()) {
        $text = [System.IO.File]::ReadAllText($_.FullName, $utf8)
        $new = [regex]::Replace($text, '(?im)^(\s*[\w.\-]*(?:username|password|passwd|pwd|secret|token)[\w.\-]*\s*[=:]\s*)[^\r\n]*', '${1}********')
        if ($new -ne $text) { $masked++ }
        [System.IO.File]::WriteAllText($to, $new, $utf8)
      } elseif ($_.Extension.ToLower() -eq '.java') {
        # 수업 주석에 들어 있는 실명은 공개하지 않도록 예시 이름으로 바꾼다 (실명은 코드 포인트로 표기)
        $text = [System.IO.File]::ReadAllText($_.FullName, $utf8)
        $realName = [string]::Concat([char]0xC870, [char]0xD3C9, [char]0xD6C8)
        $new = $text.Replace($realName, ([string]::Concat([char]0xD64D, [char]0xAE38, [char]0xB3D9)))
        [System.IO.File]::WriteAllText($to, $new, $utf8)
      } elseif ($_.Extension.ToLower() -eq '.txt') {
        # 에디터 실행 결과(.txt)에 들어 있는 로컬 절대경로의 C:\Lecture\ 접두어는 지운다
        $text = [System.IO.File]::ReadAllText($_.FullName, $utf8)
        $new = [regex]::Replace($text, '(?i)[a-z]:\\Lecture\\', '')
        [System.IO.File]::WriteAllText($to, $new, $utf8)
      } else {
        Copy-Item -LiteralPath $_.FullName -Destination $to
      }
      # 개인정보: 본인 이메일은 예시 주소로, user.js 의 본인 이름은 예시 이름으로 바꾼다 (이름은 코드 포인트로 표기)
      if ($_.Extension.ToLower() -ne '.jar') {
        $text = [System.IO.File]::ReadAllText($to, $utf8)
        $new = [regex]::Replace($text, '[\w.+\-]+@g\.eulji\.ac\.kr', 'hong@example.com')
        if ($_.Name -eq 'user.js') {
          $myName = [string]::Concat([char]0xAE40, [char]0xC608, [char]0xB9B0)
          $new = $new.Replace($myName, ([string]::Concat([char]0xD64D, [char]0xAE38, [char]0xB3D9)))
        }
        # 주석의 "계정 wanted / wanted" 같은 표기를 가린다
        $new = [regex]::Replace($new, $accountPattern, '${1}********')
        # 블로그 메모: 주석 속 괄호 -> // 만 있는 줄 -> 줄 끝 // -> <!-- --> 순서로 지운다 (주소의 :// 는 건드리지 않는다)
        $before = $new
        $new = [regex]::Replace($new, '(?m)(^[ \t]*\*[^\r\n]*?|(?<!:)//[^\r\n]*?|/\*[^\r\n]*?)[ \t]*\([^()\r\n]*블로그[^()\r\n]*\)', '$1')
        $new = [regex]::Replace($new, '(?m)^[ \t]*//[^\r\n]*블로그[^\r\n]*(\r?\n|\z)', '')
        $new = [regex]::Replace($new, '[ \t]*(?<!:)//[^\r\n]*블로그[^\r\n]*', '')
        $new = [regex]::Replace($new, '[ \t]*<!--(?:(?!-->)[^\r\n])*블로그(?:(?!-->)[^\r\n])*-->', '')
        if ($new -ne $before) { Write-Host "  blog memo removed: $c\$rel" }
        if ($new -ne $text) { [System.IO.File]::WriteAllText($to, $new, $utf8) }
      }
      $count++
      if ($null -eq $first -or $_.LastWriteTime -lt $first) { $first = $_.LastWriteTime }
      if ($null -eq $last -or $_.LastWriteTime -gt $last) { $last = $_.LastWriteTime }
    }
    if ($count -gt 0) { $ranges[$c] = @($first, $last) }
    $total += $count
    Write-Host ("{0,-11} {1,4} files copied (passwords masked in {2})" -f $c, $count, $masked)
  }

  # 4) 사후 점검: .properties·.yaml·.yml 의 가려지지 않은 계정 줄이나 계정 표기·블로그 메모가 남았으면 교체하지 않고 실패한다
  $leak = Get-ChildItem -LiteralPath $tmp -Recurse -File | Where-Object { @('.properties', '.yaml', '.yml') -contains $_.Extension.ToLower() } | Select-String -Pattern '(?i)^\s*[\w.\-]*(username|password|passwd|pwd|secret|token)[\w.\-]*\s*[=:]\s*(?!\*{8}\s*$)\S'
  $leak = @($leak) + @(Get-ChildItem -LiteralPath $tmp -Recurse -File | Select-String -Encoding UTF8 -Pattern $accountPattern, '(?<!:)//.*블로그', '<!--.*블로그') | Where-Object { $_ }
  if ($leak) { $leak | ForEach-Object { Write-Host "  not masked: $($_.Path):$($_.LineNumber)" }; throw 'Unmasked secret or blog memo found. Dest was not changed.' }
  if ($total -eq 0) { throw 'Copied 0 files. Dest was not changed.' }

  # 5) 통째로 교체
  if (Test-Path $Dest) { Remove-Item -LiteralPath $Dest -Recurse -Force }
  New-Item -ItemType Directory -Path (Split-Path $Dest) -Force | Out-Null
  Move-Item -LiteralPath $tmp -Destination $Dest
  # 6) 과정 폴더별 수업 기간(복사한 파일의 수정일 최소~최대)을 _data/lecture_dates.yml 로 남긴다. Cloud 원본 코드 목록의 날짜 칸이 읽는다
  $nl = [Environment]::NewLine
  $out = '# Generated by scripts/sync-lecture.ps1. Do not edit by hand (min..max last-write date of the copied files per course folder).' + $nl
  foreach ($k in $ranges.Keys) { $out += ('"{0}": {{ start: "{1}", end: "{2}" }}' -f $k, $ranges[$k][0].ToString('yyyy-MM-dd'), $ranges[$k][1].ToString('yyyy-MM-dd')) + $nl }
  [System.IO.File]::WriteAllText((Join-Path $repoRoot '_data\lecture_dates.yml'), $out, $utf8)
  Write-Host "done: $total files -> $Dest"
} finally {
  if (Test-Path $tmp) { Remove-Item -LiteralPath $tmp -Recurse -Force }
}
