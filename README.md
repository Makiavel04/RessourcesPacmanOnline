javadoc -d doc -cp "lib/json-20231013.jar" -sourcepath src -subpackages pacman.online.commun 
javac -cp "lib/json-20231013.jar" -d bin $(find src -name "*.java")
jar cvf pacman-online-commun.jar -C bin . -C src . -C doc .