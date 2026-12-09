#!/usr/bin/env bash

set -o errexit
set -o nounset
set -o pipefail

cd "$(dirname "${BASH_SOURCE[0]}")"

source _common.sh

function main {
	docker_compose down --volumes database liferay

	delete_generated_paths

	rm -fr ../build/docker ../build/lmnr
}

main