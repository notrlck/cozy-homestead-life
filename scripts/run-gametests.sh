#!/usr/bin/env bash
# Compiles once, then runs in-game test parts in parallel, each in its own game and run directory.
#
#   ./scripts/run-gametests.sh                     all parts
#   ./scripts/run-gametests.sh partShop partCats   only these parts
#   SMOKE_SEED=123 ./scripts/run-gametests.sh partTerrain   repeat a part in the world with this seed
#
# The game windows open on a portrait monitor if there is one, without taking the focus.
# Logs and screenshots: build/gametest-runs/<time>/<part>/. Needs JAVA_HOME or java 25 on the PATH.
# partTerrain and partCatAnimEmf need files that are not in the repository. They are read from
# run/gametest-extras/<part>/mods/*.jar and run/gametest-extras/<part>/resourcepacks/*.zip.
set -uo pipefail
cd "$(dirname "$0")/.."

MAX_PARALLEL=4
TIMEOUT_SECONDS=300
EXTRAS=run/gametest-extras

if [ $# -gt 0 ]; then
	parts=("$@")
else
	# Every part registered in the runner.
	mapfile -t parts < <(sed -nE 's/^[[:space:]]*(part|PARTS\.put)\("(part[A-Za-z]+)".*/\2/p' \
		src/gametest/java/dev/cozyhomestead/gametest/GameTestRunner.java)
fi

java=java
[ -n "${JAVA_HOME:-}" ] && java="$JAVA_HOME/bin/java"

./gradlew prepareGameTests -q || exit 1

# Native paths, because Loom writes native paths into launch.cfg.
native() { cygpath -w "$1" 2>/dev/null || (cd "$1" && pwd); }
project=$(native "$PWD")
sep=/
case "$project" in *\\*) sep=\\ ;; esac

# The games run from a copy, so that compiling again does not disturb them.
runs="build/gametest-runs/$(date +%Y%m%d-%H%M%S)-$$"
mkdir -p "$runs/app"
cp -r build/classes build/resources "$runs/app/"
app="$(native "$PWD/$runs")${sep}app"
use_copy() {
	local text
	text=$(cat "$1")
	text=${text//"$project${sep}build${sep}classes"/"$app${sep}classes"}
	printf '%s\n' "${text//"$project${sep}build${sep}resources"/"$app${sep}resources"}"
}
use_copy .gradle/loom-cache/launch.cfg > "$runs/launch.cfg"
classpath=$(use_copy build/gametest/classpath.txt)
launch_config="$(native "$PWD/$runs")${sep}launch.cfg"
# Inside the quotes of a Java argument file a backslash is an escape character.
cat > "$runs/java.args" <<ARGS
-Xmx1536m
-Dfabric.client.gametest=true
-Dfabric.dli.env=client
-Dfabric.dli.main=net.fabricmc.loader.impl.launch.knot.KnotClient
"-Dfabric.dli.config=${launch_config//\\/\\\\}"
-cp
"${classpath//\\/\\\\}"
ARGS

run_part() {
	local part=$1 dir="$runs/$1" pack packs='"vanilla","fabric"'
	mkdir -p "$dir"
	if [ -d "$EXTRAS/$part" ]; then
		cp -r "$EXTRAS/$part/." "$dir/"
		for pack in "$dir"/resourcepacks/*.zip; do
			[ -e "$pack" ] && packs="$packs,\"file/$(basename "$pack")\""
		done
	fi
	printf '%s\n' 'onboardAccessibility:false' 'tutorialStep:none' 'narrator:0' 'pauseOnLostFocus:false' \
		'soundCategory_master:0.0' "resourcePacks:[$packs]" > "$dir/options.txt"
	(cd "$dir" && JAVA_TOOL_OPTIONS= timeout "$TIMEOUT_SECONDS" "$java" "-Dsmoke.part=$part" "-Dsmoke.slot=$2" "-Dsmoke.seed=${SMOKE_SEED:-}" "@../java.args" \
		net.fabricmc.devlaunchinjector.Main > out.log 2>&1)
	echo $? > "$dir/exit-code"
}

started=()
for part in "${parts[@]}"; do
	if [[ "$part" == partTerrain || "$part" == partCatAnimEmf ]] && ! compgen -G "$EXTRAS/$part/mods/*.jar" > /dev/null; then
		echo "$part: SKIPPED, no mods in $EXTRAS/$part/mods"
		continue
	fi
	while [ "$(jobs -rp | wc -l)" -ge "$MAX_PARALLEL" ]; do
		wait -n
	done
	run_part "$part" $((${#started[@]} % MAX_PARALLEL)) &
	started+=("$part")
done
wait

total_pass=0
total_fail=0
for part in ${started[@]+"${started[@]}"}; do
	log="$runs/$part/out.log"
	code=$(cat "$runs/$part/exit-code")
	pass=$(grep -c 'SMOKE PASS' "$log")
	fail=$(grep -c 'SMOKE FAIL' "$log")
	note=
	if ! grep -q 'SMOKE TOTAL' "$log"; then
		# Crashed or timed out (exit code 124): count it, even if no single check failed.
		fail=$((fail + 1))
		note=" (did not finish, exit code $code)"
	elif [ "$code" -ne 0 ] && [ "$fail" -eq 0 ]; then
		fail=1
		note=" (checks passed, but the game exited with code $code)"
	fi
	echo "$part: pass=$pass fail=$fail$note"
	grep -ohE "SMOKE FAIL.*|Couldn't parse.*" "$log" | sed 's/^/  /'
	total_pass=$((total_pass + pass))
	total_fail=$((total_fail + fail))
done
echo "TOTAL: pass=$total_pass fail=$total_fail, logs in $runs"
[ "$total_fail" -eq 0 ]
