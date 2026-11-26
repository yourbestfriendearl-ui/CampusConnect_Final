#!/bin/sh
set -eu
cd "$(dirname "$0")"
sh setup-driver.sh
[ -f dist/CampusConnect_Final.jar ] || sh build.sh
java -jar dist/CampusConnect_Final.jar "$@"
