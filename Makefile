JAVAC := javac
JAR := jar

SRC_DIR := src
BUILD_DIR := build
DIST_DIR := dist
JAR_FILE := $(DIST_DIR)/app.jar

SOURCES := $(shell find $(SRC_DIR) -name '*.java')

.PHONY: all clean rebuild

all: $(JAR_FILE)

$(JAR_FILE): $(SOURCES)
	mkdir -p $(BUILD_DIR) $(DIST_DIR)
	$(JAVAC) -d $(BUILD_DIR) $(SOURCES)
	$(JAR) cf $(JAR_FILE) -C $(BUILD_DIR) .

clean:
	rm -rf $(BUILD_DIR) $(DIST_DIR)

rebuild: clean all
