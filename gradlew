#!/usr/bin/env sh

#
# Copyright 2015 the original author or authors.
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License. 
# You may obtain a copy of the License at
#
#      https://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS, 
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#

#*****************************************************************************
#
#   Gradle start up script for UN*X
#
#*****************************************************************************

# Attempt to set APP_HOME
# Resolve links: $0 may be a link
PRG="$0"
# Need this for relative symlinks.
while [ -h "$PRG" ] ; do
    ls=`ls -ld "$PRG"`
    link=`expr "$ls" : '.*-> \(.*\)$'`
    if expr "$link" : '/.*' > /dev/null; then
        PRG="$link"
    else
        PRG=`dirname "$PRG"`"/$link"
    fi
done
SAVED="`pwd`"
cd "`dirname \"$PRG\"`/" >/dev/null
APP_HOME="`pwd -P`"
cd "$SAVED" >/dev/null

APP_NAME="Gradle"
APP_BASE_NAME=`basename "$0"`

# Add default JVM options here. You can also use JAVA_OPTS and GRADLE_OPTS to pass any JVM options to this script.
DEFAULT_JVM_OPTS=''

# Use the maximum available, or set MAX_FD != -1 to use that value.
MAX_FD="maximum"

# For Cygwin, ensure paths are in UNIX format before anything is touched.
if $cygwin ; then
    [ -n "$APP_HOME" ] &&
        APP_HOME=`cygpath --unix "$APP_HOME"`
    [ -n "$JAVA_HOME" ] &&
        JAVA_HOME=`cygpath --unix "$JAVA_HOME"`
    [ -n "$CLASSPATH" ] &&
        CLASSPATH=`cygpath --path --unix "$CLASSPATH"`
fi

# Locate a JDK installation directory which is used to run the IDE.
# Try (in order):
#
# 1. JAVA_HOME
# 2. JDK_HOME
# 3. JRE_HOME
# 4. java in the path
#
if [ -z "$JAVA_HOME" ] && [ -d "/usr/lib/jvm/java-8-openjdk-amd64" ] ; then
    JAVA_HOME="/usr/lib/jvm/java-8-openjdk-amd64"
fi
if [ -z "$JAVA_HOME" ] && [ -d "/usr/lib/jvm/java-11-openjdk-amd64" ] ; then
    JAVA_HOME="/usr/lib/jvm/java-11-openjdk-amd64"
fi
if [ -z "$JAVA_HOME" ] && [ -d "/usr/lib/jvm/java-17-openjdk-amd64" ] ; then
    JAVA_HOME="/usr/lib/jvm/java-17-openjdk-amd64"
fi
if [ -z "$JAVA_HOME" ] && [ -d "/usr/lib/jvm/java-21-openjdk-amd64" ] ; then
    JAVA_HOME="/usr/lib/jvm/java-21-openjdk-amd64"
fi

# OS specific support.
cygwin=false
darwin=false
case "`uname`" in
    CYGWIN*)
        cygwin=true
        ;;
    Darwin*)
        darwin=true
        ;;
esac

if [ -z "$JAVA_HOME" ] ; then
    if [ -n "$JDK_HOME" ] ; then
        echo "Warning: JDK_HOME is deprecated, please use JAVA_HOME" >&2
        JAVA_HOME="$JDK_HOME"
    fi
fi
if [ -z "$JAVA_HOME" ] ; then
    if [ -n "$JRE_HOME" ] ; then
        echo "Warning: JRE_HOME is deprecated, please use JAVA_HOME" >&2
        JAVA_HOME="$JRE_HOME"
    fi
