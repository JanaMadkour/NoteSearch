# NoteSearch — Simple TF-IDF Search Engine in Java

This is a lightweight search engine that indexes `.txt` notes and ranks 
results using TF-IDF.  
You can run queries and get the most relevant snippets back.

## Run

```bash
# Index all .txt files in the notes/ folder
mvn -q exec:java -Dexec.mainClass=com.jana.search.Main -Dexec.args="index 
notes/ notes.index"

# Run a search query (e.g., "hash tables")
mvn -q exec:java -Dexec.mainClass=com.jana.search.Main -Dexec.args='query 
notes.index "hash tables" 5'


