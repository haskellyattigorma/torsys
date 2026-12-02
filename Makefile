JAVAC := javac
JAR := jar

SRC_DIR := src/main/java
BUILD_DIR := build
DIST_DIR := dist
JAR_FILE := $(DIST_DIR)/app.jar
MAIN_CLASS := Main
JAVAFX_CLASSPATH := $(JAVA_FX_LIB)/javafx.base:$(JAVA_FX_LIB)/javafx.graphics:$(JAVA_FX_LIB)/javafx.controls

SOURCES := $(shell find $(SRC_DIR) -name '*.java')

.PHONY: all clean rebuild

all: $(JAR_FILE)

$(JAR_FILE): $(SOURCES)
	@test -n "$(JAVA_FX_LIB)" || (echo "JAVA_FX_LIB is not set; use the configured Nix development shell." >&2; exit 1)
	@test -d "$(JAVA_FX_LIB)/javafx.controls" || (echo "JavaFX classes not found under: $(JAVA_FX_LIB)" >&2; exit 1)
	mkdir -p $(BUILD_DIR) $(DIST_DIR)
	$(JAVAC) -classpath "$(JAVAFX_CLASSPATH)" -d "$(BUILD_DIR)" $(SOURCES)
	$(JAR) cfe $(JAR_FILE) $(MAIN_CLASS) -C $(BUILD_DIR) .

clean:
	rm -rf $(BUILD_DIR) $(DIST_DIR)

rebuild: clean all
