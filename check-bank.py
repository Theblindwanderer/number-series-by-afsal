#!/usr/bin/env python3
"""Checks a question bank before it ships. Usage: python3 check-bank.py bank.json"""
import json, sys, collections

path = sys.argv[1] if len(sys.argv) > 1 else 'assets/questions_en.json'
data = json.load(open(path, encoding='utf-8'))
qs = data['questions'] if isinstance(data, dict) else data
problems = []

ids = collections.Counter(q.get('id') for q in qs)
for k, v in ids.items():
    if v > 1: problems.append('duplicate id: %s' % k)

for i, q in enumerate(qs):
    tag = q.get('id', '#%d' % i)
    if len(q.get('options', [])) != 4: problems.append('%s: %d options' % (tag, len(q.get('options', []))))
    ai = q.get('answer_index')
    if not isinstance(ai, int) or ai < 0 or ai > 3: problems.append('%s: answer_index %r' % (tag, ai))
    for f in ('question', 'logic', 'exam'):
        if not q.get(f): problems.append('%s: empty %s' % (tag, f))
    if not isinstance(q.get('year'), int): problems.append('%s: year %r' % (tag, q.get('year')))

print('questions:', len(qs))
print('exams:', collections.Counter(q.get('exam') for q in qs).most_common())
print('years:', sorted(collections.Counter(q.get('year') for q in qs).items()))
print('problems:', len(problems))
for p in problems[:40]: print('  ', p)
sys.exit(1 if problems else 0)
