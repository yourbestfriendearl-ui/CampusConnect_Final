#!/bin/sh
set -eu
cd "$(dirname "$0")"
sh build.sh
java -cp build/classes campusconnect.test.ServiceTest
java -cp build/classes campusconnect.test.RegressionTest
