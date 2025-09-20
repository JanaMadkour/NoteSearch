# Product Requirements Document (PRD) — NoteSearch

## 1. Problem Statement
Students and professionals often have many `.txt` notes but no quick way 
to search them intelligently. Traditional text search misses context and 
ranking.

## 2. Goals
- Index plain-text notes automatically.
- Provide ranked results using TF-IDF (term frequency–inverse document 
frequency).
- Display the most relevant snippet for each result.

## 3. Non-Goals
- Full web-scale search.
- Advanced NLP (semantic embeddings).

## 4. Users
- Students who want to quickly find concepts in lecture notes.
- Professionals organizing meeting notes.

## 5. Features
- **Indexing**: Convert `.txt` files into an index.
- **Querying**: Run keyword queries.
- **Ranking**: Rank results using TF-IDF scoring.
- **Snippet Preview**: Show most relevant line.

## 6. Success Metrics
- Search time < 1 second for small datasets.
- Accuracy: top-1 result is relevant >80% of the time in testing.

## 7. Future Enhancements
- Semantic search using embeddings.
- Web/GUI interface.
- Support for PDFs/Word docs.

