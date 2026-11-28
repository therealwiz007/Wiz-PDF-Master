import sys
for n in sys.argv[1:]:
    exec(compile(open(n + '.py', encoding='utf-8').read(), n + '.py', 'exec'), {'__name__': '__main__'})
    print('built', n)
