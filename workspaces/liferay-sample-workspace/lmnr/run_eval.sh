#!/usr/bin/env bash

set -o errexit
set -o nounset
set -o pipefail

cd "$(dirname "${BASH_SOURCE[0]}")"

source _common.sh

function main {
	local eval_file

	eval_file=$(get_eval_file "${1:-}")

	if [[ -z ${CLAUDE_CODE_OAUTH_TOKEN:-} ]] && ! grep --quiet "^CLAUDE_CODE_OAUTH_TOKEN=." .env.local 2> /dev/null
	then
		_die "Set \"CLAUDE_CODE_OAUTH_TOKEN\" from \"claude setup-token\", in the environment or in \"lmnr/.env.local\"."
	fi

	if ! is_laminar_ready
	then
		_die "Unable to reach Laminar at ${_LAMINAR_URL}. Start it with \"start_laminar.sh\"."
	fi

	yarn --cwd evals install

	yarn --cwd evals typecheck

	if ! is_liferay_running
	then
		trap '"${PWD}/stop_liferay.sh"' EXIT

		./start_liferay.sh "${1}"
	fi

	(
		cd ..

		lmnr/evals/node_modules/.bin/tsx "lmnr/${eval_file}"
	)
}

main "${@}"