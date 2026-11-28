"""Host-only content/SQLite checks. This does not compile Kotlin or execute Room."""
from pathlib import Path
import json
import re
import sqlite3
from collections import Counter

root = Path(__file__).resolve().parents[1]
seed = json.loads((root / 'app/src/main/assets/learning_content.json').read_text())
objects = {row['id']: row for row in seed['objects']}
assert len(objects) == len(seed['objects']) == 8
questions = seed['questions']
assert len(questions) == len({q['id'] for q in questions}) == 24
for q in questions:
    assert q['objectId'] in objects and objects[q['objectId']]['topic'] == q['topic']
    assert len(q['options']) == len(set(q['options'])) == 4
    assert 0 <= q['correctIndex'] < 4 and q['explanation'].strip()
    assert q['sourceUrl'].startswith('https://')
assert set(Counter((q['topic'], q['difficulty']) for q in questions).values()) == {4}
print('PASS: JSON integrity, foreign references, options and all six question pools')

sql_source = (root / 'app/src/main/java/au/edu/jcu/shiruichen/starlitatlas/data/local/LearningDao.kt').read_text()
queries = re.findall(r'@Query\(\s*"([^"\n]+)"\s*\)', sql_source)
db = sqlite3.connect(':memory:')
db.execute('PRAGMA foreign_keys=ON')
db.executescript('''
CREATE TABLE celestial_object(id TEXT PRIMARY KEY, name TEXT, topic TEXT, summary TEXT, sourceUrl TEXT);
CREATE TABLE quiz_question(id TEXT PRIMARY KEY, objectId TEXT REFERENCES celestial_object(id), topic TEXT, difficulty TEXT, prompt TEXT, options TEXT, correctIndex INTEGER, explanation TEXT, sourceUrl TEXT);
CREATE TABLE quiz_attempt(sessionId TEXT PRIMARY KEY, topic TEXT, difficulty TEXT, completedAt INTEGER, questionCount INTEGER, correctCount INTEGER, durationSeconds INTEGER);
CREATE TABLE answer_record(sessionId TEXT REFERENCES quiz_attempt(sessionId) ON DELETE CASCADE, questionId TEXT, position INTEGER, prompt TEXT, selected TEXT, correctAnswer TEXT, explanation TEXT, correct INTEGER, PRIMARY KEY(sessionId, questionId));
''')
for row in seed['objects']:
    db.execute('INSERT INTO celestial_object VALUES(:id,:name,:topic,:summary,:sourceUrl)', row)
for row in questions:
    db.execute('INSERT INTO quiz_question VALUES(:id,:objectId,:topic,:difficulty,:prompt,:options,:correctIndex,:explanation,:sourceUrl)', {**row, 'options': json.dumps(row['options'])})
db.commit()
for query in queries:
    db.execute(query, {'topic':'PLANETS','difficulty':'EASY','ids':questions[0]['id'],'id':'none'}).fetchall()
summary = next(q for q in queries if 'AS attempts' in q)
assert db.execute(summary).fetchone() == (0,0,0,0)
for _ in range(2):
    result = db.execute("INSERT OR IGNORE INTO quiz_attempt VALUES('session','PLANETS','EASY',100,4,3,60)")
    if result.rowcount:
        for i in range(4): db.execute('INSERT INTO answer_record VALUES(?,?,?,?,?,?,?,?)', ('session',str(i),i,'Q','A','A','Why',i<3))
db.commit()
assert db.execute(summary).fetchone() == (1,4,3,60)
assert db.execute('SELECT COUNT(*) FROM answer_record').fetchone()[0] == 4
try:
    with db:
        db.execute("INSERT INTO quiz_attempt VALUES('rollback','PLANETS','EASY',200,1,0,10)")
        db.execute("INSERT INTO answer_record VALUES('missing-parent','q',0,'Q','A','A','Why',1)")
except sqlite3.IntegrityError:
    pass
else:
    raise AssertionError('Missing foreign-key parent must fail')
assert db.execute("SELECT COUNT(*) FROM quiz_attempt WHERE sessionId='rollback'").fetchone()[0] == 0
db.execute("DELETE FROM quiz_attempt WHERE sessionId='session'")
assert db.execute('SELECT COUNT(*) FROM answer_record').fetchone()[0] == 0
print('PASS: all actual LearningDao SELECT strings execute against the host test schema')
print('PASS: aggregate totals, duplicate insertion, transaction rollback and cascading deletion in SQLite')
print('NOT RUN: Android compilation, JVM JUnit, generated Room implementation or Compose tests')
