@echo off

REM This command file is used to initiate a build
REM This build file is intended to be completely independent of the target
REM machine configuration and makes no assumptions about directory structure
REM above where it is run.
REM Usage : antmake [target name]

setlocal

if "%JAVA_HOME%" == "" goto javahomeerror
if "%JRE_HOME%" == "" (
    if exist %JAVA_HOME%\jre (
	set JRE_HOME=%JAVA_HOME%\jre
	echo Using JRE_HOME = %JAVA_HOME%\jre
    ) else (
	goto jrehomeerror
    )
)
if "%ANT_HOME%"  == "" goto anthomeerror

SET PATH=%PATH%;
SET TOOLS_HOME=.\buildtools
SET BUILDFILE=%TOOLS_HOME%\conf\build.xml

REM Notice override of CLASSPATH

SET CLASSPATH=
SET CLASSPATH=%ANT_HOME%\lib\ant.jar
SET CLASSPATH=%CLASSPATH%;%ANT_HOME%\lib\optional.jar
SET CLASSPATH=%CLASSPATH%;%ANT_HOME%\lib\ant-launcher.jar
SET CLASSPATH=%CLASSPATH%;%TOOLS_HOME%\lib\mail.jar
SET CLASSPATH=%CLASSPATH%;%TOOLS_HOME%\lib\activation.jar

REM Uncomment the next line when we are ready for unit tests
REM SET CLASSPATH=%CLASSPATH%;%ANT_HOME%\lib\junit.jar

if exist %JAVA_HOME%\lib\tools.jar set CLASSPATH=%CLASSPATH%;%JAVA_HOME%\lib\tools.jar
if exist %JAVA_HOME%\lib\classes.zip set CLASSPATH=%CLASSPATH%;%JAVA_HOME%\lib\classes.zip
if exist ..\..\jsyncmanager\dist\jsyncmanager-api.jar set CLASSPATH=%CLASSPATH%;..\..\jsyncmanager\dist\jsyncmanager-api.jar
if not exist extlib mkdir extlib

%JRE_HOME%\bin\java.exe -Dbasedir=. -Dant.home=%ANT_HOME% org.apache.tools.ant.Main -buildfile %BUILDFILE% %1 %2 %3 %4 %5 %6 %7 %8 %9 

goto end

REM -----------ERROR-------------
:javahomeerror
echo ERROR: JAVA_HOME not found in your environment.
echo Please, set the JAVA_HOME variable in your environment to match the
echo location of the Java Virtual Machine (compiler) you want to use.
goto end

REM -----------ERROR-------------
:jrehomeerror
echo ERROR: JRE_HOME not found in your environment.
echo Please, set the JRE_HOME variable in your environment to match the
echo location of the Java Virtual Machine (run-time) you want to use.
goto end

REM -----------ERROR-------------
:anthomeerror
echo ERROR: ANT_HOME not found in your environment.
echo Please, set the ANT_HOME variable in your environment to match the
echo location of the Jakarta ANT installation you want to use.
echo Note: The location should have lib as a sub-directory.
goto end

:end

endlocal
