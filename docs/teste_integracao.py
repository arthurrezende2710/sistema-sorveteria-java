import subprocess,tempfile,urllib.request,urllib.parse,urllib.error,json,time,datetime
from pathlib import Path
with tempfile.TemporaryDirectory() as d:
 def start():
  p=subprocess.Popen(['java','-cp',str(Path(__file__).resolve().parents[1]/'out'),'ApiServer','18765',d],stdout=subprocess.PIPE,stderr=subprocess.PIPE);time.sleep(.6);return p
 p=start(); results=[]
 def call(method,path,**kw):
  try:
   with urllib.request.urlopen(urllib.request.Request('http://127.0.0.1:18765'+path,data=urllib.parse.urlencode(kw).encode() if method in ['POST','PATCH'] else None,method=method),timeout=5) as r:return r.status,json.load(r)
  except urllib.error.HTTPError as e:return e.code,json.load(e)
 def check(name,cond):
  assert cond,name;results.append(name+' — OK')
 try:
  st,a=call('POST','/produtos',nome='Chocolate',tipo='PICOLE',preco='5.00',quantidade=7);id=a['id'];check('Cadastro HTTP 201',st==201)
  check('Consulta individual',call('GET','/produtos/'+id)[1]['quantidade']==7)
  st,v=call('POST','/vendas',produtoId=id,quantidade=2,forma='DINHEIRO',valorPago=20);check('Venda dinheiro e troco',st==201 and v['troco']==10)
  check('Baixa e alerta',call('GET','/produtos')[1][0]['estoqueBaixo'] and call('GET','/produtos')[1][0]['quantidade']==5)
  check('Rejeicao sem estoque',call('POST','/vendas',produtoId=id,quantidade=6,forma='PIX')[0]==400)
  check('Rejeicao pagamento insuficiente',call('POST','/vendas',produtoId=id,quantidade=1,forma='DINHEIRO',valorPago=1)[0]==400)
  check('Saldo inalterado apos rejeicoes',call('GET','/produtos/'+id)[1]['quantidade']==5)
  check('Venda Pix',call('POST','/vendas',produtoId=id,quantidade=1,forma='PIX')[0]==201)
  check('Reposicao',call('PATCH','/produtos/'+id+'/estoque',quantidade=3)[1]['quantidade']==7)
  check('Reposicao invalida',call('PATCH','/produtos/'+id+'/estoque',quantidade=0)[0]==400)
  st,r=call('GET','/relatorios/fechamento?data='+datetime.date.today().isoformat());check('Fechamento e ranking',st==200 and r['totalDinheiro']==10 and r['totalPix']==5 and r['faturamentoTotal']==15 and r['totalItensVendidos']==3 and r['ranking'][0]['quantidade']==3)
  check('Data sem vendas',call('GET','/relatorios/fechamento?data=2000-01-01')[1]['faturamentoTotal']==0)
  check('Preco invalido',call('POST','/produtos',nome='X',tipo='MASSA',preco='0.001',quantidade=1)[0]==400)
  check('CSV gravados',all(Path(d,f).exists() for f in ['produtos.csv','vendas.csv']))
  p.terminate();p.wait();p=start();check('Persistencia apos reinicio',call('GET','/produtos/'+id)[1]['quantidade']==7 and len(call('GET','/vendas')[1])==2)
  cli=subprocess.run(['java','-cp',str(Path(__file__).resolve().parents[1]/'out'),'Main','http://127.0.0.1:18765'],input='2\n0\n',text=True,capture_output=True,timeout=10);check('CLI via HTTP', 'HTTP 200' in cli.stdout and 'Chocolate' in cli.stdout)
 finally:p.terminate();p.wait()
 Path(__file__).with_name('testes.txt').write_text('\n'.join(results)+'\n',encoding='utf8');print('\n'.join(results))
