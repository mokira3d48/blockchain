build:
	javac -d bin -cp 'lib/*' -sourcepath . App.java

run:
	java -cp 'bin:lib/*' App
