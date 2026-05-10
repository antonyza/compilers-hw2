all: compile

compile:
	java -jar ../jtb133di.jar -te minijava.jj
	java -jar ../javacc5.jar minijava-jtb.jj
	javac Main.java

clean:
	rm -rf syntaxtree visitor JavaCharStream.java MiniJavaParser*.java ParseException.java Token*.java minijava-jtb.jj *~
	find . -name "*.class" -type f -delete

