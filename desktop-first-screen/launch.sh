#!/usr/bin/env bash
set -euo pipefail

[ $# -eq 3 ] || { echo 'launch: usage: launch.sh <installer> <seconds> <results-directory>' >&2; exit 2; }
installer=$1
seconds=$2
results=$3
here=$(cd "$(dirname "$0")" && pwd)
installed=${INSTALLED:?the directory the app is installed to}
name=${installer##*/}-${SAMPLE_SCENARIO:-app}

native() {
  if [ "$RUNNER_OS" = Windows ]; then cygpath -m "$1"; else echo "$1"; fi
}

install_dmg() {
  local volume=$installed.volume
  mkdir -p "$volume" "$installed"
  hdiutil attach "$installer" -nobrowse -readonly -mountpoint "$volume" >/dev/null
  cp -a "$volume"/*.app "$installed/"
  hdiutil detach "$volume" -force >/dev/null
}

install_msi() {
  mkdir -p "$installed"
  MSYS2_ARG_CONV_EXCL='*' msiexec.exe /a "$(cygpath -w "$installer")" /qn "TARGETDIR=$(cygpath -w "$installed")"
}

install_deb() {
  mkdir -p "$installed"
  sudo apt-get install --yes "$installer" >"$installed/apt.log" 2>&1 || { cat "$installed/apt.log"; exit 1; }
}

launcher() {
  case $installer in
    *.dmg)
      local app
      app=$(echo "$installed"/*.app)
      echo "$app/Contents/MacOS/$(plutil -extract CFBundleExecutable raw "$app/Contents/Info.plist")"
      ;;
    *.msi)
      local settings
      settings=$(find "$installed" -path '*/app/*.cfg' | head -n 1)
      echo "$(dirname "$(dirname "$settings")")/$(basename "$settings" .cfg).exe"
      ;;
    *.deb) dpkg --listfiles "$(dpkg-deb --field "$installer" Package)" | grep '/bin/[^/]*$' | head -n 1 ;;
    *.AppImage) echo "$installer" ;;
  esac
}

take_screenshot() {
  case $RUNNER_OS in
    macOS) screencapture -x "$1" ;;
    Linux) import -window root "$1" ;;
    Windows) powershell -NoProfile -File "$(cygpath -w "$here/screenshot.ps1")" "$(cygpath -w "$1")" ;;
  esac
}

stop_app() {
  if [ "$RUNNER_OS" = Windows ]; then
    taskkill //F //T //PID "$(cat "/proc/$app/winpid")" >/dev/null 2>&1 || true
    taskkill //F //IM "$(basename "$program")" >/dev/null 2>&1 || true
  else
    kill -KILL -- "-$app" 2>/dev/null || true
  fi
  wait "$app" 2>/dev/null || true
}

if [ ! -d "$installed" ]; then
  case $installer in
    *.dmg) install_dmg ;;
    *.msi) install_msi ;;
    *.deb) install_deb ;;
    *.AppImage) chmod +x "$installer"; mkdir -p "$installed" ;;
  esac
fi
program=$(launcher)

mkdir -p "$results"
work=$(mktemp -d)
home=$work/home
mkdir "$home"
signal=$work/first-screen
log=$results/$name.log

arguments=()
if [ "${installer##*.}" = AppImage ]; then arguments+=(--appimage-extract-and-run); fi
options="-javaagent:\"$(native "$here/first-screen.jar")\"=\"$(native "$signal")\" -Duser.home=\"$(native "$home")\""
options+=' -Dskiko.fps.enabled=true -Dskiko.fps.periodSeconds=1'

set -m
env -u XDG_CONFIG_HOME -u XDG_DATA_HOME -u XDG_CACHE_HOME -u XDG_STATE_HOME \
  HOME="$home" CFFIXED_USER_HOME="$home" USERPROFILE="$(native "$home")" \
  APPDATA="$(native "$home/AppData/Roaming")" LOCALAPPDATA="$(native "$home/AppData/Local")" \
  JAVA_TOOL_OPTIONS="$options" "$program" ${arguments[@]+"${arguments[@]}"} >"$log" 2>&1 &
app=$!
set +m
trap stop_app EXIT

started=$SECONDS
while [ ! -e "$signal" ] && [ $((SECONDS - started)) -lt "$seconds" ] && kill -0 "$app" 2>/dev/null; do
  sleep 0.2
done
waited=$((SECONDS - started))
verdict='no first screen'
[ ! -e "$signal" ] || verdict="first screen: $(cat "$signal")"
sleep 3
alive=ended
if kill -0 "$app" 2>/dev/null; then alive=alive; fi
take_screenshot "$results/$name.png" || echo "no screenshot of $name"
errors=$(grep -cE '^(Exception|Caused by|java\.lang\.|[a-z.]+\.[A-Z][A-Za-z]*(Error|Exception))' "$log" || true)
frames=$(grep -c 'FPS' "$log" || true)
echo "| $name | $verdict | ${waited}s | $alive | $errors error lines | $frames FPS lines |" | tee -a "$results/results.md"
echo "::group::Output of $name, started as $program"
head -c 6000 "$log"
echo
find "$home" -mindepth 1 -maxdepth 4 | head -n 20
echo '::endgroup::'
