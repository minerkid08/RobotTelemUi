set -eou pipefail
./gradlew :TelemetryUi:testJar
java -cp kotlin-stdlib.jar:TelemetryUi/build/libs/TelemetryUi-tests.jar com.minerkid08.telemetryui.MainKt
