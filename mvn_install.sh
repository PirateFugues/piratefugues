#!/bin/bash

set -e

(cd ../../tensor; mvn install -Dmaven.test.skip=true)
(cd ../../bridge; mvn install -Dmaven.test.skip=true)
(cd ../../sophus; mvn install -Dmaven.test.skip=true)

(cd ../midi; mvn install)
(cd ../notation; mvn install)

mvn install
