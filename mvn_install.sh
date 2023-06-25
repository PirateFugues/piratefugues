#!/bin/bash

set -e

(cd ../../tensor; mvn install -Dmaven.test.skip=true)
(cd ../../bridge; mvn install -Dmaven.test.skip=true)
(cd ../../sophus; mvn install -Dmaven.test.skip=true)

cd ..

cd midi
mvn install
cd ..

cd notation
mvn install
cd ..

cd piratefugues
mvn install