fi
if [ -z "$JAVA_HOME" ] ; then
    if $darwin ;
    then
        if [ -x '/usr/libexec/java_home' ] ; then
            JAVA_HOME=`/usr/libexec/java_home`
        elif [ -d "/System/Library/Frameworks/JavaVM.framework/Versions/CurrentJDK/Home" ]; then
            JAVA_HOME="/System/Library/Frameworks/JavaVM.framework/Versions/CurrentJDK/Home"
        fi
    else
        JAVA_PATH=`which java 2>/dev/null`
        if [ -n "$JAVA_PATH" ] ; then
            JAVA_PATH=`readlink -f "$JAVA_PATH" 2>/dev/null`
            if [ -n "$JAVA_PATH" ] ; then
                JAVA_HOME=`dirname "$JAVA_PATH" 2>/dev/null`
                JAVA_HOME=`dirname "$JAVA_HOME" 2>/dev/null`
            fi
        fi
    fi
fi
if [ -z "$JAVA_HOME" ] ; then
    echo "Error: JAVA_HOME is not set and no 'java' command could be found in your PATH." >&2
    echo >&2
    echo "Please set the JAVA_HOME variable in your environment to match the" >&2
    echo "location of your Java installation." >&2
    exit 1
fi

# Set-up variables
#
# GRADLE_HOME is the root of the Gradle installation
if [ -z "$GRADLE_HOME" ] ; then
    GRADLE_HOME="$APP_HOME/gradle"
fi
export GRADLE_HOME

# GRADLE_OPTS is used to pass options to Gradle.
if [ -z "$GRADLE_OPTS" ] ; then
    GRADLE_OPTS=""
fi
export GRADLE_OPTS

# CLASSPATH is used to determine the classpath for the Gradle client VM.
if [ -z "$CLASSPATH" ] ; then
    CLASSPATH="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"
fi
export CLASSPATH

# Determine the Java command to use to start the JVM.
if [ -n "$JAVA_HOME" ] ; then
    if [ -x "$JAVA_HOME/jre/sh/java" ] ; then
        # IBM's JDK on AIX uses strange locations for the executables
        JAVACMD="$JAVA_HOME/jre/sh/java"
    else
        JAVACMD="$JAVA_HOME/bin/java"
    fi
    if [ ! -x "$JAVACMD" ] ; then
        die "Error: JAVA_HOME is not defined correctly."
    fi
else
    JAVACMD="java"
fi

# Increase the maximum number of open files
if [ "$MAX_FD" != "0" ] ; then
    if [ "$MAX_FD" = "maximum" -o "$MAX_FD" = "max" ] ; then
        # Use the maximum available, or set MAX_FD != -1 to use that value.
        MAX_FD_LIMIT=`ulimit -H -n`
        if [ $? -eq 0 ] ; then
            if [ "$MAX_FD_LIMIT" != 'unlimited' ] ; then
                ulimit -n "$MAX_FD_LIMIT"
            fi
        fi
    else
        ulimit -n "$MAX_FD"
    fi
fi

# For Darwin, add options to specify how the application appears in the dock
if $darwin;
then
    GRADLE_OPTS="$GRADLE_OPTS \"-Xdock:name=$APP_NAME\" \"-Xdock:icon=$APP_HOME/media/gradle.icns\""
fi

# For Cygwin, switch paths to Windows format before running java
if $cygwin;
then
    APP_HOME=`cygpath --path --windows "$APP_HOME"`
    JAVA_HOME=`cygpath --path --windows "$JAVA_HOME"`
    CLASSPATH=`cygpath --path --windows "$CLASSPATH"`
    CYGHOME=`cygpath --path --windows "$HOME"`
fi

# Split up the JVM options only if the variable is not quoted
if [ -z "${JVM_OPTS_QUOTED}" ] ; then
    JVM_OPTS=($DEFAULT_JVM_OPTS $JAVA_OPTS $GRADLE_OPTS)
fi
JVM_OPTS[${#JVM_OPTS[*]}]="-Dorg.gradle.appname=$APP_BASE_NAME"

# Execute Gradle
exec "$JAVACMD" "${JVM_OPTS[@]}" -classpath "$CLASSPATH" org.gradle.wrapper.GradleWrapperMain "$@"
