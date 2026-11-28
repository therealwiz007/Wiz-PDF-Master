import json,sys
en=json.load(open('en.json')); keys=list(en)[:171]
def save(lang,vals):
    assert len(vals)==171,(lang,len(vals))
    json.dump(dict(zip(keys,vals)),open(f'{lang}.json','w'),ensure_ascii=False,indent=1)
