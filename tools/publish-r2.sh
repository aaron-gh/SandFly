#!/usr/bin/env bash
# Uploads SandFly's per-ABI APKs to the sandfly-builds R2 bucket through the sandfly.dev Worker,
# then publishes them as the dev or stable channel of the update manifest.
#
# Usage:
#   BUILD_UPLOAD_TOKEN=... tools/publish-r2.sh [--dry-run] --channel dev|stable --tag TAG \
#     --build NUMBER --commit SHA --notes FILE APK...
#
# Each APK's file name must be one the Worker accepts: sandfly-<abi>.apk or
# sandfly-wear-<abi>.apk, with <abi> arm64-v8a, armeabi-v7a or x86_64. --commit is cut to 9
# characters. --dry-run prints the requests without sending them and needs no token.
# SANDFLY_BUILDS_URL overrides https://sandfly.dev.
#
# Objects are uploaded in 90 MiB parts, under the Worker's 95 MB request limit. R2 needs every part
# but the last to have the same size. Each request is tried up to 5 times. An object that is
# already in R2 with the same size and SHA-256 is not uploaded again, so a rerun of a CI job works.

set -euo pipefail

base_url=${SANDFLY_BUILDS_URL:-https://sandfly.dev}
part_mib=90
attempts=5
dry_run=false
channel='' tag='' build='' commit='' notes=''
files=()

usage() {
  sed -n '5,7s/^# \{0,1\}//p' "$0" >&2
  exit 2
}

while [ $# -gt 0 ]; do
  case $1 in
    --dry-run) dry_run=true ;;
    --channel) channel=${2-}; shift ;;
    --tag) tag=${2-}; shift ;;
    --build) build=${2-}; shift ;;
    --commit) commit=${2-}; shift ;;
    --notes) notes=${2-}; shift ;;
    --help | -h) usage ;;
    -*) echo "Unknown option $1" >&2; usage ;;
    *) files+=("$1") ;;
  esac
  shift
done

