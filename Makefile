all:
	javac *.java

run:
	java Controller

run-text:
	java Controller text

clean:
	rm -f *.class
