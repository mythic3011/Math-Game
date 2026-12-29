#!/usr/bin/env bash
set -euo pipefail
umask 077
file=app/google-services.json
if [[ -e "$file" ]]; then
  echo "Refusing to overwrite an existing Firebase configuration." >&2
  exit 1
fi
if [[ ${GITHUB_REF:?} == refs/tags/* ]]; then
  printf '%s' "${GOOGLE_SERVICES_JSON:?Release tags require GOOGLE_SERVICES_JSON}" > "$file"
else
  # Resource generation needs a matching Android client even in offline tests.
  cat > "$file" <<'JSON'
{
  "project_info": {"project_number":"100000000000","project_id":"demo-math-ci"},
  "client": [{
    "client_info": {
      "mobilesdk_app_id":"1:100000000000:android:0000000000000000",
      "android_client_info":{"package_name":"com.mythic3011.itp4501_assignment"}
    },
    "api_key":[{"current_key":"offline-ci-placeholder"}]
  }],
  "configuration_version":"1"
}
JSON
fi