case $channel in dev | stable) ;; *) echo "--channel must be dev or stable" >&2; usage ;; esac
[[ $build =~ ^[0-9]+$ ]] || { echo "--build must be a number" >&2; usage; }
commit=${commit:0:9}
[[ $commit =~ ^[0-9a-f]{9}$ ]] || { echo "--commit must be a commit hash" >&2; usage; }
[ -n "$tag" ] || { echo "--tag is missing" >&2; usage; }
[ -f "$notes" ] || { echo "--notes must be a file" >&2; usage; }
[ ${#files[@]} -gt 0 ] || { echo "No APKs given" >&2; usage; }
command -v jq > /dev/null || { echo "jq is needed" >&2; exit 1; }

for file in "${files[@]}"; do
  [ -f "$file" ] || { echo "$file does not exist" >&2; exit 1; }
  [[ $(basename "$file") =~ ^sandfly-(wear-)?(arm64-v8a|armeabi-v7a|x86_64)\.apk$ ]] || {
    echo "$file is not named sandfly-[wear-]<abi>.apk" >&2
    exit 1
  }
done

if ! $dry_run && [ -z "${BUILD_UPLOAD_TOKEN:-}" ]; then
  echo "BUILD_UPLOAD_TOKEN is not set" >&2
  exit 1
fi

work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
# The token goes in a header file, so it is not in curl's command line.
printf 'Authorization: Bearer %s\n' "${BUILD_UPLOAD_TOKEN:-}" > "$work/auth"
chmod 600 "$work/auth"

sha256_of() {
  if command -v sha256sum > /dev/null; then
    sha256sum "$1" | cut -d' ' -f1
  else
    shasum -a 256 "$1" | cut -d' ' -f1
  fi
}

# request METHOD PATH [JSON | @FILE]: sends a request to the Worker and prints its answer. A JSON
# argument is sent as the body with Content-Type application/json, and @FILE sends the file's
# bytes. Network errors, 408, 429 and 5xx are tried again after 2, 4, 8 and 16 seconds.
request() {
  local method=$1 path=$2 data=${3-} out=$work/answer code attempt
  if $dry_run; then
    if [[ $data == @* ]]; then
      echo "$method $base_url$path <$(wc -c < "${data#@}" | tr -d ' ') bytes>" >&2
    else
      echo "$method $base_url$path $data" >&2
    fi
    return 0
  fi
  local args=(-sS -X "$method" -H @"$work/auth" -o "$out" -w '%{http_code}'
    --connect-timeout 30 --max-time 900)
  if [[ $data == @* ]]; then
    args+=(-H 'Content-Type: application/octet-stream' --data-binary "$data")
  elif [ -n "$data" ]; then
    args+=(-H 'Content-Type: application/json' --data-binary "$data")
  fi
  for ((attempt = 1; attempt <= attempts; attempt++)); do
    code=$(curl "${args[@]}" "$base_url$path") || code=000
    if [[ $code == 2?? ]]; then
      cat "$out"
      return 0
    fi
    echo "$method $path: HTTP $code $(head -c 500 "$out" 2> /dev/null || true)" >&2
    if [[ $code != 000 && $code != 408 && $code != 429 && $code != 5?? ]]; then
      return 1
    fi
    if ((attempt < attempts)); then
      sleep $((2 ** attempt))
    fi
  done
  return 1
}

# upload FILE KEY: uploads FILE to R2 as KEY, unless it is there already.
upload() {
  local file=$1 key=$2 size sha256 answer upload_id part_size parts count n
  size=$(wc -c < "$file" | tr -d ' ')
  sha256=$(sha256_of "$file")
  echo "Uploading $key ($size bytes, SHA-256 $sha256)" >&2
  answer=$(request POST /builds/upload/start \
    "$(jq -cn --arg key "$key" --argjson size "$size" --arg sha256 "$sha256" \
      '{key: $key, size: $size, sha256: $sha256}')")
  if $dry_run; then
    upload_id=dry-run
  else
    if [ "$(jq -r '.done // false' <<< "$answer")" = true ]; then
      echo "$key is already uploaded." >&2
      return 0
    fi
    upload_id=$(jq -er '.uploadId' <<< "$answer") || {
      echo "No uploadId in $answer" >&2
      return 1
    }
  fi
  part_size=$((part_mib * 1024 * 1024))
  count=$(((size + part_size - 1) / part_size))
  parts='[]'
  for ((n = 1; n <= count; n++)); do
    dd if="$file" of="$work/part" bs=1048576 skip=$(((n - 1) * part_mib)) count=$part_mib 2> /dev/null
    answer=$(request PUT "/builds/upload/part?key=$(jq -rn --arg v "$key" '$v|@uri')&uploadId=$(jq -rn --arg v "$upload_id" '$v|@uri')&part=$n" @"$work/part") || {
      abort "$key" "$upload_id"
      return 1
    }
    if $dry_run; then
      answer=$(jq -cn --argjson n "$n" '{partNumber: $n, etag: "dry-run"}')
    fi
    parts=$(jq -c --argjson part "$answer" '. + [{partNumber: $part.partNumber, etag: $part.etag}]' <<< "$parts")
  done
  request POST /builds/upload/complete \
    "$(jq -cn --arg key "$key" --arg uploadId "$upload_id" --argjson parts "$parts" \
      --argjson size "$size" --arg sha256 "$sha256" \
      '{key: $key, uploadId: $uploadId, parts: $parts, size: $size, sha256: $sha256}')" > /dev/null || {
    abort "$key" "$upload_id"
    return 1
  }
}

abort() {
  request POST /builds/upload/abort \
    "$(jq -cn --arg key "$1" --arg uploadId "$2" '{key: $key, uploadId: $uploadId}')" > /dev/null || true
}

published=()
for file in "${files[@]}"; do
  name=$(basename "$file")
  key="builds/$build-$commit/$name"
  upload "$file" "$key"
  published+=("$(jq -cn --arg name "$name" --arg key "$key" '{name: $name, key: $key}')")
done

manifest=$(request POST /builds/publish \
  "$(jq -cn --arg channel "$channel" --arg tag "$tag" --argjson build "$build" \
    --arg commit "$commit" --arg published_at "$(date -u +%Y-%m-%dT%H:%M:%SZ)" \
    --rawfile body "$notes" --argjson files "$(printf '%s\n' "${published[@]}" | jq -cs .)" \
    '{channel: $channel, tag: $tag, build: $build, commit: $commit,
      published_at: $published_at, body: $body, files: $files}')")
if ! $dry_run; then
  echo "Published $channel build $build ($commit):" >&2
  jq -r --arg channel "$channel" '.[$channel].files[]? | "\(.url) \(.size) \(.sha256)"' <<< "$manifest" >&2
fi
