import java.math.*;
import java.nio.file.*;
import java.io.*;
import java.time.*;
import java.util.*;
import java.util.stream.*;

class ProdutoCsvRepository {
  final Path arquivo;
  ProdutoCsvRepository(Path arquivo){this.arquivo=arquivo;}
  List<Produto> listar(){try{if(!Files.exists(arquivo))return new ArrayList<>();List<Produto> result=new ArrayList<>();for(String line:Files.readAllLines(arquivo)){if(line.isBlank())continue;List<String> x=CsvUtil.lerLinha(line);result.add(new Produto(UUID.fromString(x.get(0)),x.get(1),TipoProduto.valueOf(x.get(2)),new BigDecimal(x.get(3)),Integer.parseInt(x.get(4))));}return result;}catch(IOException e){throw new UncheckedIOException(e);}}
  void salvarTodos(List<Produto> produtos){List<String> linhas=new ArrayList<>();for(Produto p:produtos)linhas.add(CsvUtil.linha(p.id.toString(),p.nomeSabor,p.tipo.name(),p.precoUnitario.toString(),""+p.quantidadeAtual));
    try{Path tmp=Files.createTempFile(arquivo.getParent(),"produtos-",".tmp");Files.write(tmp,linhas);try{Files.move(tmp,arquivo,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(java.nio.file.AtomicMoveNotSupportedException e){Files.move(tmp,arquivo,StandardCopyOption.REPLACE_EXISTING);}}catch(IOException e){throw new UncheckedIOException(e);}}
}
