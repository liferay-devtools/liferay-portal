#!/usr/bin/env bash

set -o errexit
set -o nounset
set -o pipefail

cd "$(dirname "${BASH_SOURCE[0]}")"

source _common.sh

function main {
	local down_arguments=()

	local arg

	for arg in "${@}"
	do
		if [[ ${arg} == --remove-volumes ]]
		then
			down_arguments+=(--volumes)
		fi
	done

	local laminar_service_names

	laminar_service_names=($(docker_compose config --services | grep "^lmnr-" | sort))

	docker_compose down "${down_arguments[@]}" "${laminar_service_names[@]}"

	if [ ${#down_arguments[@]} -gt 0 ]
	then
		echo "Laminar was stopped, and its data was deleted."
	else
		echo "Laminar was stopped. Its data was kept; pass \"--remove-volumes\" to delete it."
	fi
}

main "${@}"