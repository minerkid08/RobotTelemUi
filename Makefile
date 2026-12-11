build:
	./gradlew :TelemetryUi:testJar

run: build
	java -cp kotlin-stdlib.jar:TelemetryUi/build/libs/TelemetryUi-tests.jar com.minerkid08.telemetryui.MainKt

jrun: build
	java -cp kotlin-stdlib.jar:TelemetryUi/build/libs/TelemetryUi-tests.jar com.minerkid08.telemetryui.JTest
