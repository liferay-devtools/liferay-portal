#!/usr/bin/env bash

set -o errexit
set -o nounset
set -o pipefail

cd "$(dirname "${BASH_SOURCE[0]}")"

source _common.sh

function main {
	if is_laminar_ready
	then
		echo "Laminar is already running at ${_LAMINAR_URL}."

		return
	fi

	echo "Starting Laminar."

	docker_compose up --detach lmnr-app-server lmnr-frontend

	wait_for_laminar
}

main