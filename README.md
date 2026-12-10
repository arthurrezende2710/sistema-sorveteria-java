# Sistema de Controle de Vendas e Estoque de Sorvetes — TP5
Java 17 ou superior, sem dependências externas. Abra a pasta no IntelliJ ou use dois terminais PowerShell na raiz do projeto.

## Compilar e executar
```powershell
mkdir out
javac --release 17 -encoding UTF-8 -d out src/*.java
java -cp out ApiServer
```
Deixe o servidor aberto. Em outro terminal, na mesma pasta:
```powershell
java -cp out Main
```
A API usa 127.0.0.1:8080. Para mudar a porta: `java -cp out ApiServer 8081` e `java -cp out Main http://127.0.0.1:8081`.
Cadastre um produto, consulte e copie seu UUID, registre uma venda e consulte o fechamento na data atual. O cliente exibe JSON e status HTTP. Os arquivos data/produtos.csv e data/vendas.csv são criados nas primeiras gravações; mantenha a pasta para preservar os dados. Não execute dois servidores sobre a mesma pasta.

## API
POST /produtos: nome, tipo (PICOLE/MASSA), preco, quantidade
GET /produtos; GET /produtos/{id}
POST /vendas: produtoId, quantidade, forma (DINHEIRO/PIX), valorPago (dinheiro)
GET /vendas
PATCH /produtos/{id}/estoque: quantidade positiva
GET /relatorios/fechamento?data=AAAA-MM-DD
Entradas POST/PATCH: application/x-www-form-urlencoded; saídas JSON. Status 200, 201, 400, 404, 500.

## Limites
Papéis conceituais, sem autenticação (MVP individual). Reposição é hipótese do TP4, não mudança confirmada. Uma venda contém um produto e quantidade. CSV não oferece transação entre arquivos em caso de queda abrupta; há tentativa de rollback em erro de gravação. API local, sem TLS. Testes executados em JDK 21 com compilação --release 17. Consulte docs/testes.txt.
