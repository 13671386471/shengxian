import re, json, os
root="ruoyi-ui3/src/views/biz"
out={}
for dp,_,fs in os.walk(root):
    for fn in fs:
        if not fn.endswith(".vue"): continue
        p=os.path.join(dp,fn)
        s=open(p,encoding="utf-8").read()
        key=p[len("ruoyi-ui3/src/views/"):].replace("/index.vue","")
        cols=[x for x in re.findall(r'<el-table-column[^>]*label="([^"]+)"',s)]
        forms=[x for x in re.findall(r'<el-form-item[^>]*label="([^"]+)"',s)]
        descs=[x for x in re.findall(r'<el-descriptions-item[^>]*label="([^"]+)"',s)]
        btns=re.findall(r'<el-button[^>]*>([^<>{]+)</el-button>',s)
        btns=[b.strip() for b in btns if b.strip() and len(b.strip())<16]
        dlg=re.findall(r'<el-dialog[^>]*title="([^"]+)"',s)
        divs=re.findall(r'<el-divider[^>]*>([^<]+)</el-divider>',s)
        api=re.findall(r'import\s*\{([^}]+)\}\s*from\s*[\'\"]@/api/biz/([^\'\"]+)',s)
        out[key]={"cols":list(dict.fromkeys(cols)),"forms":list(dict.fromkeys(forms)),
                  "descs":list(dict.fromkeys(descs)),"btns":list(dict.fromkeys(btns)),
                  "dialogs":dlg,"dividers":[d.strip() for d in divs],
                  "api":[{"fns":[x.strip() for x in a.split(",")],"mod":b} for a,b in api]}
json.dump(out,open("/tmp/pages_meta.json","w",encoding="utf-8"),ensure_ascii=False,indent=1)
print("pages",len(out))
for k,v in out.items(): print(k,"| cols:",",".join(v["cols"][:12]),"| btns:",",".join(v["btns"][:8]))
