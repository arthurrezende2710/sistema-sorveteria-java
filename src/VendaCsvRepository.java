import java.math.*;
import java.nio.file.*;
import java.io.*;
import java.time.*;
import java.util.*;
import java.util.stream.*;

class VendaCsvRepository {
  final Path arquivo;
  VendaCsvRepository(Path arquivo){this.arquivo=arquivo;}
  List<Venda> listar(){try{if(!Files.exists(arquivo))return new ArrayList<>();List<Venda> out=new ArrayList<>();for(String line:Files.readAllLines(arquivo)){if(line.isBlank())continue;List<String> x=CsvUtil.lerLinha(line);out.add(new Venda(UUID.fromString(x.get(0)),LocalDateTime.parse(x.get(1)),UUID.fromString(x.get(2)),x.get(3),Integer.parseInt(x.get(4)),new BigDecimal(x.get(5)),FormaPagamento.valueOf(x.get(6)),x.get(7).isEmpty()?null:new BigDecimal(x.get(7)),new BigDecimal(x.get(8))));}return out;}catch(IOException e){throw new UncheckedIOException(e);}}
  void salvarTodos(List<Venda> vendas){List<String> linhas=new ArrayList<>();for(Venda v:vendas)linhas.add(CsvUtil.linha(v.id.toString(),v.dataHora.toString(),v.produtoId.toString(),v.nomeProduto,""+v.quantidade,v.precoUnitarioAplicado.toString(),v.formaPagamento.name(),v.valorPago==null?"":v.valorPago.toString(),v.troco.toString()));try{Path tmp=Files.createTempFile(arquivo.getParent(),"vendas-",".tmp");Files.write(tmp,linhas);try{Files.move(tmp,arquivo,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(java.nio.file.AtomicMoveNotSupportedException e){Files.move(tmp,arquivo,StandardCopyOption.REPLACE_EXISTING);}}catch(IOException e){throw new UncheckedIOException(e);}}
}
