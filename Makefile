# ForgeGradle 3 / Gradle 5.6.4 needs Java 8.
# Override with: make JAVA8_HOME=/path/to/jdk8
JAVA8_HOME ?= /usr/lib/jvm/java-8-openjdk-amd64
GRADLE := JAVA_HOME=$(JAVA8_HOME) ./gradlew

.PHONY: build clean run

build:
	$(GRADLE) build
	@ls build/libs/*.jar

run:
	$(GRADLE) runClient

clean:
	$(GRADLE) clean
