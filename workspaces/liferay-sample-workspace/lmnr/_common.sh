#!/usr/bin/env bash

source ../scripts/_common.sh

export COMPOSE_PROJECT_NAME=liferay-lmnr-stack
export LIFERAY_COMPOSE_OVERRIDES=lmnr
export LIFERAY_IMAGE=liferay:lmnr

_BASELINE_PATHS_FILE=../build/lmnr/baseline-paths.list
_LAMINAR_URL=${LAMINAR_BASE_URL:-http://localhost}:${LAMINAR_FRONTEND_PORT:-9667}
_PORTAL_URL=${PORTAL_URL:-http://localhost:8080}
_WORKSPACE_DIR=$(cd .. && pwd)

function delete_generated_paths {
	if [ ! -f ${_BASELINE_PATHS_FILE} ]
	then
		echo "Unable to find ${_BASELINE_PATHS_FILE}, so no generated paths are deleted."

		return
	fi

	local generated_path

	while read -r generated_path
	do
		echo "Deleting ${generated_path}."

		rm -fr "../${generated_path}"
	done < <(_list_generated_paths)

	rm -f ${_BASELINE_PATHS_FILE}
}

function deploy_client_extensions {
	local client_extensions_list_file=${1}

	local client_extension_names

	client_extension_names=$(get_client_extension_names "${client_extensions_list_file}")

	if [[ -z ${client_extension_names} ]]
	then
		return
	fi

	echo "Deploying client extensions."

	local container_id

	container_id=$(docker_compose ps --quiet liferay)

	local client_extension_name

	for client_extension_name in ${client_extension_names}
	do
		local client_extension_dir=client-extensions/${client_extension_name}

		if [[ ! -d ${client_extension_dir} ]]
		then
			_die "Unable to find client extension in ${client_extension_dir}."
		fi

		echo "Deploying ${client_extension_dir}."

		(
			cd "${client_extension_dir}"

			../../../gradlew \
				deploy \
				-Ddeploy.docker.container.id="${container_id}" \
				-Pliferay.workspace.client-extension.dir=lmnr/client-extensions \
				-Pliferay.workspace.home.dir="${_WORKSPACE_DIR}/build/lmnr/bundles"
		)

		wait_for_portal_log_inactivity
	done
}

function get_client_extension_names {
	local client_extensions_list_file=${1}

	if [[ ! -f ${client_extensions_list_file} ]]
	then
		return
	fi

	grep \
		--extended-regexp \
		--invert-match \
		'^[[:blank:]]*(#|$)' \
		"${client_extensions_list_file}" | \
		tr --delete '[:blank:]'
}

function get_eval_file {
	local eval_name=${1}

	if [[ -z ${eval_name} ]]
	then
		_die "Pass the eval name, for example: \"create-site\"."
	fi

	local eval_file=evals/${eval_name}/${eval_name}.eval.ts

	if [[ ! -f ${eval_file} ]]
	then
		_die "Unable to find ${eval_file}."
	fi

	echo "${eval_file}"
}

function is_laminar_ready {
	curl \
		--data "{\"email\": \"${LAMINAR_USER_EMAIL:-test@liferay.com}\", \"name\": \"Test\"}" \
		--fail \
		--header "Content-Type: application/json" \
		--max-time 10 \
		--silent \
		"${_LAMINAR_URL}/api/auth/sign-in/local-email" | \
		grep --extended-regexp --quiet '"token": ?"[^"]+"'
}

function is_liferay_running {
	curl \
		--fail \
		--max-time 5 \
		--output /dev/null \
		--silent \
		"${_PORTAL_URL}/c/portal/status"
}

function record_baseline_paths {
	mkdir -p "$(dirname ${_BASELINE_PATHS_FILE})"

	_list_untracked_paths > ${_BASELINE_PATHS_FILE}

	echo "$(wc --lines < ${_BASELINE_PATHS_FILE}) baseline paths were written to ${_BASELINE_PATHS_FILE}."
}

function wait_for_laminar {
	local sleep_duration=900
	local sleep_interval=15
	local total_duration=0

	until is_laminar_ready
	do
		if [ ${total_duration} -ge ${sleep_duration} ]
		then
			_die "Unable to reach Laminar at ${_LAMINAR_URL} after ${sleep_duration}s."
		fi

		sleep ${sleep_interval}

		total_duration=$((total_duration + sleep_interval))

		echo "Waiting for Laminar."
	done

	echo "Laminar is ready at ${_LAMINAR_URL}."
}

function wait_for_portal_log_inactivity {
	local portal_log_lines_count

	portal_log_lines_count=$(_get_portal_log_lines_count)

	local sleep_duration=180
	local sleep_interval=15
	local total_duration=0

	sleep ${sleep_interval}

	while [[ ${portal_log_lines_count} != $(_get_portal_log_lines_count) ]]
	do
		portal_log_lines_count=$(_get_portal_log_lines_count)

		if [ ${total_duration} -ge ${sleep_duration} ]
		then
			break
		fi

		sleep ${sleep_interval}

		total_duration=$((total_duration + sleep_interval))

		echo "Waiting for portal log inactivity."
	done

	echo "No portal activity was detected in ${sleep_interval}s."
}

function _get_portal_log_lines_count {
	docker_compose exec --no-TTY liferay bash -c "cat /opt/liferay/logs/liferay.*.log | wc --lines"
}

function _list_generated_paths {
	_list_untracked_paths | \
		grep \
			--file ${_BASELINE_PATHS_FILE} \
			--fixed-strings \
			--invert-match \
			--line-regexp || true
}

function _list_untracked_paths {
	local dir_name

	for dir_name in bundles client-extensions
	do
		if [ ! -d ../${dir_name} ]
		then
			continue
		fi

		if [[ -z $(git -C .. ls-files -- ${dir_name}) ]]
		then
			echo ${dir_name}
		else
			git \
				-C .. \
				ls-files \
				--directory \
				--exclude-standard \
				--others \
				-- \
				${dir_name} | \
				sed -e "s|/$||"
		fi
	done
}