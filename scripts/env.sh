#!/usr/bin/env bash
# Shared toolchain setup for YouthCampRegistrationApp scripts.

if [[ -z "${JAVA_HOME:-}" || ! -x "${JAVA_HOME}/bin/java" ]]; then
  if [[ -x "$HOME/.local/jdks/jdk-25.0.5.1+2/Contents/Home/bin/java" ]]; then
    export JAVA_HOME="$HOME/.local/jdks/jdk-25.0.5.1+2/Contents/Home"
  fi
fi

if [[ -n "${JAVA_HOME:-}" ]]; then
  export PATH="$JAVA_HOME/bin:$PATH"
fi

if ! command -v mvn >/dev/null 2>&1; then
  if [[ -x "$HOME/.local/maven/apache-maven-3.10.3/bin/mvn" ]]; then
    export PATH="$HOME/.local/maven/apache-maven-3.10.3/bin:$PATH"
  fi
fi

if ! command -v java >/dev/null 2>&1; then
  echo "Java 25 LTS was not found. Install JDK 25 and set JAVA_HOME."
  exit 1
fi

if ! command -v mvn >/dev/null 2>&1; then
  echo "Maven was not found. Install Maven or add it to PATH."
  exit 1
fi
