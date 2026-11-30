#!/usr/bin/env bash
# FraudShield Maven Wrapper Script
set -e

DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" >/dev/null 2>&1 && pwd )"
PROJECT_ROOT="$DIR"
if [ ! -d "$PROJECT_ROOT/.m2" ]; then
    PROJECT_ROOT="$(dirname "$DIR")"
fi

if [ -z "$JAVA_HOME" ]; then
    if [ -d "/Library/Java/JavaVirtualMachines/temurin-25.jdk/Contents/Home" ]; then
        export JAVA_HOME="/Library/Java/JavaVirtualMachines/temurin-25.jdk/Contents/Home"
    elif [ -d "/opt/homebrew/opt/openjdk" ]; then
        export JAVA_HOME="/opt/homebrew/opt/openjdk"
    fi
fi

MAVEN_HOME="/Users/hemachandra/.local/apache-maven-3.9.9"
if [ ! -d "$MAVEN_HOME" ]; then
    echo "Maven not found at $MAVEN_HOME"
    exit 1
fi

export PATH="$MAVEN_HOME/bin:$JAVA_HOME/bin:$PATH"
LOCAL_REPO="$PROJECT_ROOT/.m2/repository"

exec "$MAVEN_HOME/bin/mvn" -Dmaven.repo.local="$LOCAL_REPO" "$@"
