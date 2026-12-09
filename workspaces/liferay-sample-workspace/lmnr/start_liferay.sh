#!/usr/bin/env bash

set -o errexit
set -o nounset
set -o pipefail

cd "$(dirname "${BASH_SOURCE[0]}")"

source _common.sh

function main {
	local eval_file

	eval_file=$(get_eval_file "${1:-}")

	./stop_liferay.sh

	env \
		"ORG_GRADLE_PROJECT_liferay.workspace.client-extension.dir=${_WORKSPACE_DIR}/build/lmnr/empty" \
		"ORG_GRADLE_PROJECT_liferay.workspace.configs.dir=${_WORKSPACE_DIR}/build/lmnr/empty" \
		../scripts/bootstrap.sh

	deploy_client_extensions "$(dirname "${eval_file}")/env/client-extensions.list"

	record_baseline_paths
}

main "${@}"