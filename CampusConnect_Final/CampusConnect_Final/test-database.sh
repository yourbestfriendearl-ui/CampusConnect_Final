#!/bin/sh
set -eu
cd "$(dirname "$0")"
sh setup-driver.sh
sh build.sh
java -cp "build/classes:lib/*" campusconnect.test.DatabaseTest
