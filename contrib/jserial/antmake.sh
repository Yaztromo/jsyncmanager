#! /bin/sh

# This command file is used to initiate a build
# This build file is intended to be completely independent of the target
# machine configuration and makes no assumptions about directory structure
# above where it is run.
# Usage : antmake [target name]

if ! test $JAVA_HOME; then
 echo "ERROR: JAVA_HOME not found in your environment."
 echo "Please, set the JAVA_HOME variable in your environment to match the"
 echo "location of the Java Virtual Machine (compiler) you want to use."
 exit 0
fi

if ! test $JRE_HOME; then
 echo "ERROR: JRE_HOME not found in your environment."
 echo "Please, set the JRE_HOME variable in your environment to match the"
 echo "location of the Java Virtual Machine (run-time) you want to use."
 if [ -e $JAVA_HOME/jre ]; then
 	echo "Default being set to $JAVA_HOME/jre"
	export JRE_HOME=$JAVA_HOME/jre
 else
 	exit 0
 fi
fi

if ! test $ANT_HOME; then
 echo "ERROR: ANT_HOME not found in your environment."
 echo "Please, set the ANT_HOME variable in your environment to match the"
 echo "location of the Jakarta ANT installation you want to use."
 echo "Note: The location should have lib as a sub-directory."
 exit 0
fi

#if ! test $TOOLS_HOME, then
# echo "ERROR: TOOLS_PATH not found in your environment."
# exit 0
#fi

#if ! test $BUILDFILE, then
# echo "ERROR: BUILDFILE not found in your environment."
# exit 0
#fi

export PATH=$PATH
export TOOLS_HOME=./buildtools
export BUILDFILE=$TOOLS_HOME/conf/build.xml

# Notice override of CLASSPATH
export CLASSPATH=$ANT_HOME/lib/ant.jar:$ANT_HOME/lib/optional.jar:$ANT_HOME/lib/ant-launcher.jar:$TOOLS_HOME/lib/mail.jar:$TOOLS_HOME/lib/activation.jar

if [ -e $JAVA_HOME/lib/tools.jar ]; then
  export CLASSPATH=$CLASSPATH:$JAVA_HOME/lib/tools.jar
fi

if [ -e $JAVA_HOME/lib/classes.zip ]; then
  export CLASSPATH=$CLASSPATH:$JAVA_HOME/lib/classes.zip
fi

if [ -e $JAVA_HOME/lib/comm.jar ]; then
  export CLASSPATH=$CLASSPATH:$JAVA_HOME/lib/comm.jar
fi

if [ -e ../../jsyncmanager/dist/jsyncmanager-api.jar ]; then
  export CLASSPATH=$CLASSPATH:../../jsyncmanager/dist/jsyncmanager-api.jar
fi

if [ ! -e extlib ]; then
   mkdir extlib
fi

$JRE_HOME/bin/java -Dbasedir=. -Dant.home=$ANT_HOME org.apache.tools.ant.Main \
-buildfile $BUILDFILE $1 $2 $3 $4 $5 $6 $7 $8 $9 

exit 1
