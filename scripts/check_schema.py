"""Compare explicit and default entity column names against the SQL dump without executing it."""
import re
from pathlib import Path

root = Path(__file__).resolve().parents[1]
sql = (root / 'database/cotizarte_bigint.sql').read_text()
tables = {name: set(re.findall(r'^  `(\w+)`', ddl, re.M))
          for name, ddl in re.findall(r'CREATE TABLE `(\w+)` \((.*?)\n\) ENGINE', sql, re.S)}
entities = {}
for path in (root / 'backend/src/main').rglob('*Entity.java'):
    text = path.read_text()
    table = re.search(r'@Table\(name\s*=\s*"(\w+)"', text)[1]
    columns = set()
    for annotations, field in re.findall(r'((?:\s*@[^\n]+)*)\s+private [\w<>]+ (\w+);', text):
        name = re.search(r'@(?:Join)?Column\(name\s*=\s*"(\w+)"', annotations)
        columns.add(name[1] if name else re.sub('[A-Z]', lambda m: '_'+m[0].lower(), field))
    entities[table] = columns

if tables != entities or len(tables) != 17:
    for table in sorted(tables.keys() | entities.keys()):
        diff = tables.get(table, set()) ^ entities.get(table, set())
        if diff:
            print(table, sorted(diff))
    raise SystemExit('Entity and SQL names differ')
print(f'{len(tables)} tables, {sum(map(len, tables.values()))} columns matched by name')
